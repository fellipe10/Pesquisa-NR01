package com.pesquisanr1.backend.domain.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Tabela de dominio global (GHE-01..GHE-35): Grupo Homogeneo de Exposicao. */
@Entity
@Table(name = "dominio_ghe")
@Getter
@Setter
@NoArgsConstructor
public class DominioGhe {

    @Id
    @Column(name = "codigo", length = 10)
    private String codigo;

    @Column(name = "descricao", nullable = false, length = 100)
    private String descricao;

    @Column(name = "ordem", nullable = false)
    private Short ordem;
}
