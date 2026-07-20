package com.pesquisanr1.backend.domain.usuario;

/** Espelha o CHECK constraint chk_usuario_papel_empresa em V1__schema_inicial.sql. */
public enum Papel {
    /** Super admin, dono da consultoria; empresa_id sempre NULL. */
    CONSULTOR,
    /** Admin de uma empresa cliente; empresa_id sempre preenchido. */
    ADMIN_EMPRESA
}
