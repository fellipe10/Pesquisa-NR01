package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.dominio.DominioFaixaEtaria;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DominioFaixaEtariaRepository extends JpaRepository<DominioFaixaEtaria, Short> {
    List<DominioFaixaEtaria> findAllByOrderByOrdemAsc();
}
