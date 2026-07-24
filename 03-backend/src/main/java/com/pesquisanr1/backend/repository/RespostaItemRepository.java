package com.pesquisanr1.backend.repository;

import com.pesquisanr1.backend.domain.resposta.RespostaItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RespostaItemRepository extends JpaRepository<RespostaItem, Long> {

    List<RespostaItem> findByRespostaId(Long respostaId);

    /** Media de risco (1-4, ja normalizada - ver CONTEXTO.md) por dimensao/bloco de uma pesquisa. */
    @Query("select b.id as blocoId, b.nome as nome, avg(ri.valorNumerico) as media "
            + "from RespostaItem ri join ri.pergunta p join p.bloco b join ri.resposta r "
            + "where r.pesquisa.id = :pesquisaId and ri.valorNumerico is not null "
            + "group by b.id, b.nome, b.ordem order by b.ordem")
    List<RiscoPorDimensaoProjection> mediaRiscoPorDimensao(@Param("pesquisaId") Long pesquisaId);

    /**
     * Contagem de respostas favoraveis (valor 1-2) vs desfavoraveis (valor
     * 3-4) por dimensao, para o par "Ótimo/Bom" / "Regular/Ruim" do
     * dashboard - ver FavorabilidadePorDimensaoProjection para o porque.
     */
    @Query("select b.id as blocoId, b.nome as nome, "
            + "sum(case when ri.valorNumerico <= 2 then 1L else 0L end) as favoraveis, "
            + "sum(case when ri.valorNumerico >= 3 then 1L else 0L end) as desfavoraveis, "
            + "count(ri) as total "
            + "from RespostaItem ri join ri.pergunta p join p.bloco b join ri.resposta r "
            + "where r.pesquisa.id = :pesquisaId and ri.valorNumerico is not null "
            + "group by b.id, b.nome, b.ordem order by b.ordem")
    List<FavorabilidadePorDimensaoProjection> favorabilidadePorDimensao(@Param("pesquisaId") Long pesquisaId);

    /** Media de risco por departamento de uma pesquisa (so considera respostas com departamento preenchido). */
    @Query("select r.departamento.id as departamentoId, r.departamento.nome as nome, avg(ri.valorNumerico) as media "
            + "from RespostaItem ri join ri.resposta r "
            + "where r.pesquisa.id = :pesquisaId and ri.valorNumerico is not null and r.departamento is not null "
            + "group by r.departamento.id, r.departamento.nome order by r.departamento.nome")
    List<RiscoPorDepartamentoProjection> mediaRiscoPorDepartamento(@Param("pesquisaId") Long pesquisaId);

    /** Media geral de risco de uma pesquisa (todas as perguntas fechadas, todas as dimensoes). */
    @Query("select avg(ri.valorNumerico) from RespostaItem ri join ri.resposta r "
            + "where r.pesquisa.id = :pesquisaId and ri.valorNumerico is not null")
    Double mediaRiscoGeral(@Param("pesquisaId") Long pesquisaId);

    /** Media de risco por pergunta especifica (todas as respostas, sem quebra por departamento). */
    @Query("select p.id as perguntaId, p.texto as texto, b.nome as blocoNome, avg(ri.valorNumerico) as media "
            + "from RespostaItem ri join ri.pergunta p join p.bloco b join ri.resposta r "
            + "where r.pesquisa.id = :pesquisaId and ri.valorNumerico is not null "
            + "group by p.id, p.texto, b.nome, b.ordem, p.ordem order by b.ordem, p.ordem")
    List<RiscoPorPerguntaProjection> mediaRiscoPorPergunta(@Param("pesquisaId") Long pesquisaId);

    /** Media de risco por pergunta cruzada com departamento (usado no filtro combinado do dashboard). */
    @Query("select p.id as perguntaId, p.texto as texto, b.nome as blocoNome, "
            + "r.departamento.id as departamentoId, r.departamento.nome as departamentoNome, "
            + "avg(ri.valorNumerico) as media "
            + "from RespostaItem ri join ri.pergunta p join p.bloco b join ri.resposta r "
            + "where r.pesquisa.id = :pesquisaId and ri.valorNumerico is not null and r.departamento is not null "
            + "group by p.id, p.texto, b.nome, b.ordem, p.ordem, r.departamento.id, r.departamento.nome "
            + "order by b.ordem, p.ordem, r.departamento.nome")
    List<RiscoPorPerguntaDepartamentoProjection> mediaRiscoPorPerguntaEDepartamento(@Param("pesquisaId") Long pesquisaId);

    /**
     * Uma linha por resposta_item (sem agregacao), com a pergunta/opcao
     * marcada e toda a segmentacao da resposta - usado pela tela "Detalhes
     * por pergunta" (distribuicao literal das respostas, estilo Google
     * Forms), que filtra e agrupa esses dados no frontend por qualquer
     * combinacao de departamento/unidade/GHE/grupo ocupacional/sexo/faixa
     * etaria/tempo de empresa.
     *
     * Importante: todos os campos de segmentacao (e opcaoResposta, nulo em
     * perguntas TEXTO_ABERTO) sao opcionais, entao os joins abaixo precisam
     * ser "left join" explicitos - navegar um atributo nao-id de uma
     * associacao opcional via path implicito (ex.: "r.departamento.nome")
     * vira INNER JOIN por padrao no JPQL/Hibernate, o que descartaria da
     * consulta qualquer resposta com algum desses campos em branco (ex.:
     * sexo/faixa etaria, que sao opcionais mesmo em resposta identificada).
     */
    @Query("select ri.pergunta.id as perguntaId, op.id as opcaoRespostaId, ri.textoLivre as textoLivre, "
            + "dep.id as departamentoId, dep.nome as departamentoNome, "
            + "un.codigo as unidadeCodigo, un.descricao as unidadeDescricao, "
            + "gheDom.codigo as gheCodigo, gheDom.descricao as gheDescricao, "
            + "grp.id as grupoOcupacionalId, grp.descricao as grupoOcupacionalDescricao, "
            + "sx.id as sexoId, sx.descricao as sexoDescricao, "
            + "fe.id as faixaEtariaId, fe.descricao as faixaEtariaDescricao, "
            + "te.id as tempoEmpresaId, te.descricao as tempoEmpresaDescricao "
            + "from RespostaItem ri "
            + "join ri.resposta r "
            + "left join ri.opcaoResposta op "
            + "left join r.departamento dep "
            + "left join r.unidade un "
            + "left join r.ghe gheDom "
            + "left join r.grupoOcupacional grp "
            + "left join r.sexo sx "
            + "left join r.faixaEtaria fe "
            + "left join r.tempoEmpresa te "
            + "where r.pesquisa.id = :pesquisaId")
    List<RespostaDetalheProjection> respostasDetalhadasPorPesquisa(@Param("pesquisaId") Long pesquisaId);
}
