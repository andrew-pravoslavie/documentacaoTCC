package br.edu.securedesk.ativo.domain;

/**
 * Classificação das 4 categorias de ativos que compõem o pequeno parque tecnológico (<= 100 ativos).
 */
public enum TipoAtivo {
    ENDPOINTS("Estações de Trabalho, Notebooks e Periféricos"),
    SERVIDORES_LOCAIS("Servidores de Arquivos, Controladores de Domínio e NAS"),
    ATIVOS_REDE("Roteadores, Switches, Firewalls e Access Points Wi-Fi"),
    MOBILE_E_NUVEM("Dispositivos Móveis Corporativos e Serviços em Nuvem/SaaS");

    private final String descricao;

    TipoAtivo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
