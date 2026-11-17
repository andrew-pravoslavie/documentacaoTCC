package br.edu.securedesk.core.usecase.model;

import br.edu.securedesk.core.domain.PerfilUsuario;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Record de entrada do auto-cadastro (aba "Criar Conta" da tela de login).
 */
public record RegistroRequestModel(
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 80, message = "O nome deve ter no máximo 80 caracteres.")
        String nome,

        @Size(max = 80, message = "O sobrenome deve ter no máximo 80 caracteres.")
        String sobrenome,

        @Size(max = 150, message = "O nome da empresa deve ter no máximo 150 caracteres.")
        String nomeEmpresa,

        @NotBlank(message = "O e-mail corporativo é obrigatório.")
        @Email(message = "Informe um endereço de e-mail válido.")
        @Size(max = 120, message = "O e-mail deve ter no máximo 120 caracteres.")
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        @Size(min = 8, max = 100, message = "A senha deve conter no mínimo 8 caracteres.")
        String senha,

        String confirmarSenha,

        PerfilUsuario perfil,

        Boolean consentimentoLgpd
) {
    public RegistroRequestModel {
        if (perfil == null) {
            perfil = PerfilUsuario.ADMINISTRADOR;
        }
    }

    @AssertTrue(message = "A confirmação de senha não confere com a senha informada.")
    public boolean isSenhaConfirmada() {
        return senha == null || senha.equals(confirmarSenha);
    }

    @AssertTrue(message = "É necessário aceitar os Termos de Uso e a Política de Privacidade (LGPD).")
    public boolean isConsentimentoAceito() {
        return Boolean.TRUE.equals(consentimentoLgpd);
    }

    /** Cópia sem as senhas, para reapresentar o formulário após um erro. */
    public RegistroRequestModel semSenhas() {
        return new RegistroRequestModel(nome, sobrenome, nomeEmpresa, email, null, null, perfil, consentimentoLgpd);
    }

    public UsuarioRequestModel paraUsuario(Long empresaId) {
        return new UsuarioRequestModel(nome, sobrenome, email, senha, perfil, true, true, empresaId);
    }
}
