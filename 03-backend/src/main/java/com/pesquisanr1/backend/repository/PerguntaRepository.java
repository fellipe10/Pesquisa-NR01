package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.formulario.Pergunta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerguntaRepository extends JpaRepository<Pergunta, Long> {
    List<Pergunta> findByBlocoIdOrderByOrdemAsc(Long blocoId);
}
