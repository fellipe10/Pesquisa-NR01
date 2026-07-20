package com.pesquisanr1.backend.web.dashboard;

import com.pesquisanr1.backend.repository.RespostaDetalheProjection;
import lombok.Getter;

/** Ver RespostaDetalheProjection - mesma linha, exposta como JSON. */
@Getter
public class RespostaDetalheResponse {
    private final Long perguntaId;
    private final Long opcaoRespostaId;
    private final String textoLivre;
    private final Long departamentoId;
    private final String departamentoNome;
    private final String unidadeCodigo;
    private final String unidadeDescricao;
    private final String gheCodigo;
    private final String gheDescricao;
    private final Short grupoOcupacionalId;
    private final String grupoOcupacionalDescricao;
    private final Short sexoId;
    private final String sexoDescricao;
    private final Short faixaEtariaId;
    private final String faixaEtariaDescricao;
    private final Short tempoEmpresaId;
    private final String tempoEmpresaDescricao;

    public RespostaDetalheResponse(RespostaDetalheProjection p) {
        this.perguntaId = p.getPerguntaId();
        this.opcaoRespostaId = p.getOpcaoRespostaId();
        this.textoLivre = p.getTextoLivre();
        this.departamentoId = p.getDepartamentoId();
        this.departamentoNome = p.getDepartamentoNome();
        this.unidadeCodigo = p.getUnidadeCodigo();
        this.unidadeDescricao = p.getUnidadeDescricao();
        this.gheCodigo = p.getGheCodigo();
        this.gheDescricao = p.getGheDescricao();
        this.grupoOcupacionalId = p.getGrupoOcupacionalId();
        this.grupoOcupacionalDescricao = p.getGrupoOcupacionalDescricao();
        this.sexoId = p.getSexoId();
        this.sexoDescricao = p.getSexoDescricao();
        this.faixaEtariaId = p.getFaixaEtariaId();
        this.faixaEtariaDescricao = p.getFaixaEtariaDescricao();
        this.tempoEmpresaId = p.getTempoEmpresaId();
        this.tempoEmpresaDescricao = p.getTempoEmpresaDescricao();
    }
}
