package com.pesquisanr1.backend.domain.empresa;

import com.pesquisanr1.backend.domain.common.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Tenant da plataforma: empresa cliente do consultor de RH. */
@Entity
@Table(name = "empresa")
@Getter
@Setter
@NoArgsConstructor
public class Empresa extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "razao_social", nullable = false, length = 255)
    private String razaoSocial;

    @Column(name = "nome_fantasia", length = 255)
    private String nomeFantasia;

    @Column(name = "cnpj", nullable = false, unique = true, length = 14)
    private String cnpj;

    @Column(name = "contato_nome", length = 150)
    private String contatoNome;

    @Column(name = "contato_email", length = 150)
    private String contatoEmail;

    @Column(name = "contato_telefone", length = 20)
    private String contatoTelefone;

    // Headcount total da empresa, informado manualmente pelo consultor/admin.
    // Usado como denominador da taxa de adesao no dashboard quando preenchido
    // (> 0); sem isso, empresas que nao cadastram todo mundo no sistema
    // (comum quando a pesquisa e majoritariamente anonima) tinham a adesao
    // calculada só sobre quem já está cadastrado, o que deixa o grafico
    // sempre ~100% (sempre verde).
    @Column(name = "quantidade_colaboradores")
    private Integer quantidadeColaboradores;

    @Column(name = "ativo", nullable = false)
    private boolean ativo = true;

    // Campos usados na geracao automatica do Relatorio Tecnico Final
    // (Instituto DHI) e no texto de abertura/consentimento do formulario
    // publico - ver V6__empresa_relatorio_e_texto_abertura.sql.
    @Column(name = "cidade", length = 100)
    private String cidade;

    @Column(name = "uf", length = 2)
    private String uf;

    @Column(name = "responsavel_tecnico_nome", length = 150)
    private String responsavelTecnicoNome;

    @Column(name = "responsavel_tecnico_crp", length = 20)
    private String responsavelTecnicoCrp;

    @Column(name = "texto_abertura_formulario", columnDefinition = "TEXT")
    private String textoAberturaFormulario;
}
