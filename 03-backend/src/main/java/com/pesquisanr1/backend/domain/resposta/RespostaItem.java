package com.pesquisanr1.backend.domain.resposta;

import com.pesquisanr1.backend.domain.formulario.OpcaoResposta;
import com.pesquisanr1.backend.domain.formulario.Pergunta;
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

@Entity
@Table(name = "resposta_item", uniqueConstraints = @UniqueConstraint(columnNames = {"resposta_id", "pergunta_id"}))
@Getter
@Setter
@NoArgsConstructor
public class RespostaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resposta_id", nullable = false)
    private Resposta resposta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pergunta_id", nullable = false)
    private Pergunta pergunta;

    /** NULL para perguntas TEXTO_ABERTO. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "opcao_resposta_id")
    private OpcaoResposta opcaoResposta;

    /** Desnormalizado (1-4) para agregacoes rapidas do dashboard - ver CONTEXTO.md. */
    @Column(name = "valor_numerico")
    private Short valorNumerico;

    /** Usado apenas nas perguntas abertas. */
    @Column(name = "texto_livre", columnDefinition = "text")
    private String textoLivre;
}
