package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.dominio.DominioUnidade;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DominioUnidadeRepository extends JpaRepository<DominioUnidade, String> {
    List<DominioUnidade> findAllByOrderByOrdemAsc();
    Optional<DominioUnidade> findByDescricaoIgnoreCase(String descricao);
}
