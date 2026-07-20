package com.pesquisanr1.backend.domain.pesquisa;

import com.pesquisanr1.backend.domain.common.Auditable;
import com.pesquisanr1.backend.domain.empresa.Empresa;
import com.pesquisanr1.backend.domain.formulario.FormularioVersao;
import com.pesquisanr1.backend.domain.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Ciclo/disparo de uma versao de formulario para uma empresa cliente. */
@Entity
@Table(name = "pesquisa")
@Getter
@Setter
@NoArgsConstructor
public class Pesquisa extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formulario_versao_id", nullable = false)
    private FormularioVersao formularioVersao;

    @Column(name = "nome_ciclo", nullable = false, length = 150)
    private String nomeCiclo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusPesquisa status = StatusPesquisa.RASCUNHO;

    @Column(name = "permite_resposta_anonima", nullable = false)
    private boolean permiteRespostaAnonima = true;

    /**
     * Base do link publico de resposta (escopo 5.4). Gerado no app (nao depende
     * do DEFAULT gen_random_uuid() do banco) para garantir que o objeto em
     * memoria ja tenha o token logo apos a construcao.
     */
    @Column(name = "link_token", nullable = false, unique = true)
    private UUID linkToken = UUID.randomUUID();

    @Column(name = "data_inicio")
    private OffsetDateTime dataInicio;

    @Column(name = "data_fim")
    private OffsetDateTime dataFim;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "criado_por_usuario_id")
    private Usuario criadoPor;
}
