package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.dominio.DominioGrupoOcupacional;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DominioGrupoOcupacionalRepository extends JpaRepository<DominioGrupoOcupacional, Short> {
    List<DominioGrupoOcupacional> findAllByOrderByOrdemAsc();
    Optional<DominioGrupoOcupacional> findByDescricaoIgnoreCase(String descricao);
}
