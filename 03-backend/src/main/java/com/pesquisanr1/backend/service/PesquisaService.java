package com.pesquisanr1.backend.service;

import com.pesquisanr1.backend.domain.departamento.Departamento;
import com.pesquisanr1.backend.domain.empresa.Empresa;
import com.pesquisanr1.backend.domain.formulario.FormularioVersao;
import com.pesquisanr1.backend.domain.pesquisa.Pesquisa;
import com.pesquisanr1.backend.domain.pesquisa.PesquisaDepartamentoAlvo;
import com.pesquisanr1.backend.domain.pesquisa.StatusPesquisa;
import com.pesquisanr1.backend.repository.DepartamentoRepository;
import com.pesquisanr1.backend.repository.EmpresaRepository;
import com.pesquisanr1.backend.repository.FormularioVersaoRepository;
import com.pesquisanr1.backend.repository.PesquisaDepartamentoAlvoRepository;
import com.pesquisanr1.backend.repository.PesquisaRepository;
import com.pesquisanr1.backend.web.common.RecursoNaoEncontradoException;
import com.pesquisanr1.backend.web.pesquisa.PesquisaRequest;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Criacao e disparo de pesquisas (escopo 5.4): gera o link publico de resposta. */
@Service
@RequiredArgsConstructor
public class PesquisaService {

    private final PesquisaRepository pesquisaRepository;
    private final EmpresaRepository empresaRepository;
    private final FormularioVersaoRepository formularioVersaoRepository;
    private final DepartamentoRepository departamentoRepository;
    private final PesquisaDepartamentoAlvoRepository pesquisaDepartamentoAlvoRepository;

    @Transactional
    public Pesquisa criarEDisparar(PesquisaRequest request) {
        Empresa empresa = empresaRepository.findById(request.getEmpresaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empresa " + request.getEmpresaId() + " nao encontrada"));
        FormularioVersao versao = formularioVersaoRepository.findById(request.getFormularioVersaoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Versao de formulario " + request.getFormularioVersaoId() + " nao encontrada"));

        Pesquisa pesquisa = new Pesquisa();
        pesquisa.setEmpresa(empresa);
        pesquisa.setFormularioVersao(versao);
        pesquisa.setNomeCiclo(request.getNomeCiclo());
        pesquisa.setPermiteRespostaAnonima(request.isPermiteRespostaAnonima());
        pesquisa.setStatus(StatusPesquisa.ATIVA);
        OffsetDateTime dataInicio = request.getDataInicio() != null ? request.getDataInicio() : OffsetDateTime.now();
        pesquisa.setDataInicio(dataInicio);
        // Prioriza dataFim explicito; sem isso, calcula a partir da duracao em
        // dias (forma que o consultor pensa o prazo: "5 dias", "2 dias" etc.).
        OffsetDateTime dataFim = request.getDataFim();
        if (dataFim == null && request.getDuracaoDias() != null) {
            dataFim = dataInicio.plusDays(request.getDuracaoDias());
        }
        pesquisa.setDataFim(dataFim);
        pesquisa = pesquisaRepository.save(pesquisa);

        if (request.getDepartamentosAlvoIds() != null) {
            for (Long departamentoId : request.getDepartamentosAlvoIds()) {
                Departamento departamento = departamentoRepository.findById(departamentoId)
                        .orElseThrow(() -> new RecursoNaoEncontradoException("Departamento " + departamentoId + " nao encontrado"));
                PesquisaDepartamentoAlvo alvo = new PesquisaDepartamentoAlvo();
                alvo.setPesquisa(pesquisa);
                alvo.setDepartamento(departamento);
                pesquisaDepartamentoAlvoRepository.save(alvo);
            }
        }
        return pesquisa;
    }

    @Transactional(readOnly = true)
    public List<Pesquisa> listarPorEmpresa(Long empresaId) {
        return pesquisaRepository.findByEmpresaId(empresaId);
    }

    @Transactional(readOnly = true)
    public Pesquisa buscar(Long id) {
        return pesquisaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pesquisa " + id + " nao encontrada"));
    }

    /** Encerramento manual (consultor pode cortar o prazo antes do fim programado). */
    @Transactional
    public Pesquisa encerrar(Long id) {
        Pesquisa pesquisa = buscar(id);
        pesquisa.setStatus(StatusPesquisa.ENCERRADA);
        return pesquisaRepository.save(pesquisa);
    }

    /**
     * Encerramento automatico das pesquisas cujo prazo (dataFim) ja passou -
     * chamado pelo job agendado (ver PesquisaEncerramentoJob). Fica aqui, e
     * nao dentro do job, para reaproveitar a mesma transacao/repositorio
     * usados no resto do servico.
     */
    @Transactional
    public int encerrarPesquisasVencidas() {
        List<Pesquisa> vencidas = pesquisaRepository.findByStatusAndDataFimBefore(StatusPesquisa.ATIVA, OffsetDateTime.now());
        for (Pesquisa pesquisa : vencidas) {
            pesquisa.setStatus(StatusPesquisa.ENCERRADA);
        }
        pesquisaRepository.saveAll(vencidas);
        return vencidas.size();
    }
}
