package com.pesquisanr1.backend.web.formulario;

import com.pesquisanr1.backend.domain.formulario.FormularioVersao;
import java.util.List;
import lombok.Getter;

@Getter
public class FormularioVersaoResponse {
    private final Long id;
    private final Long formularioModeloId;
    private final String nomeFormulario;
    private final Integer numeroVersao;
    private final boolean publicada;
    private final List<BlocoResponse> blocos;

    public FormularioVersaoResponse(FormularioVersao v, List<BlocoResponse> blocos) {
        this.id = v.getId();
        this.formularioModeloId = v.getFormularioModelo().getId();
        this.nomeFormulario = v.getFormularioModelo().getNome();
        this.numeroVersao = v.getNumeroVersao();
        this.publicada = v.isPublicada();
        this.blocos = blocos;
    }
}
