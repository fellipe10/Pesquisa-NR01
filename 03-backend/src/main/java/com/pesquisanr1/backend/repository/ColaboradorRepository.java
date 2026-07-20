package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.colaborador.Colaborador;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColaboradorRepository extends JpaRepository<Colaborador, Long> {
    List<Colaborador> findByEmpresaId(Long empresaId);
    List<Colaborador> findByEmpresaIdAndDepartamentoId(Long empresaId, Long departamentoId);
    long countByEmpresaIdAndAtivoTrue(Long empresaId);
    Optional<Colaborador> findByEmpresaIdAndEmail(Long empresaId, String email);
}
