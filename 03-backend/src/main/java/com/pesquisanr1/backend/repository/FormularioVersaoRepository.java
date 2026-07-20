package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.formulario.FormularioVersao;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormularioVersaoRepository extends JpaRepository<FormularioVersao, Long> {
    List<FormularioVersao> findByFormularioModeloIdOrderByNumeroVersaoDesc(Long formularioModeloId);
    Optional<FormularioVersao> findByFormularioModeloIdAndPublicadaTrueOrderByNumeroVersaoDesc(Long formularioModeloId);
}
