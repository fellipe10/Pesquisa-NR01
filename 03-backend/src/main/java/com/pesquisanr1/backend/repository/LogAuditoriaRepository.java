package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.auditoria.LogAuditoria;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogAuditoriaRepository extends JpaRepository<LogAuditoria, Long> {
    List<LogAuditoria> findByEntidadeAndEntidadeId(String entidade, Long entidadeId);
}
