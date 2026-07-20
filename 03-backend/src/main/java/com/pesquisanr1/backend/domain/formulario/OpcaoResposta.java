package com.pesquisanr1.backend.domain.formulario;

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

/** Opcoes na ordem de valor 1->4 ja normalizada por risco (1=menor, 4=maior). */
@Entity
@Table(name = "opcao_resposta")
@Getter
@Setter
@NoArgsConstructor
public class OpcaoResposta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pergunta_id", nullable = false)
    private Pergunta pergunta;

    @Column(name = "texto", nullable = false, length = 100)
    private String texto;

    /** 1-4 para LIKERT; NULL nao se aplica (perguntas TEXTO_ABERTO nao tem linhas aqui). */
    @Column(name = "valor")
    private Short valor;

    @Column(name = "ordem", nullable = false)
    private Short ordem;
}
