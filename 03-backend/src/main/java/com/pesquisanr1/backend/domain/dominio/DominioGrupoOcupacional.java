package com.pesquisanr1.backend.domain.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "dominio_grupo_ocupacional")
@Getter
@Setter
@NoArgsConstructor
public class DominioGrupoOcupacional {

    @Id
    @Column(name = "id")
    private Short id;

    @Column(name = "descricao", nullable = false, length = 100)
    private String descricao;

    @Column(name = "ordem", nullable = false)
    private Short ordem;
}
