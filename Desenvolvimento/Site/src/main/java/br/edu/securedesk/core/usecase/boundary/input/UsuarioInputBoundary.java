package br.edu.securedesk.core.usecase.boundary.input;

import br.edu.securedesk.core.usecase.model.UsuarioRequestModel;
import br.edu.securedesk.core.usecase.model.UsuarioResponseModel;

import java.util.List;
import java.util.Optional;

/**
 * Input Boundary para Gestão de Usuários da PME (CRUD 2).
 */
public interface UsuarioInputBoundary {

    UsuarioResponseModel cadastrar(UsuarioRequestModel request);

    List<UsuarioResponseModel> listarPorEmpresa(Long empresaId);

    UsuarioResponseModel buscarPorId(Long id, Long empresaId);

    Optional<UsuarioResponseModel> buscarPorEmail(String email);

    UsuarioResponseModel atualizar(Long id, Long empresaId, UsuarioRequestModel request);

    UsuarioResponseModel alternarStatusAtivo(Long id, Long empresaId);

    /** Registra que o usuário aceitou a versão informada dos Termos de Uso e da Política de Privacidade. */
    UsuarioResponseModel registrarAceiteTermos(String email, String versaoTermos, String ipOrigem);

    void excluir(Long id, Long empresaId);
}
