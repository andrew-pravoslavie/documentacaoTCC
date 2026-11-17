package br.edu.securedesk.core.domain;

/**
 * Entidade de domínio pura (POJO sem anotações JPA) com o perfil da PME monitorada.
 */
public class Empresa {

    public static final String NOME_PADRAO = "InnovaTech Soluções Ltda.";
    /** Empresa de demonstração: abriga os usuários semeados do protótipo. */
    public static final long ID_DEMONSTRACAO = 1L;

    private final Long id;
    private String nome;
    private String cnpj;
    private String setor;
    private String porte;
    private Integer numeroFuncionarios;
    private String endereco;

    public Empresa(Long id, String nome, String cnpj, String setor, String porte,
                   Integer numeroFuncionarios, String endereco) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("O identificador da empresa é obrigatório (RN04).");
        }
        this.id = id;
        atualizarPerfil(nome, cnpj, setor, porte, numeroFuncionarios, endereco);
    }

    /** Perfil demonstrativo usado enquanto a PME não grava os próprios dados em /configuracoes. */
    public static Empresa padrao(Long id) {
        if (id != null && id != ID_DEMONSTRACAO) {
            // Empresa real ainda sem perfil gravado: nunca herda os dados fictícios da demonstração.
            return new Empresa(id, "Minha Empresa", null, null, null, null, null);
        }
        return new Empresa(id, NOME_PADRAO, "12.345.678/0001-90", "Tecnologia", "Pequena Empresa", 12,
                "Rua das Inovações, 123 — São Paulo, SP");
    }

    public final void atualizarPerfil(String nome, String cnpj, String setor, String porte,
                                      Integer numeroFuncionarios, String endereco) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da empresa é obrigatório.");
        }
        if (numeroFuncionarios != null && numeroFuncionarios < 0) {
            throw new IllegalArgumentException("O número de funcionários não pode ser negativo.");
        }
        this.nome = nome.trim();
        this.cnpj = limpar(cnpj);
        this.setor = limpar(setor);
        this.porte = limpar(porte);
        this.numeroFuncionarios = numeroFuncionarios;
        this.endereco = limpar(endereco);
    }

    private static String limpar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getCnpj() { return cnpj; }
    public String getSetor() { return setor; }
    public String getPorte() { return porte; }
    public Integer getNumeroFuncionarios() { return numeroFuncionarios; }
    public String getEndereco() { return endereco; }
}
