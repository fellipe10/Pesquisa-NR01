package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.formulario.OpcaoResposta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpcaoRespostaRepository extends JpaRepository<OpcaoResposta, Long> {
    List<OpcaoResposta> findByPerguntaIdOrderByOrdemAsc(Long perguntaId);
}
