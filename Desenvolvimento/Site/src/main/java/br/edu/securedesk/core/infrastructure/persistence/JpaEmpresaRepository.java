package br.edu.securedesk.core.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositório Spring Data JPA para a entidade EmpresaDataMapper.
 */
@Repository
public interface JpaEmpresaRepository extends JpaRepository<EmpresaDataMapper, Long> {

    @Query("select max(e.id) from EmpresaDataMapper e")
    Long buscarMaiorId();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from EmpresaDataMapper e where e.id = :id")
    Optional<EmpresaDataMapper> buscarPorIdComLock(@Param("id") Long id);
}
