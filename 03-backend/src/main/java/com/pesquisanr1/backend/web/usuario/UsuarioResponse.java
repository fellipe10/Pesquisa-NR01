package com.pesquisanr1.backend.web.usuario;

import com.pesquisanr1.backend.domain.usuario.Usuario;
import lombok.Getter;

@Getter
public class UsuarioResponse {
    private final Long id;
    private final String nome;
    private final String email;
    private final String papel;
    private final Long empresaId;
    private final boolean ativo;

    public UsuarioResponse(Usuario u) {
        this.id = u.getId();
        this.nome = u.getNome();
        this.email = u.getEmail();
        this.papel = u.getPapel().name();
        // .getId() em associacao lazy nao dispara ida ao banco (mesmo padrao
        // ja usado em DepartamentoResponse/EmpresaResponse), seguro mesmo
        // fora de uma transacao ativa.
        this.empresaId = u.getEmpresa() != null ? u.getEmpresa().getId() : null;
        this.ativo = u.isAtivo();
    }
}
