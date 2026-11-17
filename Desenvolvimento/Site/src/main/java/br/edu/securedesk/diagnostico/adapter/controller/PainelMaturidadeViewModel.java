package br.edu.securedesk.diagnostico.adapter.controller;

import br.edu.securedesk.diagnostico.domain.NivelMil;
import br.edu.securedesk.diagnostico.usecase.model.DiagnosticoResponseModel;
import br.edu.securedesk.diagnostico.usecase.model.DiagnosticoResponseModel.GapModel;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * View Model do painel de maturidade (barras por função, anel de Score Global e polígono do Radar),
 * montado a partir do último diagnóstico concluído ou, na ausência dele, dos valores demonstrativos.
 */
public record PainelMaturidadeViewModel(
        boolean diagnosticoReal,
        int scoreGlobal,
        String scoreGlobalFormatado,
        String milMedio,
        boolean abaixoDoAlvo,
        int totalGaps,
        int gapsCriticos,
        List<FuncaoView> funcoes,
        String radarPontos,
        String scoreRingOffset,
        String metaFaltamTexto,
        String metaProgresso,
        String dataUltimoDiagnostico,
        List<GapModel> gapsPrioritarios
) {
    /** Percentual que corresponde ao patamar alvo MIL 2 (2/3 da escala). */
    public static final double META_MIL2_PERCENTUAL = 100.0 * NivelMil.ALVO / NivelMil.MAXIMO;

    private static final double RADAR_CENTRO = 200.0;
    private static final double RADAR_RAIO = 150.0;
    private static final double ANEL_CIRCUNFERENCIA = 427.26;
    private static final int GAPS_PRIORITARIOS_MAX = 5;
    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final String[] SIGLAS = {"GV", "ID", "PR", "DE", "RS", "RC"};
    private static final String[] NOMES = {"Governar", "Identificar", "Proteger", "Detectar", "Responder", "Recuperar"};
    private static final String[] CORES = {"#7C3AED", "#2563EB", "#059669", "#D97706", "#DC2626", "#0891B2"};
    private static final String[] CLASSES_BARRA = {"purple", "blue", "green", "orange", "red", "cyan"};

    /** Valores demonstrativos exibidos enquanto a empresa não conclui o primeiro diagnóstico. */
    private static final double[] DEMO_PERCENTUAIS = {40, 70, 60, 30, 50, 20};
    private static final double[] DEMO_MILS = {1.2, 2.1, 1.8, 0.9, 1.5, 0.6};

    /**
     * Uma função NIST no painel. {@code mil} é Integer no diagnóstico real (nível formal cumulativo)
     * e Double nos valores demonstrativos.
     */
    public record FuncaoView(String sigla, String siglaMinuscula, String nome, int percentual,
                             String percentualTexto, Number mil, String milTexto, int milBadge,
                             String cor, String classeBarra, String radarX, String radarY) {
    }

    public static PainelMaturidadeViewModel demonstrativo() {
        List<FuncaoView> funcoes = new ArrayList<>();
        for (int i = 0; i < SIGLAS.length; i++) {
            funcoes.add(funcao(i, DEMO_PERCENTUAIS[i], DEMO_MILS[i], numero(DEMO_MILS[i], 1), (int) DEMO_MILS[i]));
        }
        return montar(false, 45.0, "1.35", true, 5, 2, funcoes, null, List.of());
    }

    public static PainelMaturidadeViewModel de(DiagnosticoResponseModel diagnostico) {
        List<FuncaoView> funcoes = new ArrayList<>();
        for (int i = 0; i < SIGLAS.length; i++) {
            String sigla = SIGLAS[i];
            var score = diagnostico.scores().stream().filter(s -> s.sigla().equals(sigla)).findFirst();
            double percentual = score.map(DiagnosticoResponseModel.ScoreFuncaoModel::scorePercentual).orElse(0.0);
            int mil = score.map(DiagnosticoResponseModel.ScoreFuncaoModel::milAlcancado).orElse(0);
            funcoes.add(funcao(i, percentual, mil, String.valueOf(mil), mil));
        }
        String data = diagnostico.dataConclusao() != null ? diagnostico.dataConclusao().format(DATA_BR) : null;
        List<GapModel> prioritarios = diagnostico.gaps().stream().limit(GAPS_PRIORITARIOS_MAX).toList();
        return montar(true, diagnostico.scoreGlobal(), numero(diagnostico.milGlobal(), 2),
                diagnostico.milGlobal() < NivelMil.ALVO, diagnostico.totalGaps(), diagnostico.gapsCriticos(),
                funcoes, data, prioritarios);
    }

    private static PainelMaturidadeViewModel montar(boolean real, double scoreGlobal, String milMedio,
                                                    boolean abaixoDoAlvo, int totalGaps, int gapsCriticos,
                                                    List<FuncaoView> funcoes, String data,
                                                    List<GapModel> gapsPrioritarios) {
        StringBuilder pontos = new StringBuilder();
        for (FuncaoView f : funcoes) {
            if (!pontos.isEmpty()) {
                pontos.append(' ');
            }
            pontos.append(f.radarX()).append(',').append(f.radarY());
        }
        double faltam = Math.max(0, META_MIL2_PERCENTUAL - scoreGlobal);
        String faltamTexto = faltam <= 0.05 ? null : numero(faltam, 1);
        double progressoMeta = Math.min(100, scoreGlobal / META_MIL2_PERCENTUAL * 100);
        double offsetAnel = ANEL_CIRCUNFERENCIA * (1 - Math.min(100, Math.max(0, scoreGlobal)) / 100);

        return new PainelMaturidadeViewModel(real, (int) Math.round(scoreGlobal), percentual(scoreGlobal), milMedio,
                abaixoDoAlvo, totalGaps, gapsCriticos, List.copyOf(funcoes), pontos.toString(),
                numero(offsetAnel, 2), faltamTexto, numero(progressoMeta, 1), data, gapsPrioritarios);
    }

    private static FuncaoView funcao(int indice, double percentual, Number mil, String milTexto, int milBadge) {
        // Eixos do radar a cada 60°, começando por Governar no topo e seguindo em sentido horário.
        double angulo = Math.toRadians(-90 + 60.0 * indice);
        double raio = RADAR_RAIO * Math.min(100, Math.max(0, percentual)) / 100;
        String x = numero(RADAR_CENTRO + raio * Math.cos(angulo), 1);
        String y = numero(RADAR_CENTRO + raio * Math.sin(angulo), 1);
        return new FuncaoView(SIGLAS[indice], SIGLAS[indice].toLowerCase(Locale.ROOT), NOMES[indice],
                (int) Math.round(percentual), percentual(percentual), mil, milTexto,
                Math.min(NivelMil.MAXIMO, Math.max(0, milBadge)), CORES[indice], CLASSES_BARRA[indice], x, y);
    }

    /** "45%" para valores inteiros, "66.7%" quando há fração. */
    private static String percentual(double valor) {
        double arredondado = Math.round(valor * 10) / 10.0;
        return (arredondado == Math.rint(arredondado)
                ? String.valueOf((long) arredondado)
                : String.format(Locale.ROOT, "%.1f", arredondado)) + "%";
    }

    private static String numero(double valor, int casas) {
        return String.format(Locale.ROOT, "%." + casas + "f", valor);
    }
}
