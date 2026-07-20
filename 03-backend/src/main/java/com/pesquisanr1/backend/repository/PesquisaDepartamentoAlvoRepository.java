package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.pesquisa.PesquisaDepartamentoAlvo;
import com.pesquisanr1.backend.domain.pesquisa.PesquisaDepartamentoAlvoId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PesquisaDepartamentoAlvoRepository
        extends JpaRepository<PesquisaDepartamentoAlvo, PesquisaDepartamentoAlvoId> {
    List<PesquisaDepartamentoAlvo> findByPesquisaId(Long pesquisaId);
}
