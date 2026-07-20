package com.pesquisanr1.backend.web.common;

import java.time.OffsetDateTime;
import java.util.List;
import lombok.Getter;

@Getter
public class ErrorResponse {
    private final OffsetDateTime timestamp = OffsetDateTime.now();
    private final int status;
    private final String erro;
    private final List<String> detalhes;

    public ErrorResponse(int status, String erro, List<String> detalhes) {
        this.status = status;
        this.erro = erro;
        this.detalhes = detalhes;
    }
}
