package br.edu.securedesk.core.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repositório Spring Data JPA para a entidade EmpresaDataMapper.
 */
@Repository
public interface JpaEmpresaRepository extends JpaRepository<EmpresaDataMapper, Long> {
}
