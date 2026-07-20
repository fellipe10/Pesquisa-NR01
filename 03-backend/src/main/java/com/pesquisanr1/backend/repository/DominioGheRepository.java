package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.dominio.DominioGhe;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DominioGheRepository extends JpaRepository<DominioGhe, String> {
    List<DominioGhe> findAllByOrderByOrdemAsc();
    Optional<DominioGhe> findByDescricaoIgnoreCase(String descricao);
}
