package br.edu.securedesk.ativo.usecase.interactor;

import br.edu.securedesk.ativo.domain.Ativo;
import br.edu.securedesk.ativo.domain.LimiteAtivosExcedidoException;
import br.edu.securedesk.ativo.usecase.boundary.input.AtivoInputBoundary;
import br.edu.securedesk.ativo.usecase.boundary.output.AtivoGateway;
import br.edu.securedesk.ativo.usecase.model.AtivoRequestModel;
import br.edu.securedesk.ativo.usecase.model.AtivoResponseModel;
import br.edu.securedesk.core.domain.AcessoEmpresaNegadoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Use Case Interactor responsável por orquestrar o CRUD de Ativos de TI
 * e impor a Regra de Negócio RN01 (Trava Estrita de até 100 ativos ativos por PME).
 */
@Service
public class AtivoInteractor implements AtivoInputBoundary {

    private final AtivoGateway ativoGateway;
    private final ConcurrentHashMap<Long, Object> locksPorEmpresa = new ConcurrentHashMap<>();

    public AtivoInteractor(AtivoGateway ativoGateway) {
        this.ativoGateway = ativoGateway;
    }

    @Override
    @Transactional
    public AtivoResponseModel cadastrar(AtivoRequestModel request) {
        boolean isAtivo = request.ativo() == null || request.ativo();
        Ativo novoAtivo = new Ativo(
                null,
                request.nome(),
                request.tipo(),
                request.descricao(),
                request.quantidade(),
                request.localizacao(),
                request.responsavel(),
                isAtivo,
                request.empresaId()
        );

        if (novoAtivo.isAtivo()) {
            Long empresaId = novoAtivo.getEmpresaId();
            synchronized (lockDaEmpresa(empresaId)) {
                ativoGateway.travarEmpresa(empresaId);
                int totalAtual = ativoGateway.somarQuantidadeAtivosPorEmpresa(empresaId);
                validarTrava100Ativos(totalAtual, novoAtivo.getQuantidade());
                Ativo salvo = ativoGateway.salvar(novoAtivo);
                return AtivoResponseModel.fromDomain(salvo);
            }
        }

        Ativo salvo = ativoGateway.salvar(novoAtivo);
        return AtivoResponseModel.fromDomain(salvo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AtivoResponseModel> listarPorEmpresa(Long empresaId) {
        return ativoGateway.listarPorEmpresa(empresaId)
                .stream()
                .map(AtivoResponseModel::fromDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AtivoResponseModel buscarPorId(Long id, Long empresaId) {
        Ativo ativo = buscarExistenteDaEmpresa(id, empresaId);
        return AtivoResponseModel.fromDomain(ativo);
    }

    @Override
    @Transactional
    public AtivoResponseModel atualizar(Long id, Long empresaId, AtivoRequestModel request) {
        Ativo existente = buscarExistenteDaEmpresa(id, empresaId);

        boolean novoStatusAtivo = request.ativo() != null ? request.ativo() : existente.isAtivo();
        Long empresaDestino = existente.getEmpresaId();

        Ativo atualizado = new Ativo(
                existente.getId(),
                request.nome(),
                request.tipo(),
                request.descricao(),
                request.quantidade(),
                request.localizacao(),
                request.responsavel(),
                novoStatusAtivo,
                empresaDestino
        );

        if (atualizado.isAtivo()) {
            synchronized (lockDaEmpresa(empresaDestino)) {
                ativoGateway.travarEmpresa(empresaDestino);
                int totalAtual = ativoGateway.somarQuantidadeAtivosPorEmpresa(empresaDestino);
                int baseSemEsteRegistro = existente.isAtivo()
                        ? Math.max(0, totalAtual - existente.getQuantidade())
                        : totalAtual;
                validarTrava100Ativos(baseSemEsteRegistro, atualizado.getQuantidade());
                Ativo salvo = ativoGateway.salvar(atualizado);
                return AtivoResponseModel.fromDomain(salvo);
            }
        }

        Ativo salvo = ativoGateway.salvar(atualizado);
        return AtivoResponseModel.fromDomain(salvo);
    }

    @Override
    @Transactional
    public void inativar(Long id, Long empresaId) {
        Ativo existente = buscarExistenteDaEmpresa(id, empresaId);
        existente.inativar();
        ativoGateway.salvar(existente);
    }

    @Override
    @Transactional
    public void excluir(Long id, Long empresaId) {
        buscarExistenteDaEmpresa(id, empresaId);
        ativoGateway.removerPorId(id);
    }

    @Override
    @Transactional(readOnly = true)
    public int consultarTotalAtivosPorEmpresa(Long empresaId) {
        return ativoGateway.somarQuantidadeAtivosPorEmpresa(empresaId);
    }

    private Ativo buscarExistenteDaEmpresa(Long id, Long empresaId) {
        Ativo existente = ativoGateway.buscarPorId(id)
                .orElseThrow(() -> new NoSuchElementException("Ativo de TI não encontrado com id: " + id));
        if (!Objects.equals(existente.getEmpresaId(), empresaId)) {
            throw new AcessoEmpresaNegadoException();
        }
        return existente;
    }

    private Object lockDaEmpresa(Long empresaId) {
        return locksPorEmpresa.computeIfAbsent(empresaId, ignored -> new Object());
    }

    private void validarTrava100Ativos(int quantidadeAtualNoParque, int quantidadeASomar) {
        if (quantidadeAtualNoParque + quantidadeASomar > Ativo.LIMITE_MAXIMO_PARQUE) {
            throw new LimiteAtivosExcedidoException(
                    quantidadeAtualNoParque,
                    quantidadeASomar,
                    Ativo.LIMITE_MAXIMO_PARQUE
            );
        }
    }
}
