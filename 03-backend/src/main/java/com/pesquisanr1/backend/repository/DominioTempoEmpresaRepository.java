package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.dominio.DominioTempoEmpresa;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DominioTempoEmpresaRepository extends JpaRepository<DominioTempoEmpresa, Short> {
    List<DominioTempoEmpresa> findAllByOrderByOrdemAsc();
    Optional<DominioTempoEmpresa> findByDescricaoIgnoreCase(String descricao);
}
