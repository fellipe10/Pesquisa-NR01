package com.pesquisanr1.backend.domain.pesquisa;

import com.pesquisanr1.backend.domain.departamento.Departamento;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Filtro opcional de departamentos-alvo de uma pesquisa. Se uma pesquisa nao
 * tiver nenhuma linha aqui, ela vale para toda a empresa (ver escopo 5.4/5.5).
 */
@Entity
@Table(name = "pesquisa_departamento_alvo")
@IdClass(PesquisaDepartamentoAlvoId.class)
@Getter
@Setter
@NoArgsConstructor
public class PesquisaDepartamentoAlvo {

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pesquisa_id", nullable = false)
    private Pesquisa pesquisa;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "departamento_id", nullable = false)
    private Departamento departamento;
}
