package br.edu.securedesk.core.adapter.controller;

import br.edu.securedesk.ativo.adapter.controller.AtivoController;
import br.edu.securedesk.ativo.domain.Ativo;
import br.edu.securedesk.ativo.usecase.boundary.input.AtivoInputBoundary;
import br.edu.securedesk.compliance.adapter.controller.ComplianceController;
import br.edu.securedesk.controller.PageController;
import br.edu.securedesk.core.domain.PerfilUsuario;
import br.edu.securedesk.core.domain.Usuario;
import br.edu.securedesk.core.infrastructure.security.EmpresaAtual;
import br.edu.securedesk.core.usecase.boundary.input.EmpresaInputBoundary;
import br.edu.securedesk.core.usecase.model.EmpresaResponseModel;
import br.edu.securedesk.diagnostico.adapter.controller.DiagnosticoController;
import br.edu.securedesk.governanca.adapter.controller.GovernancaController;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Optional;

/**
 * Popula globalmente, nas páginas internas Thymeleaf, os atributos do layout: cota real de ativos de TI,
 * perfil persistido da PME e o usuário autenticado (nome, e-mail, perfil, iniciais e permissões),
 * sempre relativos à empresa da sessão.
 */
@ControllerAdvice(assignableTypes = {
        PageController.class,
        AtivoController.class,
        DiagnosticoController.class,
        GovernancaController.class,
        ComplianceController.class,
        UsuarioController.class,
        EmpresaConfigController.class,
        ConsentimentoController.class
})
public class GlobalLayoutModelAdvice {

    private final AtivoInputBoundary ativoInputBoundary;
    private final EmpresaInputBoundary empresaInputBoundary;
    private final EmpresaAtual empresaAtual;

    public GlobalLayoutModelAdvice(AtivoInputBoundary ativoInputBoundary,
                                   EmpresaInputBoundary empresaInputBoundary,
                                   EmpresaAtual empresaAtual) {
        this.ativoInputBoundary = ativoInputBoundary;
        this.empresaInputBoundary = empresaInputBoundary;
        this.empresaAtual = empresaAtual;
    }

    @ModelAttribute
    public void popularLayout(Model model, HttpServletRequest request) {
        if (request != null) {
            String uri = request.getRequestURI();
            String contextPath = request.getContextPath();
            String path = (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath))
                    ? uri.substring(contextPath.length())
                    : uri;
            if ("/".equals(path)) {
                return;
            }
        }

        Optional<Usuario> usuario = empresaAtual.usuario();
        if (empresaAtual.autenticado() && usuario.isEmpty()) {
            // Sessão sem usuário correspondente (removido após o login): só a identidade mínima, sem dados de empresa.
            model.addAttribute("usuarioAutenticado", true);
            preencherUsuario(model, empresaAtual.emailDaSessao(), empresaAtual.emailDaSessao(), "Usuário", "U");
            model.addAttribute("podeEditar", false);
            model.addAttribute("podeAdministrar", false);
            return;
        }

        Long empresaId = empresaAtual.id();
        popularCotaAtivos(model, empresaId);
        popularPerfilEmpresa(model, empresaId);

        model.addAttribute("usuarioAutenticado", usuario.isPresent());
        if (usuario.isPresent()) {
            Usuario u = usuario.get();
            preencherUsuario(model, u.getNomeCompleto(), u.getEmail(), u.getPerfil().getDescricao(), u.getIniciais());
            model.addAttribute("podeEditar", u.getPerfil() != PerfilUsuario.VISUALIZADOR);
            model.addAttribute("podeAdministrar", u.getPerfil() == PerfilUsuario.ADMINISTRADOR);
        } else {
            // Sem sessão (testes MockMvc sem usuário): identidade demonstrativa do protótipo.
            preencherUsuario(model, "SecureDesk User", "admin@innovatech.com.br", "Administrador", "SU");
            model.addAttribute("podeEditar", true);
            model.addAttribute("podeAdministrar", true);
        }
    }

    private void popularCotaAtivos(Model model, Long empresaId) {
        int totalAtivos = ativoInputBoundary.consultarTotalAtivosPorEmpresa(empresaId);
        int limiteAtivos = Ativo.LIMITE_MAXIMO_PARQUE;
        int cotaDisponivel = Math.max(0, limiteAtivos - totalAtivos);

        model.addAttribute("totalAtivos", totalAtivos);
        model.addAttribute("limiteAtivos", limiteAtivos);
        model.addAttribute("cotaDisponivel", cotaDisponivel);
        model.addAttribute("ativosTexto", totalAtivos + "/" + limiteAtivos);
        model.addAttribute("trava100Ativos",
                String.format("%d de %d ativos gerenciados (%d disponíveis na cota da PME)",
                        totalAtivos, limiteAtivos, cotaDisponivel));
    }

    private void popularPerfilEmpresa(Model model, Long empresaId) {
        EmpresaResponseModel empresa = empresaInputBoundary.buscarPerfil(empresaId);
        model.addAttribute("empresaNome", empresa.nome());
        model.addAttribute("empresaCnpj", empresa.cnpj());
        model.addAttribute("empresaSetor", empresa.setor());
        model.addAttribute("empresaPorte", empresa.porte());
        model.addAttribute("empresaFuncionarios", empresa.numeroFuncionarios());
        model.addAttribute("empresaEndereco", empresa.endereco());
    }

    private static void preencherUsuario(Model model, String nome, String email, String perfil, String avatar) {
        model.addAttribute("usuarioNome", nome);
        model.addAttribute("usuarioEmail", email);
        model.addAttribute("usuarioPerfil", perfil);
        model.addAttribute("usuarioAvatar", avatar);
    }
}
