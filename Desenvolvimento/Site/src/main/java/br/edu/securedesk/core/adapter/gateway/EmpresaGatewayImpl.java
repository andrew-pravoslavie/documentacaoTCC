package br.edu.securedesk.core.adapter.gateway;

import br.edu.securedesk.core.domain.Empresa;
import br.edu.securedesk.core.infrastructure.persistence.EmpresaDataMapper;
import br.edu.securedesk.core.infrastructure.persistence.JpaEmpresaRepository;
import br.edu.securedesk.core.usecase.boundary.output.EmpresaGateway;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Implementação do Gateway de persistência do Perfil da Empresa (Clean Architecture).
 */
@Repository
public class EmpresaGatewayImpl implements EmpresaGateway {

    private final JpaEmpresaRepository jpaEmpresaRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public EmpresaGatewayImpl(JpaEmpresaRepository jpaEmpresaRepository) {
        this.jpaEmpresaRepository = jpaEmpresaRepository;
    }

    @Override
    public Empresa salvar(Empresa empresa) {
        return toDomain(jpaEmpresaRepository.save(toDataMapper(empresa)));
    }

    @Override
    public Empresa inserir(Empresa empresa) {
        EmpresaDataMapper mapper = toDataMapper(empresa);
        try {
            entityManager.persist(mapper);
            entityManager.flush();
            return toDomain(mapper);
        } catch (RuntimeException ex) {
            if (entityManager.contains(mapper)) {
                entityManager.detach(mapper);
            }
            throw ex;
        }
    }

    @Override
    public Optional<Empresa> buscarPorId(Long id) {
        return jpaEmpresaRepository.findById(id).map(EmpresaGatewayImpl::toDomain);
    }

    @Override
    public long maiorId() {
        Long maior = jpaEmpresaRepository.buscarMaiorId();
        return maior != null ? maior : 0L;
    }

    public static Empresa toDomain(EmpresaDataMapper mapper) {
        return new Empresa(mapper.getId(), mapper.getNome(), mapper.getCnpj(), mapper.getSetor(), mapper.getPorte(),
                mapper.getNumeroFuncionarios(), mapper.getEndereco());
    }

    public static EmpresaDataMapper toDataMapper(Empresa domain) {
        return EmpresaDataMapper.builder()
                .id(domain.getId())
                .nome(domain.getNome())
                .cnpj(domain.getCnpj())
                .setor(domain.getSetor())
                .porte(domain.getPorte())
                .numeroFuncionarios(domain.getNumeroFuncionarios())
                .endereco(domain.getEndereco())
                .build();
    }
}
