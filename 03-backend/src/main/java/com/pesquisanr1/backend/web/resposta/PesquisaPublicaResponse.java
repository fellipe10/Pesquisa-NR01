package com.pesquisanr1.backend.web.resposta;

import com.pesquisanr1.backend.domain.pesquisa.Pesquisa;
import com.pesquisanr1.backend.web.departamento.DepartamentoResponse;
import com.pesquisanr1.backend.web.dominio.DominiosResponse;
import com.pesquisanr1.backend.web.formulario.FormularioVersaoResponse;
import java.util.List;
import lombok.Getter;

/** Payload retornado ao colaborador ao abrir o link publico da pesquisa. */
@Getter
public class PesquisaPublicaResponse {
    private final Long pesquisaId;
    private final String nomeCiclo;
    private final boolean permiteRespostaAnonima;
    private final FormularioVersaoResponse formulario;
    // Departamentos ativos da empresa - usado para o colaborador informar em
    // qual departamento trabalha (opcional), permitindo filtro por
    // departamento no dashboard mesmo em respostas anonimas.
    private final List<DepartamentoResponse> departamentos;
    // Catalogos fixos de segmentacao (Unidade/GHE/Grupo Ocupacional/Tempo de
    // Empresa/Sexo/Faixa Etaria) - Etapa 1 do formulario publico (escopo 5.2 a 5.7).
    private final DominiosResponse dominios;
    // Texto de abertura/consentimento customizavel por empresa (Fase A - ver
    // RASCUNHO.docx), mostrado ao colaborador antes da Etapa 1. Pode ser nulo
    // se a empresa ainda nao tiver preenchido.
    private final String textoAberturaFormulario;
    private final String responsavelTecnicoNome;
    private final String responsavelTecnicoCrp;

    public PesquisaPublicaResponse(
            Pesquisa pesquisa,
            FormularioVersaoResponse formulario,
            List<DepartamentoResponse> departamentos,
            DominiosResponse dominios) {
        this.pesquisaId = pesquisa.getId();
        this.nomeCiclo = pesquisa.getNomeCiclo();
        this.permiteRespostaAnonima = pesquisa.isPermiteRespostaAnonima();
        this.formulario = formulario;
        this.departamentos = departamentos;
        this.dominios = dominios;
        this.textoAberturaFormulario = pesquisa.getEmpresa().getTextoAberturaFormulario();
        this.responsavelTecnicoNome = pesquisa.getEmpresa().getResponsavelTecnicoNome();
        this.responsavelTecnicoCrp = pesquisa.getEmpresa().getResponsavelTecnicoCrp();
    }
}
