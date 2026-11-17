package br.edu.securedesk.core.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repositório Spring Data JPA para a entidade EmpresaDataMapper.
 */
@Repository
public interface JpaEmpresaRepository extends JpaRepository<EmpresaDataMapper, Long> {

    @Query("select max(e.id) from EmpresaDataMapper e")
    Long buscarMaiorId();
}
