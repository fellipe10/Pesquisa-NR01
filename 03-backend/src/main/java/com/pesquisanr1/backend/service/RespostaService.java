package com.pesquisanr1.backend.service;

import com.pesquisanr1.backend.domain.colaborador.Colaborador;
import com.pesquisanr1.backend.domain.departamento.Departamento;
import com.pesquisanr1.backend.domain.dominio.DominioFaixaEtaria;
import com.pesquisanr1.backend.domain.dominio.DominioGhe;
import com.pesquisanr1.backend.domain.dominio.DominioGrupoOcupacional;
import com.pesquisanr1.backend.domain.dominio.DominioSexo;
import com.pesquisanr1.backend.domain.dominio.DominioTempoEmpresa;
import com.pesquisanr1.backend.domain.dominio.DominioUnidade;
import com.pesquisanr1.backend.domain.empresa.Empresa;
import com.pesquisanr1.backend.domain.formulario.OpcaoResposta;
import com.pesquisanr1.backend.domain.formulario.Pergunta;
import com.pesquisanr1.backend.domain.pesquisa.Pesquisa;
import com.pesquisanr1.backend.domain.pesquisa.StatusPesquisa;
import com.pesquisanr1.backend.domain.resposta.Resposta;
import com.pesquisanr1.backend.domain.resposta.RespostaItem;
import com.pesquisanr1.backend.repository.ColaboradorRepository;
import com.pesquisanr1.backend.repository.DepartamentoRepository;
import com.pesquisanr1.backend.repository.DominioFaixaEtariaRepository;
import com.pesquisanr1.backend.repository.DominioGheRepository;
import com.pesquisanr1.backend.repository.DominioGrupoOcupacionalRepository;
import com.pesquisanr1.backend.repository.DominioSexoRepository;
import com.pesquisanr1.backend.repository.DominioTempoEmpresaRepository;
import com.pesquisanr1.backend.repository.DominioUnidadeRepository;
import com.pesquisanr1.backend.repository.OpcaoRespostaRepository;
import com.pesquisanr1.backend.repository.PerguntaRepository;
import com.pesquisanr1.backend.repository.PesquisaRepository;
import com.pesquisanr1.backend.repository.RespostaItemRepository;
import com.pesquisanr1.backend.repository.RespostaRepository;
import com.pesquisanr1.backend.web.common.RecursoNaoEncontradoException;
import com.pesquisanr1.backend.web.resposta.RespostaItemRequest;
import com.pesquisanr1.backend.web.resposta.RespostaSubmitRequest;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Submissao de respostas via link publico (escopo 5.4). Sem autenticacao -
 * o unico "segredo" e o UUID do link_token da pesquisa.
 */
@Service
@RequiredArgsConstructor
public class RespostaService {

    private final PesquisaRepository pesquisaRepository;
    private final RespostaRepository respostaRepository;
    private final RespostaItemRepository respostaItemRepository;
    private final ColaboradorRepository colaboradorRepository;
    private final DepartamentoRepository departamentoRepository;
    private final DominioUnidadeRepository dominioUnidadeRepository;
    private final DominioGheRepository dominioGheRepository;
    private final DominioGrupoOcupacionalRepository dominioGrupoOcupacionalRepository;
    private final DominioTempoEmpresaRepository dominioTempoEmpresaRepository;
    private final DominioSexoRepository dominioSexoRepository;
    private final DominioFaixaEtariaRepository dominioFaixaEtariaRepository;
    private final PerguntaRepository perguntaRepository;
    private final OpcaoRespostaRepository opcaoRespostaRepository;

    @Transactional(readOnly = true)
    public Pesquisa buscarPesquisaAtivaPorToken(UUID linkToken) {
        // join fetch empresa (ver PesquisaRepository) - o controller publico
        // acessa campos de pesquisa.getEmpresa() depois que esta transacao
        // ja fechou, entao a empresa precisa vir carregada de uma vez so.
        Pesquisa pesquisa = pesquisaRepository.findByLinkTokenComEmpresa(linkToken)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Link de pesquisa invalido"));
        if (pesquisa.getStatus() != StatusPesquisa.ATIVA) {
            throw new IllegalArgumentException("Esta pesquisa nao esta mais aceitando respostas");
        }
        // Checagem redundante ao job de encerramento automatico (PesquisaEncerramentoJob,
        // que roda de hora em hora): cobre a janela entre o prazo vencer e o job
        // ainda nao ter rodado, para o link parar de aceitar resposta na hora certa.
        if (pesquisa.getDataFim() != null && OffsetDateTime.now().isAfter(pesquisa.getDataFim())) {
            throw new IllegalArgumentException("Esta pesquisa nao esta mais aceitando respostas");
        }
        return pesquisa;
    }

    @Transactional
    public Resposta registrar(UUID linkToken, RespostaSubmitRequest request) {
        Pesquisa pesquisa = buscarPesquisaAtivaPorToken(linkToken);

        // Protecao basica contra reenvio/spam (escopo 5.4): o frontend gera um
        // identificador aleatorio por navegador (guardado em localStorage) e
        // reenvia sempre o mesmo valor. Se esse dispositivo ja enviou uma
        // resposta para esta mesma pesquisa, rejeita antes de gravar nada.
        // Nao e a prova de um usuario tecnico (limpar localStorage/outro
        // navegador contorna), mas cobre o caso comum de clique duplo/reload.
        String dispositivoHash = request.getDispositivoHash();
        if (dispositivoHash != null && !dispositivoHash.isBlank()
                && respostaRepository.existsByPesquisaIdAndDispositivoHash(pesquisa.getId(), dispositivoHash)) {
            throw new IllegalArgumentException("Este dispositivo ja enviou uma resposta para esta pesquisa");
        }

        String nome = request.getNomeColaborador();
        boolean identificado = nome != null && !nome.isBlank();
        // Se a pesquisa nao permite resposta anonima, o colaborador e obrigado a se identificar.
        if (!identificado && !pesquisa.isPermiteRespostaAnonima()) {
            throw new IllegalArgumentException("Esta pesquisa exige identificacao (nao aceita respostas anonimas)");
        }

        Resposta resposta = new Resposta();
        resposta.setPesquisa(pesquisa);
        resposta.setIdentificado(identificado);

        if (identificado) {
            // pesquisa foi carregada nesta mesma transacao (chamada acima participa
            // dela via propagation REQUIRED), entao o proxy lazy de getEmpresa() e
            // seguro de acessar aqui.
            Empresa empresa = pesquisa.getEmpresa();
            // Auto-cadastro sem chave de deduplicacao (decisao explicita do
            // Fellipe): cada resposta identificada cria um colaborador novo com
            // esse nome, sem tentar casar com um colaborador ja existente (nomes
            // podem se repetir, e nao ha e-mail para servir de identificador
            // confiavel). Por consequencia, a checagem de "colaborador ja
            // respondeu esta pesquisa" nao se aplica mais aqui - o colaborador e
            // sempre novo (a protecao contra reenvio agora e o dispositivoHash acima).
            Colaborador colaborador = new Colaborador();
            colaborador.setEmpresa(empresa);
            colaborador.setNome(nome);
            colaborador = colaboradorRepository.save(colaborador);
            resposta.setColaborador(colaborador);
        }

        if (request.getDepartamentoId() != null) {
            Departamento departamento = departamentoRepository.findById(request.getDepartamentoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Departamento invalido"));
            resposta.setDepartamento(departamento);
        }
        if (request.getUnidadeCodigo() != null) {
            DominioUnidade unidade = dominioUnidadeRepository.findById(request.getUnidadeCodigo())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Unidade invalida"));
            resposta.setUnidade(unidade);
        }
        if (request.getGheCodigo() != null) {
            DominioGhe ghe = dominioGheRepository.findById(request.getGheCodigo())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("GHE invalido"));
            resposta.setGhe(ghe);
        }
        if (request.getGrupoOcupacionalId() != null) {
            DominioGrupoOcupacional grupo = dominioGrupoOcupacionalRepository.findById(request.getGrupoOcupacionalId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Grupo ocupacional invalido"));
            resposta.setGrupoOcupacional(grupo);
        }
        if (request.getTempoEmpresaId() != null) {
            DominioTempoEmpresa tempo = dominioTempoEmpresaRepository.findById(request.getTempoEmpresaId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Tempo de empresa invalido"));
            resposta.setTempoEmpresa(tempo);
        }
        if (request.getSexoId() != null) {
            DominioSexo sexo = dominioSexoRepository.findById(request.getSexoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Sexo invalido"));
            resposta.setSexo(sexo);
        }
        if (request.getFaixaEtariaId() != null) {
            DominioFaixaEtaria faixa = dominioFaixaEtariaRepository.findById(request.getFaixaEtariaId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Faixa etaria invalida"));
            resposta.setFaixaEtaria(faixa);
        }

        resposta.setConsentimentoAceitoEm(OffsetDateTime.now());
        resposta.setDispositivoHash(dispositivoHash);
        resposta.setConcluidoEm(OffsetDateTime.now());
        resposta = respostaRepository.save(resposta);

        for (RespostaItemRequest itemRequest : request.getItens()) {
            RespostaItem item = new RespostaItem();
            item.setResposta(resposta);

            Pergunta pergunta = perguntaRepository.findById(itemRequest.getPerguntaId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Pergunta " + itemRequest.getPerguntaId() + " nao encontrada"));
            item.setPergunta(pergunta);

            if (itemRequest.getOpcaoRespostaId() != null) {
                OpcaoResposta opcao = opcaoRespostaRepository.findById(itemRequest.getOpcaoRespostaId())
                        .orElseThrow(() -> new RecursoNaoEncontradoException("Opcao de resposta invalida"));
                item.setOpcaoResposta(opcao);
                item.setValorNumerico(opcao.getValor());
            }
            item.setTextoLivre(itemRequest.getTextoLivre());
            respostaItemRepository.save(item);
        }

        return resposta;
    }
}
