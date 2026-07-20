package com.pesquisanr1.backend.web.empresa;

import com.pesquisanr1.backend.domain.empresa.Empresa;
import lombok.Getter;

@Getter
public class EmpresaResponse {
    private final Long id;
    private final String razaoSocial;
    private final String nomeFantasia;
    private final String cnpj;
    private final String contatoNome;
    private final String contatoEmail;
    private final String contatoTelefone;
    private final Integer quantidadeColaboradores;
    private final boolean ativo;
    private final String cidade;
    private final String uf;
    private final String responsavelTecnicoNome;
    private final String responsavelTecnicoCrp;
    private final String textoAberturaFormulario;

    public EmpresaResponse(Empresa e) {
        this.id = e.getId();
        this.razaoSocial = e.getRazaoSocial();
        this.nomeFantasia = e.getNomeFantasia();
        this.cnpj = e.getCnpj();
        this.contatoNome = e.getContatoNome();
        this.contatoEmail = e.getContatoEmail();
        this.contatoTelefone = e.getContatoTelefone();
        this.quantidadeColaboradores = e.getQuantidadeColaboradores();
        this.ativo = e.isAtivo();
        this.cidade = e.getCidade();
        this.uf = e.getUf();
        this.responsavelTecnicoNome = e.getResponsavelTecnicoNome();
        this.responsavelTecnicoCrp = e.getResponsavelTecnicoCrp();
        this.textoAberturaFormulario = e.getTextoAberturaFormulario();
    }
}
