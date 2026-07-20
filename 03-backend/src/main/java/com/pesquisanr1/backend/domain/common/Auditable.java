package com.pesquisanr1.backend.domain.common;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * Campos de auditoria para entidades com criado_em + atualizado_em.
 * Observacao: o schema (V1__schema_inicial.sql) tambem mantem um trigger
 * Postgres (set_atualizado_em) como rede de seguranca para updates feitos
 * fora da aplicacao; aqui o Hibernate e quem popula os valores no caminho normal.
 */
@MappedSuperclass
@Getter
@Setter
public abstract class Auditable {

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private OffsetDateTime criadoEm;

    @UpdateTimestamp
    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;
}
