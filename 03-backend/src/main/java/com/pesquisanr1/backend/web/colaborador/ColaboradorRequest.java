package com.pesquisanr1.backend.web.colaborador;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ColaboradorRequest {

    @NotNull
    private Long empresaId;

    private Long departamentoId;

    @NotBlank
    private String nome;

    private String email;
    private String unidadeCodigo;
    private String gheCodigo;
    private Short grupoOcupacionalId;
    private Short tempoEmpresaId;
}
