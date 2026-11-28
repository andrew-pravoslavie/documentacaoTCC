---
aliases: [Normas de Apoio, Fundamentação das 30 Práticas]
tags: [referencial, normas, praticas, instrumento]
---

# Normas e Guias de Apoio às Práticas do Instrumento

> Base para a seção **4.2** e para o Apêndice A: de onde vem o conteúdo de cada grupo de práticas do questionário, além do NIST CSF 2.0 e da ISO/IEC 27002 já referenciados em `Desenvolvimento/Site/docs/QUESTIONARIO_DIAGNOSTICO.md`. Atualizado em 17/11/2026.
> ✅ conferido no documento original · 🔎 visto só em resumo — abrir antes de citar.

## 1. Por função

| Função | Práticas do questionário | Fontes de apoio | Verif. |
|---|---|---|---|
| **Governar (GV)** | GV-01 política; GV-02 papéis; GV-03 fornecedores; GV-04 treinamento; GV-05 LGPD | ANPD, Guia (2021), seções 3.1.1 a 3.1.3; ANPD, Res. nº 2/2022, art. 13 (política simplificada); NIST SP 1300 (função Governar) | ✅ |
| **Identificar (ID)** | ID-01 e ID-02 inventários; ID-03 nuvem; ID-04 dados; ID-05 vulnerabilidades | NIST CSF 2.0, categoria ID.AM (gestão de ativos); CIS Controls v8.1, controles 1 e 2 (inventário de ativos e de software) | ✅ / 🔎 |
| **Proteger (PR)** | PR-01 contas e senhas; PR-02 MFA; PR-03 antimalware; PR-04 atualizações; PR-05 rede | **NIST SP 800-63B-4** (senhas e autenticadores); **Cyber Essentials v3.3** (os 5 controles: *firewalls*, configuração segura, atualizações, controle de acesso, proteção contra *malware*); ANPD, Guia, seção 3.2 | ✅ |
| **Detectar (DE)** | DE-01 a DE-05 (alertas, monitoramento, *logs*, contas, canal de reporte) | NIST CSF 2.0, função DETECT; NIST SP 800-61r3 (integração de detecção e resposta) | ✅ |
| **Responder (RS)** | RS-01 plano; RS-02 contenção; RS-03 comunicação; RS-04 erradicação; RS-05 lições aprendidas | **NIST SP 800-61 Rev. 3** (abr. 2025), perfil comunitário do CSF 2.0 para resposta a incidentes; ANPD, Res. nº 15/2024 (comunicação de incidentes) | ✅ / 🔎 |
| **Recuperar (RC)** | RC-01 *backup* 3-2-1; RC-02 testes de restauração; RC-03 RTO/RPO; RC-04 contingência; RC-05 *backup* imutável | NIST CSF 2.0, função RECOVER; ANPD, Guia, seção 3.2.2 (cópias de segurança); origem da "regra 3-2-1" a localizar | ✅ / pendente |

## 2. Pontos conferidos que afetam a redação das práticas

### Senhas (PR-01) — NIST SP 800-63B-4, p. 25 do PDF ✅
- Senha como fator único: mínimo de **15 caracteres**; quando usada com MFA, mínimo de 8.
- **Não impor regras de composição** (mistura de tipos de caracteres).
- **Não exigir troca periódica**; forçar a troca quando houver evidência de comprometimento.
- Comparar senhas novas com lista de senhas comuns, esperadas ou comprometidas.

> "Verifiers and CSPs SHALL NOT require subscribers to change passwords periodically. However, verifiers SHALL force a change if there is evidence that the authenticator has been compromised." (p. 25 do PDF)

Os modelos de política do projeto ainda recomendam troca a cada 90 dias e regras de composição — ver [[Modelos de Maturidade e Baselines para PMEs (Comparativo)]], seção 5.

### Atualizações (PR-04) — Cyber Essentials v3.3, p. 18–19 do PDF ✅
- Atualizações de segurança devem ser aplicadas **em até 14 dias** do lançamento quando corrigem falhas críticas ou de alto risco. Bom parâmetro objetivo para descrever o MIL 2 dessa prática.

### Resposta a incidentes (RS) — NIST SP 800-61r3 ✅
- A revisão de 2025 abandona o ciclo isolado de resposta e passa a mapear a resposta a incidentes nas **seis funções do CSF 2.0**: Governar, Identificar e Proteger como preparação; Detectar, Responder e Recuperar como resposta propriamente dita. Reforça a coerência de organizar o instrumento pelas funções.

### Empresas muito pequenas — NIST CSWP 50 (2026) ✅
- Guia para empresas sem empregados ("non-employer firms"), em linguagem não técnica, que também se declara útil para negócios com poucos empregados ou infraestrutura mínima. Evidência de que o NIST segue produzindo material para o menor porte.

## 3. A buscar

- **Origem e formulação da regra 3-2-1** de *backup* (referência citável; a CISA e o US-CERT têm material público).
- **Evidência da eficácia do MFA** (estudos publicados por provedores e orientação da CISA).
- **NIST SP 800-40 Rev. 4** (gestão de *patches*) para PR-04.
- **CIS, *The Cost of Cyber Defense: IG1*** — estimativas de custo de implantar a higiene essencial por porte de empresa; apoiaria os pesos de "custo de mitigação" do nosso modelo. O documento exige cadastro no site do CIS.

## Notas relacionadas
- [[Arquitetura do Modelo Híbrido (NIST x C2M2)]] · [[Patamar Alvo Recomendado (MIL 2)]] · notas das funções em `04 - Framework & Modelo Híbrido/Funções NIST CSF 2.0`
