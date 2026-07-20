package com.pesquisanr1.backend.service;

import com.pesquisanr1.backend.domain.colaborador.Colaborador;
import com.pesquisanr1.backend.domain.departamento.Departamento;
import com.pesquisanr1.backend.domain.empresa.Empresa;
import com.pesquisanr1.backend.repository.ColaboradorRepository;
import com.pesquisanr1.backend.repository.DepartamentoRepository;
import com.pesquisanr1.backend.repository.DominioGheRepository;
import com.pesquisanr1.backend.repository.DominioGrupoOcupacionalRepository;
import com.pesquisanr1.backend.repository.DominioTempoEmpresaRepository;
import com.pesquisanr1.backend.repository.DominioUnidadeRepository;
import com.pesquisanr1.backend.repository.EmpresaRepository;
import com.pesquisanr1.backend.web.colaborador.ImportacaoColaboradoresResponse;
import com.pesquisanr1.backend.web.common.RecursoNaoEncontradoException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Importacao em massa de colaboradores via CSV (item "importacao em massa de
 * colaboradores" ja listado em CONTEXTO.md como pendencia desde a Fase 0).
 *
 * Formato esperado (cabecalho na primeira linha, colunas separadas por
 * virgula): nome,email,departamento,unidade,ghe,grupo_ocupacional,tempo_empresa
 * Somente "nome" e obrigatorio. "departamento" e criado automaticamente se
 * ainda nao existir na empresa. "unidade"/"ghe"/"grupo_ocupacional"/
 * "tempo_empresa" precisam casar (sem diferenciar maiusculas/minusculas) com
 * a descricao de uma das opcoes fixas do catalogo NR-1 - se nao casar, a
 * linha ainda e importada, só que sem aquele campo preenchido (registrado
 * como aviso no resumo).
 */
@Service
@RequiredArgsConstructor
public class ColaboradorImportacaoService {

    private final ColaboradorRepository colaboradorRepository;
    private final EmpresaRepository empresaRepository;
    private final DepartamentoRepository departamentoRepository;
    private final DominioUnidadeRepository dominioUnidadeRepository;
    private final DominioGheRepository dominioGheRepository;
    private final DominioGrupoOcupacionalRepository dominioGrupoOcupacionalRepository;
    private final DominioTempoEmpresaRepository dominioTempoEmpresaRepository;

    @Transactional
    public ImportacaoColaboradoresResponse importar(Long empresaId, MultipartFile arquivo) {
        Empresa empresa = empresaRepository.findById(empresaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empresa " + empresaId + " nao encontrada"));

        List<String> linhas;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(arquivo.getInputStream(), StandardCharsets.UTF_8))) {
            linhas = reader.lines().filter(l -> !l.isBlank()).toList();
        } catch (IOException e) {
            throw new IllegalArgumentException("Nao foi possivel ler o arquivo CSV: " + e.getMessage());
        }

        if (linhas.isEmpty()) {
            throw new IllegalArgumentException("Arquivo CSV vazio");
        }

        String[] cabecalho = dividirLinhaCsv(linhas.get(0));
        Map<String, Integer> indice = new HashMap<>();
        for (int i = 0; i < cabecalho.length; i++) {
            indice.put(cabecalho[i].trim().toLowerCase(), i);
        }
        Integer idxNome = indice.get("nome");
        if (idxNome == null) {
            throw new IllegalArgumentException(
                    "Cabecalho do CSV precisa ter uma coluna 'nome'. Colunas aceitas: "
                            + "nome, email, departamento, unidade, ghe, grupo_ocupacional, tempo_empresa");
        }
        Integer idxEmail = indice.get("email");
        Integer idxDepartamento = indice.get("departamento");
        Integer idxUnidade = indice.get("unidade");
        Integer idxGhe = indice.get("ghe");
        Integer idxGrupoOcupacional = indice.get("grupo_ocupacional");
        Integer idxTempoEmpresa = indice.get("tempo_empresa");

        int criados = 0;
        int pulados = 0;
        List<String> avisos = new ArrayList<>();

        for (int i = 1; i < linhas.size(); i++) {
            int numeroLinha = i + 1; // linha 1 = cabecalho; numeracao "humana" comecando em 1
            String[] campos = dividirLinhaCsv(linhas.get(i));
            String nome = valorDe(campos, idxNome);
            if (nome == null || nome.isBlank()) {
                avisos.add("Linha " + numeroLinha + ": ignorada (nome vazio)");
                pulados++;
                continue;
            }

            String email = valorDe(campos, idxEmail);
            if (email != null && !email.isBlank()
                    && colaboradorRepository.findByEmpresaIdAndEmail(empresaId, email.trim()).isPresent()) {
                avisos.add("Linha " + numeroLinha + ": ignorada (ja existe um colaborador com o e-mail " + email.trim() + ")");
                pulados++;
                continue;
            }

            Colaborador colaborador = new Colaborador();
            colaborador.setEmpresa(empresa);
            colaborador.setNome(nome.trim());
            colaborador.setEmail((email == null || email.isBlank()) ? null : email.trim());

            String departamentoNome = valorDe(campos, idxDepartamento);
            if (departamentoNome != null && !departamentoNome.isBlank()) {
                String nomeFinal = departamentoNome.trim();
                Departamento departamento = departamentoRepository
                        .findByEmpresaIdAndNomeIgnoreCase(empresaId, nomeFinal)
                        .orElseGet(() -> {
                            Departamento novo = new Departamento();
                            novo.setEmpresa(empresa);
                            novo.setNome(nomeFinal);
                            return departamentoRepository.save(novo);
                        });
                colaborador.setDepartamento(departamento);
            }

            String unidadeDescricao = valorDe(campos, idxUnidade);
            if (unidadeDescricao != null && !unidadeDescricao.isBlank()) {
                dominioUnidadeRepository.findByDescricaoIgnoreCase(unidadeDescricao.trim())
                        .ifPresentOrElse(colaborador::setUnidade, () -> avisos.add(
                                "Linha " + numeroLinha + ": unidade '" + unidadeDescricao + "' nao reconhecida, deixada em branco"));
            }

            String gheDescricao = valorDe(campos, idxGhe);
            if (gheDescricao != null && !gheDescricao.isBlank()) {
                dominioGheRepository.findByDescricaoIgnoreCase(gheDescricao.trim())
                        .ifPresentOrElse(colaborador::setGhe, () -> avisos.add(
                                "Linha " + numeroLinha + ": GHE '" + gheDescricao + "' nao reconhecido, deixado em branco"));
            }

            String grupoOcupacionalDescricao = valorDe(campos, idxGrupoOcupacional);
            if (grupoOcupacionalDescricao != null && !grupoOcupacionalDescricao.isBlank()) {
                dominioGrupoOcupacionalRepository.findByDescricaoIgnoreCase(grupoOcupacionalDescricao.trim())
                        .ifPresentOrElse(colaborador::setGrupoOcupacional, () -> avisos.add(
                                "Linha " + numeroLinha + ": grupo ocupacional '" + grupoOcupacionalDescricao + "' nao reconhecido, deixado em branco"));
            }

            String tempoEmpresaDescricao = valorDe(campos, idxTempoEmpresa);
            if (tempoEmpresaDescricao != null && !tempoEmpresaDescricao.isBlank()) {
                dominioTempoEmpresaRepository.findByDescricaoIgnoreCase(tempoEmpresaDescricao.trim())
                        .ifPresentOrElse(colaborador::setTempoEmpresa, () -> avisos.add(
                                "Linha " + numeroLinha + ": tempo de empresa '" + tempoEmpresaDescricao + "' nao reconhecido, deixado em branco"));
            }

            colaboradorRepository.save(colaborador);
            criados++;
        }

        return new ImportacaoColaboradoresResponse(linhas.size() - 1, criados, pulados, avisos);
    }

    private String valorDe(String[] campos, Integer indice) {
        if (indice == null || indice >= campos.length) {
            return null;
        }
        return campos[indice];
    }

    /**
     * Parser CSV simples: separa por virgula e remove aspas quando o campo
     * inteiro esta entre aspas duplas. Nao trata virgulas dentro de campos
     * com aspas (RFC 4180 completo) - suficiente para uma planilha simples
     * de nome/email/departamento sem campos com virgula interna.
     */
    private String[] dividirLinhaCsv(String linha) {
        String[] campos = linha.split(",", -1);
        for (int i = 0; i < campos.length; i++) {
            String campo = campos[i].trim();
            if (campo.length() >= 2 && campo.startsWith("\"") && campo.endsWith("\"")) {
                campo = campo.substring(1, campo.length() - 1);
            }
            campos[i] = campo;
        }
        return campos;
    }
}
