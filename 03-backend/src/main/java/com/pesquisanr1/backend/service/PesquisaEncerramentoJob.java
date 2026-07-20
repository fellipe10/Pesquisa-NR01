package com.pesquisanr1.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Fase F: encerramento automatico de pesquisas cujo prazo (dataFim) ja
 * passou, para o consultor nao precisar lembrar de fechar manualmente cada
 * ciclo trimestral. Roda de hora em hora - nao precisa ser mais frequente,
 * ja que RespostaService tambem valida dataFim na hora de aceitar uma
 * resposta (ver comentario em buscarPesquisaAtivaPorToken).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PesquisaEncerramentoJob {

    private final PesquisaService pesquisaService;

    @Scheduled(cron = "0 0 * * * *")
    public void encerrarVencidas() {
        int total = pesquisaService.encerrarPesquisasVencidas();
        if (total > 0) {
            log.info("Encerramento automatico: {} pesquisa(s) passaram do prazo e foram marcadas como ENCERRADA.", total);
        }
    }
}
