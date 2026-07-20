package com.pesquisanr1.backend.web.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponse {
    private final String token;
    private final String email;
    private final String papel;
    private final Long empresaId;
}
