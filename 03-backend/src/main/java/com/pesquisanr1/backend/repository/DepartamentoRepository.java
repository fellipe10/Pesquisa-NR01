package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.departamento.Departamento;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartamentoRepository extends JpaRepository<Departamento, Long> {
    List<Departamento> findByEmpresaId(Long empresaId);
    List<Departamento> findByEmpresaIdAndAtivoTrue(Long empresaId);
    Optional<Departamento> findByEmpresaIdAndNomeIgnoreCase(Long empresaId, String nome);
}
