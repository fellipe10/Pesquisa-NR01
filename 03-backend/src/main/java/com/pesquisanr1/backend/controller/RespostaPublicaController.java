package com.pesquisanr1.backend.controller;

import com.pesquisanr1.backend.domain.pesquisa.Pesquisa;
import com.pesquisanr1.backend.domain.resposta.Resposta;
import com.pesquisanr1.backend.repository.DepartamentoRepository;
import com.pesquisanr1.backend.repository.DominioFaixaEtariaRepository;
import com.pesquisanr1.backend.repository.DominioGheRepository;
import com.pesquisanr1.backend.repository.DominioGrupoOcupacionalRepository;
import com.pesquisanr1.backend.repository.DominioSexoRepository;
import com.pesquisanr1.backend.repository.DominioTempoEmpresaRepository;
import com.pesquisanr1.backend.repository.DominioUnidadeRepository;
import com.pesquisanr1.backend.service.FormularioService;
import com.pesquisanr1.backend.service.RespostaService;
import com.pesquisanr1.backend.web.departamento.DepartamentoResponse;
import com.pesquisanr1.backend.web.dominio.DominioOpcaoResponse;
import com.pesquisanr1.backend.web.dominio.DominiosResponse;
import com.pesquisanr1.backend.web.formulario.FormularioVersaoResponse;
import com.pesquisanr1.backend.web.resposta.PesquisaPublicaResponse;
import com.pesquisanr1.backend.web.resposta.RespostaResponse;
import com.pesquisanr1.backend.web.resposta.RespostaSubmitRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Fluxo publico do link de pesquisa (escopo 5.4) - sem autenticacao. O
 * colaborador acessa direto pelo navegador, com ou sem se identificar.
 * Liberado em SecurityConfig via "/api/publico/**".
 */
@RestController
@RequestMapping("/api/publico/pesquisas")
@RequiredArgsConstructor
public class RespostaPublicaController {

    private final RespostaService respostaService;
    private final FormularioService formularioService;
    private final DepartamentoRepository departamentoRepository;
    private final DominioUnidadeRepository dominioUnidadeRepository;
    private final DominioGheRepository dominioGheRepository;
    private final DominioGrupoOcupacionalRepository dominioGrupoOcupacionalRepository;
    private final DominioTempoEmpresaRepository dominioTempoEmpresaRepository;
    private final DominioSexoRepository dominioSexoRepository;
    private final DominioFaixaEtariaRepository dominioFaixaEtariaRepository;

    @GetMapping("/{linkToken}")
    public PesquisaPublicaResponse abrir(@PathVariable UUID linkToken) {
        Pesquisa pesquisa = respostaService.buscarPesquisaAtivaPorToken(linkToken);
        // Buscar por id (nao usar o proxy lazy de pesquisa.getFormularioVersao() aqui:
        // a transacao que carregou pesquisa ja fechou, entao o proxy nao consegue
        // mais inicializar sozinho - carregarEstrutura() abre sua propria transacao
        // e busca a entidade de novo, evitando o LazyInitializationException.
        FormularioVersaoResponse formulario = formularioService.carregarEstrutura(pesquisa.getFormularioVersao().getId());
        // pesquisa.getEmpresa().getId() e seguro mesmo com a sessao fechada (o id
        // do proxy lazy nao exige ida ao banco); a consulta em si abre sua propria
        // transacao (metodo de repositorio Spring Data).
        List<DepartamentoResponse> departamentos = departamentoRepository
                .findByEmpresaIdAndAtivoTrue(pesquisa.getEmpresa().getId())
                .stream()
                .map(DepartamentoResponse::new)
                .toList();
        // Catalogos fixos (globais, iguais para todas as empresas) usados para
        // montar a Etapa 1 do formulario publico (escopo 5.2 a 5.7).
        DominiosResponse dominios = new DominiosResponse(
                dominioUnidadeRepository.findAllByOrderByOrdemAsc().stream().map(DominioOpcaoResponse::new).toList(),
                dominioGheRepository.findAllByOrderByOrdemAsc().stream().map(DominioOpcaoResponse::new).toList(),
                dominioGrupoOcupacionalRepository.findAllByOrderByOrdemAsc().stream().map(DominioOpcaoResponse::new).toList(),
                dominioTempoEmpresaRepository.findAllByOrderByOrdemAsc().stream().map(DominioOpcaoResponse::new).toList(),
                dominioSexoRepository.findAllByOrderByOrdemAsc().stream().map(DominioOpcaoResponse::new).toList(),
                dominioFaixaEtariaRepository.findAllByOrderByOrdemAsc().stream().map(DominioOpcaoResponse::new).toList());
        return new PesquisaPublicaResponse(pesquisa, formulario, departamentos, dominios);
    }

    @PostMapping("/{linkToken}/respostas")
    public ResponseEntity<RespostaResponse> responder(
            @PathVariable UUID linkToken,
            @Valid @RequestBody RespostaSubmitRequest request) {
        Resposta resposta = respostaService.registrar(linkToken, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(new RespostaResponse(resposta));
    }
}
