package com.pesquisanr1.backend.domain.formulario;

import com.pesquisanr1.backend.domain.common.CriadoEmAuditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Versao imutavel de um FormularioModelo. Cada publicacao gera uma nova versao;
 * pesquisas ja disparadas continuam referenciando a versao antiga (escopo 5.3:
 * "alteracoes nao afetam respostas ja coletadas de uma pesquisa em andamento").
 */
@Entity
@Table(name = "formulario_versao", uniqueConstraints = @UniqueConstraint(columnNames = {"formulario_modelo_id", "numero_versao"}))
@Getter
@Setter
@NoArgsConstructor
public class FormularioVersao extends CriadoEmAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formulario_modelo_id", nullable = false)
    private FormularioModelo formularioModelo;

    @Column(name = "numero_versao", nullable = false)
    private Integer numeroVersao;

    @Column(name = "publicada", nullable = false)
    private boolean publicada = false;
}
