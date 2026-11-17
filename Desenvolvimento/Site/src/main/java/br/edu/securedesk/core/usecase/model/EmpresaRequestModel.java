package br.edu.securedesk.core.usecase.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Record de entrada para atualização do Perfil da Empresa.
 */
public record EmpresaRequestModel(
        @NotBlank(message = "O nome da empresa é obrigatório.")
        @Size(max = 150, message = "O nome da empresa deve ter no máximo 150 caracteres.")
        String nomeEmpresa,

        @Size(max = 18, message = "O CNPJ deve ter no máximo 18 caracteres.")
        String cnpj,

        @Size(max = 60, message = "O setor deve ter no máximo 60 caracteres.")
        String setor,

        @Size(max = 60, message = "O porte deve ter no máximo 60 caracteres.")
        String porte,

        @Min(value = 0, message = "O número de funcionários não pode ser negativo.")
        @Max(value = 100000, message = "Número de funcionários acima do limite suportado.")
        Integer numeroFuncionarios,

        @Size(max = 200, message = "O endereço deve ter no máximo 200 caracteres.")
        String endereco
) {
}
