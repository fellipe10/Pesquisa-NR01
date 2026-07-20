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

/** Bloco = dimensao/categoria de perguntas (ex.: "Demandas de Trabalho"). */
@Entity
@Table(name = "bloco")
@Getter
@Setter
@NoArgsConstructor
public class Bloco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formulario_versao_id", nullable = false)
    private FormularioVersao formularioVersao;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "ordem", nullable = false)
    private Short ordem;
}
