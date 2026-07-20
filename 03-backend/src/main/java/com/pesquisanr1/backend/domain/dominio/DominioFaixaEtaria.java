package com.pesquisanr1.backend.domain.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Campo opcional de segmentacao demografica (ver escopo 5.5 / questionario NR-1). */
@Entity
@Table(name = "dominio_faixa_etaria")
@Getter
@Setter
@NoArgsConstructor
public class DominioFaixaEtaria {

    @Id
    @Column(name = "id")
    private Short id;

    @Column(name = "descricao", nullable = false, length = 50)
    private String descricao;

    @Column(name = "ordem", nullable = false)
    private Short ordem;
}
