package com.pesquisanr1.backend.domain.resposta;

import com.pesquisanr1.backend.domain.colaborador.Colaborador;
import com.pesquisanr1.backend.domain.departamento.Departamento;
import com.pesquisanr1.backend.domain.dominio.DominioFaixaEtaria;
import com.pesquisanr1.backend.domain.dominio.DominioGhe;
import com.pesquisanr1.backend.domain.dominio.DominioGrupoOcupacional;
import com.pesquisanr1.backend.domain.dominio.DominioSexo;
import com.pesquisanr1.backend.domain.dominio.DominioTempoEmpresa;
import com.pesquisanr1.backend.domain.dominio.DominioUnidade;
import com.pesquisanr1.backend.domain.pesquisa.Pesquisa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Submissao do colaborador via link publico. Os campos de segmentacao (snapshot)
 * sao sempre gravados, mesmo quando a resposta e anonima (colaborador = NULL),
 * conforme escopo item 5.4 - necessario para os recortes analiticos do dashboard.
 */
@Entity
@Table(name = "resposta")
@Getter
@Setter
@NoArgsConstructor
public class Resposta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pesquisa_id", nullable = false)
    private Pesquisa pesquisa;

    /** NULL se a resposta for anonima. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "colaborador_id")
    private Colaborador colaborador;

    @Column(name = "identificado", nullable = false)
    private boolean identificado = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "departamento_id")
    private Departamento departamento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidade_codigo")
    private DominioUnidade unidade;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ghe_codigo")
    private DominioGhe ghe;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_ocupacional_id")
    private DominioGrupoOcupacional grupoOcupacional;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tempo_empresa_id")
    private DominioTempoEmpresa tempoEmpresa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sexo_id")
    private DominioSexo sexo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "faixa_etaria_id")
    private DominioFaixaEtaria faixaEtaria;

    /** Consentimento LGPD (escopo 5.7) - momento em que o colaborador aceitou antes de responder. */
    @Column(name = "consentimento_aceito_em")
    private OffsetDateTime consentimentoAceitoEm;

    /** Protecao contra respostas duplicadas/automatizadas (escopo 5.4). */
    @Column(name = "dispositivo_hash", length = 64)
    private String dispositivoHash;

    @CreationTimestamp
    @Column(name = "iniciado_em", nullable = false, updatable = false)
    private OffsetDateTime iniciadoEm;

    @Column(name = "concluido_em")
    private OffsetDateTime concluidoEm;
}
