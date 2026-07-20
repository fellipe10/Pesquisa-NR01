package com.pesquisanr1.backend.web.dominio;

import com.pesquisanr1.backend.domain.dominio.DominioFaixaEtaria;
import com.pesquisanr1.backend.domain.dominio.DominioGhe;
import com.pesquisanr1.backend.domain.dominio.DominioGrupoOcupacional;
import com.pesquisanr1.backend.domain.dominio.DominioSexo;
import com.pesquisanr1.backend.domain.dominio.DominioTempoEmpresa;
import com.pesquisanr1.backend.domain.dominio.DominioUnidade;
import lombok.Getter;

/**
 * Opcao generica de uma tabela de dominio (segmentacao do questionario NR-1,
 * escopo 5.2 a 5.7). O identificador e sempre exposto como String - para
 * Unidade/GHE ja e String (codigo tipo "UN-01"); para os demais (id numerico
 * SMALLINT) e convertido com String.valueOf, e o frontend converte de volta
 * para numero antes de enviar no submit (mesmo padrao ja usado com
 * departamentoId).
 */
@Getter
public class DominioOpcaoResponse {
    private final String id;
    private final String descricao;

    public DominioOpcaoResponse(String id, String descricao) {
        this.id = id;
        this.descricao = descricao;
    }

    public DominioOpcaoResponse(DominioUnidade u) {
        this(u.getCodigo(), u.getDescricao());
    }

    public DominioOpcaoResponse(DominioGhe g) {
        this(g.getCodigo(), g.getDescricao());
    }

    public DominioOpcaoResponse(DominioGrupoOcupacional g) {
        this(String.valueOf(g.getId()), g.getDescricao());
    }

    public DominioOpcaoResponse(DominioTempoEmpresa t) {
        this(String.valueOf(t.getId()), t.getDescricao());
    }

    public DominioOpcaoResponse(DominioSexo s) {
        this(String.valueOf(s.getId()), s.getDescricao());
    }

    public DominioOpcaoResponse(DominioFaixaEtaria f) {
        this(String.valueOf(f.getId()), f.getDescricao());
    }
}
