package com.pesquisanr1.backend.web.resposta;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RespostaItemRequest {

    @NotNull
    private Long perguntaId;

    /** Obrigatorio para perguntas LIKERT/MULTIPLA_ESCOLHA/SIM_NAO; nulo para TEXTO_ABERTO. */
    private Long opcaoRespostaId;

    /** Usado apenas nas perguntas TEXTO_ABERTO. */
    private String textoLivre;
}
