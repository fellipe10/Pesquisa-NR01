package com.pesquisanr1.backend.web.empresa;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmpresaRequest {

    @NotBlank
    private String razaoSocial;

    private String nomeFantasia;

    @NotBlank
    @Pattern(regexp = "\\d{14}", message = "CNPJ deve ter 14 digitos numericos")
    private String cnpj;

    private String contatoNome;
    private String contatoEmail;
    private String contatoTelefone;

    // Headcount total (opcional) - ver comentario em Empresa.java.
    private Integer quantidadeColaboradores;

    // Usados na geracao do Relatorio Tecnico Final e no texto de abertura do
    // formulario publico - ver comentario em Empresa.java.
    private String cidade;
    private String uf;
    private String responsavelTecnicoNome;
    private String responsavelTecnicoCrp;
    private String textoAberturaFormulario;
}
