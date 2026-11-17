package br.edu.securedesk.core.usecase.interactor;

import br.edu.securedesk.core.domain.Empresa;
import br.edu.securedesk.core.domain.PerfilUsuario;
import br.edu.securedesk.core.usecase.boundary.input.EmpresaInputBoundary;
import br.edu.securedesk.core.usecase.boundary.input.RegistroInputBoundary;
import br.edu.securedesk.core.usecase.boundary.input.UsuarioInputBoundary;
import br.edu.securedesk.core.usecase.model.RegistroRequestModel;
import br.edu.securedesk.core.usecase.model.UsuarioRequestModel;
import br.edu.securedesk.core.usecase.model.UsuarioResponseModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Interactor do auto-cadastro. Quem informa o nome da empresa funda uma nova empresa (tenant) e é o seu
 * primeiro Administrador; os demais colaboradores são cadastrados por ele em /configuracoes.
 * O ingresso na empresa de demonstração (sem nome de empresa) só existe para testar os perfis no
 * ambiente acadêmico e é desligado em produção por {@code securedesk.registro.permitir-empresa-demo=false}.
 */
@Service
public class RegistroInteractor implements RegistroInputBoundary {

    private final UsuarioInputBoundary usuarioInputBoundary;
    private final EmpresaInputBoundary empresaInputBoundary;
    private final boolean permitirEmpresaDemo;

    public RegistroInteractor(UsuarioInputBoundary usuarioInputBoundary,
                              EmpresaInputBoundary empresaInputBoundary,
                              @Value("${securedesk.registro.permitir-empresa-demo:true}") boolean permitirEmpresaDemo) {
        this.usuarioInputBoundary = usuarioInputBoundary;
        this.empresaInputBoundary = empresaInputBoundary;
        this.permitirEmpresaDemo = permitirEmpresaDemo;
    }

    @Override
    @Transactional
    public UsuarioResponseModel registrar(RegistroRequestModel registro, String versaoTermos, String ipOrigem) {
        // Validado antes de criar a empresa, para não deixar empresa órfã quando o e-mail já existe.
        if (usuarioInputBoundary.buscarPorEmail(registro.email()).isPresent()) {
            throw new IllegalArgumentException(
                    "Já existe um usuário cadastrado com o e-mail: " + registro.email().trim().toLowerCase());
        }

        boolean fundaEmpresa = registro.nomeEmpresa() != null && !registro.nomeEmpresa().isBlank();
        Long empresaId;
        PerfilUsuario perfil;
        if (fundaEmpresa) {
            empresaId = empresaInputBoundary.criar(registro.nomeEmpresa()).id();
            perfil = PerfilUsuario.ADMINISTRADOR;
        } else if (permitirEmpresaDemo) {
            empresaId = Empresa.ID_DEMONSTRACAO;
            perfil = registro.perfil();
        } else {
            throw new IllegalArgumentException("Informe o nome da empresa para criar a conta.");
        }

        UsuarioResponseModel criado = usuarioInputBoundary.cadastrar(new UsuarioRequestModel(
                registro.nome(), registro.sobrenome(), registro.email(), registro.senha(),
                perfil, true, true, empresaId));
        return usuarioInputBoundary.registrarAceiteTermos(criado.email(), versaoTermos, ipOrigem);
    }
}
