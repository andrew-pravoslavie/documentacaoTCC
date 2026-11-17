package br.edu.securedesk.core.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidade de persistência JPA (Data Mapper) do Perfil da Empresa no padrão Clean Architecture.
 * O id é atribuído pela aplicação (identificador do tenant), não gerado pelo banco.
 */
@Entity
@Table(name = "tb_empresa_clean")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmpresaDataMapper {

    @Id
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 18)
    private String cnpj;

    @Column(length = 60)
    private String setor;

    @Column(length = 60)
    private String porte;

    @Column(name = "numero_funcionarios")
    private Integer numeroFuncionarios;

    @Column(length = 200)
    private String endereco;
}
