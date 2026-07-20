package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.dominio.DominioSexo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DominioSexoRepository extends JpaRepository<DominioSexo, Short> {
    List<DominioSexo> findAllByOrderByOrdemAsc();
}
