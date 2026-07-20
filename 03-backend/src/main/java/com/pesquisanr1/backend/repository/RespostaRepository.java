package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.resposta.Resposta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RespostaRepository extends JpaRepository<Resposta, Long> {
    List<Resposta> findByPesquisaId(Long pesquisaId);
    long countByPesquisaId(Long pesquisaId);
    long countByPesquisaIdAndConcluidoEmIsNotNull(Long pesquisaId);
    boolean existsByPesquisaIdAndColaboradorId(Long pesquisaId, Long colaboradorId);
    boolean existsByPesquisaIdAndDispositivoHash(Long pesquisaId, String dispositivoHash);

    // Usado na Secao 5 (Caracterizacao da Amostra) do Relatorio Tecnico Final -
    // uma linha por submissao (nao por RespostaItem). Mesmo cuidado de JOIN do
    // RespostaItemRepository.respostasDetalhadasPorPesquisa: toda associacao e
    // opcional (nullable), entao precisa de "left join" explicito, senao o
    // Hibernate usa INNER JOIN implicito no caminho e derruba silenciosamente
    // as respostas que nao preencheram aquele campo de segmentacao.
    @Query("select "
            + "un.descricao as unidadeDescricao, "
            + "gheDom.descricao as gheDescricao, "
            + "grp.descricao as grupoOcupacionalDescricao, "
            + "te.descricao as tempoEmpresaDescricao, "
            + "sx.descricao as sexoDescricao, "
            + "fe.descricao as faixaEtariaDescricao "
            + "from Resposta r "
            + "left join r.unidade un "
            + "left join r.ghe gheDom "
            + "left join r.grupoOcupacional grp "
            + "left join r.tempoEmpresa te "
            + "left join r.sexo sx "
            + "left join r.faixaEtaria fe "
            + "where r.pesquisa.id = :pesquisaId")
    List<RespostaAmostraProjection> respostasParaAmostra(@Param("pesquisaId") Long pesquisaId);
}
