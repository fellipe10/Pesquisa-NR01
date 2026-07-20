package com.pesquisanr1.backend.web.departamento;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DepartamentoRequest {

    @NotNull
    private Long empresaId;

    @NotBlank
    private String nome;
}
