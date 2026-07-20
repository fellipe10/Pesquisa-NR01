package com.pesquisanr1.backend.web.dashboard;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardResponse {
    private Long pesquisaId;
    private long totalRespostas;
    private long respondentesConcluidos;
    private long colaboradoresAtivos;
    private Double taxaAdesao;
    private Double riscoGeralMedia;
    private String riscoGeralNivel;
    private List<DimensaoRiscoResponse> porDimensao;
    private List<DepartamentoRiscoResponse> porDepartamento;
    // Media por pergunta (geral, sem quebra por departamento).
    private List<PerguntaRiscoResponse> porPergunta;
    // Media por pergunta cruzada com departamento - usado pelo filtro
    // combinado (departamento + pergunta) no frontend.
    private List<PerguntaRiscoResponse> porPerguntaDepartamento;
}
