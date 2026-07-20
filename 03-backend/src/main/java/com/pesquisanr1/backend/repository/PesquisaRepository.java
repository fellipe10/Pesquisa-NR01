package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.pesquisa.Pesquisa;
import com.pesquisanr1.backend.domain.pesquisa.StatusPesquisa;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PesquisaRepository extends JpaRepository<Pesquisa, Long> {
    List<Pesquisa> findByEmpresaId(Long empresaId);
    Optional<Pesquisa> findByLinkToken(UUID linkToken);

    // join fetch empresa: usado no fluxo publico (RespostaService.buscarPesquisaAtivaPorToken),
    // onde a transacao fecha antes do controller montar PesquisaPublicaResponse
    // (que le campos de pesquisa.getEmpresa(), nao so o id) - sem o fetch aqui,
    // isso dispararia LazyInitializationException (mesmo problema documentado
    // em RespostaPublicaController para formularioVersao).
    @Query("select p from Pesquisa p join fetch p.empresa where p.linkToken = :linkToken")
    Optional<Pesquisa> findByLinkTokenComEmpresa(@Param("linkToken") UUID linkToken);

    // Usado pelo job de encerramento automatico (PesquisaEncerramentoJob) -
    // pesquisas ainda ATIVA cujo prazo (dataFim) ja passou.
    List<Pesquisa> findByStatusAndDataFimBefore(StatusPesquisa status, OffsetDateTime momento);
}
