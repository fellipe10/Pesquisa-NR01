package com.pesquisanr1.backend.web.pesquisa;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PesquisaRequest {

    @NotNull
    private Long empresaId;

    @NotNull
    private Long formularioVersaoId;

    @NotBlank
    private String nomeCiclo;

    private boolean permiteRespostaAnonima = true;

    private OffsetDateTime dataInicio;
    private OffsetDateTime dataFim;

    // Forma mais simples de definir o prazo (ex: "5 dias") - se preenchido e
    // dataFim nao for informado explicitamente, dataFim = dataInicio + duracaoDias.
    private Integer duracaoDias;

    /** Vazio/nulo = pesquisa vale para toda a empresa (ver escopo 5.4/5.5). */
    private List<Long> departamentosAlvoIds;
}
