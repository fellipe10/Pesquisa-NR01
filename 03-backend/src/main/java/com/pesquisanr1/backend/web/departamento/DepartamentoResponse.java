package com.pesquisanr1.backend.web.departamento;

import com.pesquisanr1.backend.domain.departamento.Departamento;
import lombok.Getter;

@Getter
public class DepartamentoResponse {
    private final Long id;
    private final Long empresaId;
    private final String nome;
    private final boolean ativo;

    public DepartamentoResponse(Departamento d) {
        this.id = d.getId();
        this.empresaId = d.getEmpresa().getId();
        this.nome = d.getNome();
        this.ativo = d.isAtivo();
    }
}
