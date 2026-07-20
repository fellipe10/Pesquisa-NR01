package com.pesquisanr1.backend.web.dominio;

import java.util.List;
import lombok.Getter;

/**
 * Catalogos fixos de segmentacao do questionario NR-1 (escopo 5.2 a 5.7),
 * enviados junto com o link publico da pesquisa para montar a Etapa 1 do
 * formulario (perfil do respondente, antes das perguntas).
 */
@Getter
public class DominiosResponse {
    private final List<DominioOpcaoResponse> unidades;
    private final List<DominioOpcaoResponse> ghe;
    private final List<DominioOpcaoResponse> gruposOcupacionais;
    private final List<DominioOpcaoResponse> temposEmpresa;
    private final List<DominioOpcaoResponse> sexos;
    private final List<DominioOpcaoResponse> faixasEtarias;

    public DominiosResponse(
            List<DominioOpcaoResponse> unidades,
            List<DominioOpcaoResponse> ghe,
            List<DominioOpcaoResponse> gruposOcupacionais,
            List<DominioOpcaoResponse> temposEmpresa,
            List<DominioOpcaoResponse> sexos,
            List<DominioOpcaoResponse> faixasEtarias) {
        this.unidades = unidades;
        this.ghe = ghe;
        this.gruposOcupacionais = gruposOcupacionais;
        this.temposEmpresa = temposEmpresa;
        this.sexos = sexos;
        this.faixasEtarias = faixasEtarias;
    }
}
