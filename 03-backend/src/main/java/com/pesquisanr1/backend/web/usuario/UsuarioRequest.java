package com.pesquisanr1.backend.web.usuario;

import com.pesquisanr1.backend.domain.usuario.Papel;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioRequest {

    @NotBlank
    private String nome;

    @NotBlank
    @Email(message = "E-mail invalido")
    private String email;

    /**
     * Obrigatoria ao criar (validada manualmente em UsuarioController.criar,
     * ja que aqui precisa ficar opcional para o mesmo DTO servir tambem o
     * PUT de atualizacao, que nao mexe em senha).
     */
    private String senha;

    @NotNull
    private Papel papel;

    /**
     * Obrigatorio quando papel = ADMIN_EMPRESA; deve ser nulo quando
     * papel = CONSULTOR (espelha a constraint chk_usuario_papel_empresa
     * do banco - validado em UsuarioController).
     */
    private Long empresaId;
}
