package com.pesquisanr1.backend.domain.formulario;

import com.pesquisanr1.backend.domain.common.Auditable;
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

/**
 * Modelo de formulario, reutilizavel entre empresas clientes (escopo 5.3).
 * Nao tem empresa_id: e global, propriedade do Consultor.
 */
@Entity
@Table(name = "formulario_modelo")
@Getter
@Setter
@NoArgsConstructor
public class FormularioModelo extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "descricao", columnDefinition = "text")
    private String descricao;

    /** NULL possivel no seed inicial (ver V2); preenchido quando um Consultor real cria/edita. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "criado_por_usuario_id")
    private Usuario criadoPor;
}
