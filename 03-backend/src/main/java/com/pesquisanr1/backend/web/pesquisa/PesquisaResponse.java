package com.pesquisanr1.backend.web.pesquisa;

import com.pesquisanr1.backend.domain.pesquisa.Pesquisa;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;

@Getter
public class PesquisaResponse {
    private final Long id;
    private final Long empresaId;
    private final Long formularioVersaoId;
    private final String nomeCiclo;
    private final String status;
    private final boolean permiteRespostaAnonima;
    private final UUID linkToken;
    private final String linkPublico;
    private final OffsetDateTime dataInicio;
    private final OffsetDateTime dataFim;

    // baseUrlFrontend = app.public-frontend-url (URL do frontend React), NAO a
    // URL do backend - o link publico precisa abrir a pagina de resposta (SPA),
    // nao o endpoint JSON da API.
    public PesquisaResponse(Pesquisa p, String baseUrlFrontend) {
        this.id = p.getId();
        this.empresaId = p.getEmpresa().getId();
        this.formularioVersaoId = p.getFormularioVersao().getId();
        this.nomeCiclo = p.getNomeCiclo();
        this.status = p.getStatus().name();
        this.permiteRespostaAnonima = p.isPermiteRespostaAnonima();
        this.linkToken = p.getLinkToken();
        this.linkPublico = baseUrlFrontend + "/publico/pesquisas/" + p.getLinkToken();
        this.dataInicio = p.getDataInicio();
        this.dataFim = p.getDataFim();
    }
}
