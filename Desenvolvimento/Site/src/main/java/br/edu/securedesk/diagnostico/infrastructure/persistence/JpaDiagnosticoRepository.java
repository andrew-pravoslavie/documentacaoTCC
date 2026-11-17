package br.edu.securedesk.diagnostico.infrastructure.persistence;

import br.edu.securedesk.diagnostico.domain.StatusDiagnostico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório Spring Data JPA para a entidade DiagnosticoDataMapper.
 */
@Repository
public interface JpaDiagnosticoRepository extends JpaRepository<DiagnosticoDataMapper, Long> {

    Optional<DiagnosticoDataMapper> findFirstByEmpresaIdAndStatusOrderByIdDesc(Long empresaId, StatusDiagnostico status);

    List<DiagnosticoDataMapper> findByEmpresaIdAndStatusOrderByIdDesc(Long empresaId, StatusDiagnostico status);
}
