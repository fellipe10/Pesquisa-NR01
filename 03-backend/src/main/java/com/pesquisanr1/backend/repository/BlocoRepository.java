package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.formulario.Bloco;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlocoRepository extends JpaRepository<Bloco, Long> {
    List<Bloco> findByFormularioVersaoIdOrderByOrdemAsc(Long formularioVersaoId);
}
