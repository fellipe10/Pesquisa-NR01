package com.pesquisanr1.backend.web.resposta;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RespostaSubmitRequest {

    /**
     * Preenchido se o colaborador optou por se identificar (escopo 5.4);
     * nulo/vazio = resposta anonima. Sem e-mail como chave de busca: cada
     * resposta identificada cria um colaborador novo com esse nome (decisao
     * explicita do Fellipe - nao tenta evitar duplicidade casando por nome,
     * ja que nomes podem se repetir).
     */
    private String nomeColaborador;

    /** Departamento e opcional (nem toda empresa cadastra departamentos). */
    private Long departamentoId;

    /**
     * Segmentacao obrigatoria do questionario NR-1 (escopo 5.2 a 5.5), mesmo
     * quando a resposta e anonima - necessaria para os recortes analiticos do
     * dashboard. Validada tambem no frontend (Etapa 1), mas repetida aqui
     * como defesa em profundidade.
     */
    @NotNull(message = "Unidade e obrigatoria")
    private String unidadeCodigo;

    @NotNull(message = "Grupo de exposicao (GHE) e obrigatorio")
    private String gheCodigo;

    @NotNull(message = "Grupo ocupacional e obrigatorio")
    private Short grupoOcupacionalId;

    @NotNull(message = "Tempo de empresa e obrigatorio")
    private Short tempoEmpresaId;

    /** Segmentacao demografica opcional (escopo 5.6 e 5.7). */
    private Short sexoId;
    private Short faixaEtariaId;

    /** Consentimento LGPD (escopo 5.7) - obrigatorio antes de responder. */
    @AssertTrue(message = "E necessario aceitar o consentimento antes de responder")
    private boolean consentimentoAceito;

    /** Fingerprint gerado no cliente, usado para reduzir respostas duplicadas/automatizadas. */
    private String dispositivoHash;

    @NotEmpty
    @Valid
    private List<RespostaItemRequest> itens;
}
