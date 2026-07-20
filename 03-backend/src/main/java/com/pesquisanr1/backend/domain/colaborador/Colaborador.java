package com.pesquisanr1.backend.domain.colaborador;

import com.pesquisanr1.backend.domain.common.Auditable;
import com.pesquisanr1.backend.domain.departamento.Departamento;
import com.pesquisanr1.backend.domain.dominio.DominioGhe;
import com.pesquisanr1.backend.domain.dominio.DominioGrupoOcupacional;
import com.pesquisanr1.backend.domain.dominio.DominioTempoEmpresa;
import com.pesquisanr1.backend.domain.dominio.DominioUnidade;
import com.pesquisanr1.backend.domain.empresa.Empresa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cadastro previo do colaborador (usado para convite/lembrete e para enriquecer
 * a taxa de adesao). A resposta em si pode ser anonima - ver Resposta.colaborador (nullable).
 * Obs: existe um indice unico parcial (empresa_id, email) WHERE email IS NOT NULL
 * definido em V1__schema_inicial.sql, nao expressavel diretamente em anotacoes JPA.
 */
@Entity
@Table(name = "colaborador")
@Getter
@Setter
@NoArgsConstructor
public class Colaborador extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departamento_id")
    private Departamento departamento;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "email", length = 150)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidade_codigo")
    private DominioUnidade unidade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ghe_codigo")
    private DominioGhe ghe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_ocupacional_id")
    private DominioGrupoOcupacional grupoOcupacional;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tempo_empresa_id")
    private DominioTempoEmpresa tempoEmpresa;

    @Column(name = "ativo", nullable = false)
    private boolean ativo = true;
}
