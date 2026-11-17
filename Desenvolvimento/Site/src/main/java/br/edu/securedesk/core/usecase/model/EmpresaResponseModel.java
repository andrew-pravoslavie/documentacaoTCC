package br.edu.securedesk.core.usecase.model;

import br.edu.securedesk.core.domain.Empresa;

/**
 * Record de saída (Response Model) do Perfil da Empresa.
 */
public record EmpresaResponseModel(
        Long id,
        String nome,
        String cnpj,
        String setor,
        String porte,
        Integer numeroFuncionarios,
        String endereco
) {
    public static EmpresaResponseModel fromDomain(Empresa e) {
        return new EmpresaResponseModel(e.getId(), e.getNome(), e.getCnpj(), e.getSetor(), e.getPorte(),
                e.getNumeroFuncionarios(), e.getEndereco());
    }
}
