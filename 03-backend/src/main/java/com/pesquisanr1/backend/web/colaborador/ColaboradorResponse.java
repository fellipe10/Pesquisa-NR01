package com.pesquisanr1.backend.web.colaborador;

import com.pesquisanr1.backend.domain.colaborador.Colaborador;
import lombok.Getter;

@Getter
public class ColaboradorResponse {
    private final Long id;
    private final Long empresaId;
    private final Long departamentoId;
    private final String departamentoNome;
    private final String nome;
    private final String email;
    private final boolean ativo;

    public ColaboradorResponse(Colaborador c) {
        this.id = c.getId();
        this.empresaId = c.getEmpresa().getId();
        this.departamentoId = c.getDepartamento() != null ? c.getDepartamento().getId() : null;
        this.departamentoNome = c.getDepartamento() != null ? c.getDepartamento().getNome() : null;
        this.nome = c.getNome();
        this.email = c.getEmail();
        this.ativo = c.isAtivo();
    }
}
