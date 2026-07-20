package com.pesquisanr1.backend.web.common;

import com.pesquisanr1.backend.domain.usuario.Papel;
import com.pesquisanr1.backend.security.UsuarioPrincipal;
import org.springframework.stereotype.Component;

/**
 * Garante o isolamento multi-tenant (escopo 5.1): o Consultor enxerga tudo;
 * o Admin da Empresa Cliente so pode acessar dados da propria empresa.
 */
@Component
public class TenantSecurity {

    public void exigirAcessoEmpresa(UsuarioPrincipal principal, Long empresaId) {
        boolean consultor = Papel.CONSULTOR.name().equals(principal.getPapel());
        if (consultor) {
            return;
        }
        if (principal.getEmpresaId() == null || !principal.getEmpresaId().equals(empresaId)) {
            throw new AcessoNegadoException("Usuario nao tem acesso a esta empresa");
        }
    }
}
