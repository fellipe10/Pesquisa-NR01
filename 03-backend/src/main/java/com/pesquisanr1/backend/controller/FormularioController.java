package com.pesquisanr1.backend.controller;

import com.pesquisanr1.backend.service.FormularioService;
import com.pesquisanr1.backend.web.formulario.FormularioVersaoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Leitura da estrutura do construtor de formularios (escopo 5.3). Endpoint
 * autenticado (Consultor/Admin) - o preenchimento pelo colaborador usa o
 * fluxo publico em RespostaPublicaController.
 */
@RestController
@RequestMapping("/api/formulario-versoes")
@RequiredArgsConstructor
public class FormularioController {

    private final FormularioService formularioService;

    @GetMapping("/{id}")
    public FormularioVersaoResponse buscar(@PathVariable Long id) {
        return formularioService.carregarEstrutura(id);
    }
}
