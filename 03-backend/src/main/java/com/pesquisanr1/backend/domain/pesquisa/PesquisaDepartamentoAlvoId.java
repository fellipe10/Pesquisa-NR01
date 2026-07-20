package com.pesquisanr1.backend.domain.pesquisa;

import java.io.Serializable;
import java.util.Objects;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Chave composta de PesquisaDepartamentoAlvo (pesquisa_id, departamento_id). */
@Getter
@Setter
@NoArgsConstructor
public class PesquisaDepartamentoAlvoId implements Serializable {

    private Long pesquisa;
    private Long departamento;

    public PesquisaDepartamentoAlvoId(Long pesquisa, Long departamento) {
        this.pesquisa = pesquisa;
        this.departamento = departamento;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PesquisaDepartamentoAlvoId that = (PesquisaDepartamentoAlvoId) o;
        return Objects.equals(pesquisa, that.pesquisa) && Objects.equals(departamento, that.departamento);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pesquisa, departamento);
    }
}
