package com.pesquisanr1.backend.domain.auditoria;

import com.pesquisanr1.backend.domain.common.CriadoEmAuditable;
import com.pesquisanr1.backend.domain.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Rastreio de quem criou/alterou formularios e disparou pesquisas - requisito
 * de auditabilidade do escopo (secao 7), relevante para comprovacao de
 * conformidade com a NR-1.
 */
@Entity
@Table(name = "log_auditoria")
@Getter
@Setter
@NoArgsConstructor
public class LogAuditoria extends CriadoEmAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    /** Ex: CRIACAO, EDICAO, PUBLICACAO, DISPARO_PESQUISA. */
    @Column(name = "acao", nullable = false, length = 50)
    private String acao;

    /** Ex: FORMULARIO_MODELO, PESQUISA, EMPRESA. */
    @Column(name = "entidade", nullable = false, length = 50)
    private String entidade;

    @Column(name = "entidade_id")
    private Long entidadeId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "detalhes", columnDefinition = "jsonb")
    private String detalhes;
}
