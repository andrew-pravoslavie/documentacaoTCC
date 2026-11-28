package br.edu.securedesk.diagnostico.domain;

/**
 * As seis funções do NIST Cybersecurity Framework 2.0, na ordem de apresentação do radar.
 */
public enum FuncaoNist {
    GV("Governar"),
    ID("Identificar"),
    PR("Proteger"),
    DE("Detectar"),
    RS("Responder"),
    RC("Recuperar");

    private final String nome;

    FuncaoNist(String nome) {
        this.nome = nome;
    }

    public String getSigla() {
        return name();
    }

    public String getNome() {
        return nome;
    }
}
