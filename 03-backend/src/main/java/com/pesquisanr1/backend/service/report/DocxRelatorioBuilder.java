package com.pesquisanr1.backend.service.report;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.xwpf.usermodel.BreakType;
import org.apache.poi.xwpf.usermodel.Document;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.util.Units;

/**
 * Monta o .docx do Relatorio Tecnico Final via Apache POI (XWPF), seguindo a
 * estrutura de 14 secoes do modelo "RELATORIO TECNICO FINAL - V2.docx"
 * (Instituto DHI). So formatacao/escrita aqui - todo calculo/agregacao ja
 * veio pronto em RelatorioDados (ver ReportService).
 *
 * Nao tenta reproduzir a capa/identidade visual exata do modelo original
 * (imagem de capa, sumario automatico com numero de pagina) - gera um
 * documento Word limpo e completo, que o consultor pode revisar/formatar
 * antes de assinar e enviar ao cliente (mesmo fluxo de revisao humana que
 * ele ja faz hoje).
 */
class DocxRelatorioBuilder {

    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    byte[] construir(RelatorioDados dados) throws IOException {
        XWPFDocument doc = new XWPFDocument();

        capa(doc, dados);
        secao1Identificacao(doc, dados);
        secao2Objetivo(doc);
        secao3Fundamentacao(doc);
        secao4Metodologia(doc);
        secao5Amostra(doc, dados);
        secao6PainelGeral(doc, dados);
        secao7ResultadosPorDimensao(doc, dados);
        secao8AnaliseQualitativa(doc, dados);
        secao9AnaliseIntegrada(doc, dados);
        secao10PlanoDeAcao(doc);
        secao11Conclusao(doc, dados);
        secao12Limitacoes(doc);
        secao13Encerramento(doc, dados);
        secao14ResponsabilidadeTecnica(doc, dados);
        referencias(doc);

        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        doc.write(saida);
        doc.close();
        return saida.toByteArray();
    }

    // ---- helpers genericos -------------------------------------------------

    private void titulo(XWPFDocument doc, String texto, int nivel) {
        XWPFParagraph p = doc.createParagraph();
        p.setSpacingBefore(300);
        p.setSpacingAfter(160);
        XWPFRun run = p.createRun();
        run.setBold(true);
        run.setFontFamily("Calibri");
        if (nivel == 1) {
            run.setFontSize(16);
        } else if (nivel == 2) {
            run.setFontSize(13);
        } else {
            run.setFontSize(12);
        }
        run.setText(texto);
    }

    private void paragrafo(XWPFDocument doc, String texto) {
        XWPFParagraph p = doc.createParagraph();
        p.setAlignment(ParagraphAlignment.BOTH);
        p.setSpacingAfter(160);
        XWPFRun run = p.createRun();
        run.setFontFamily("Calibri");
        run.setFontSize(11);
        run.setText(texto);
    }

    private void paragrafos(XWPFDocument doc, List<String> textos) {
        for (String texto : textos) {
            paragrafo(doc, texto);
        }
    }

    private void quebraPagina(XWPFDocument doc) {
        XWPFParagraph p = doc.createParagraph();
        XWPFRun run = p.createRun();
        run.addBreak(BreakType.PAGE);
    }

    private void imagem(XWPFDocument doc, byte[] png, int larguraPx, int alturaPx) throws IOException {
        if (png == null) {
            return;
        }
        XWPFParagraph p = doc.createParagraph();
        p.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun run = p.createRun();
        try (ByteArrayInputStream entrada = new ByteArrayInputStream(png)) {
            run.addPicture(entrada, Document.PICTURE_TYPE_PNG, "grafico.png",
                    Units.toEMU(larguraPx), Units.toEMU(alturaPx));
        } catch (InvalidFormatException e) {
            throw new IOException("Falha ao inserir gráfico no relatório", e);
        }
    }

    private void listaBullet(XWPFDocument doc, List<String> itens) {
        for (String item : itens) {
            XWPFParagraph p = doc.createParagraph();
            p.setIndentationLeft(400);
            p.setSpacingAfter(80);
            XWPFRun run = p.createRun();
            run.setFontFamily("Calibri");
            run.setFontSize(11);
            run.setText("• " + item);
        }
    }

    private void celula(XWPFTableCell celula, String texto, boolean negrito) {
        XWPFParagraph p = celula.getParagraphs().get(0);
        XWPFRun run = p.createRun();
        run.setBold(negrito);
        run.setFontFamily("Calibri");
        run.setFontSize(10);
        run.setText(texto != null ? texto : "-");
    }

    private String naoInformado(String valor) {
        return (valor == null || valor.isBlank()) ? "[a preencher]" : valor;
    }

    private String formatarData(java.time.OffsetDateTime data) {
        return data != null ? data.toLocalDate().format(DATA_BR) : "[a preencher]";
    }

    // ---- capa ---------------------------------------------------------------

    private void capa(XWPFDocument doc, RelatorioDados dados) {
        XWPFParagraph titulo1 = doc.createParagraph();
        titulo1.setAlignment(ParagraphAlignment.CENTER);
        titulo1.setSpacingBefore(1000);
        XWPFRun r1 = titulo1.createRun();
        r1.setBold(true);
        r1.setFontSize(22);
        r1.setFontFamily("Calibri");
        r1.setText("RELATÓRIO TÉCNICO FINAL");

        XWPFParagraph titulo2 = doc.createParagraph();
        titulo2.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun r2 = titulo2.createRun();
        r2.setBold(true);
        r2.setFontSize(14);
        r2.setFontFamily("Calibri");
        r2.setText("Investigação Psicossocial Organizacional — Metodologia DHI® (MDIPO)");

        XWPFParagraph titulo3 = doc.createParagraph();
        titulo3.setAlignment(ParagraphAlignment.CENTER);
        titulo3.setSpacingBefore(200);
        XWPFRun r3 = titulo3.createRun();
        r3.setFontSize(12);
        r3.setFontFamily("Calibri");
        r3.setText((dados.empresa().getNomeFantasia() != null && !dados.empresa().getNomeFantasia().isBlank())
                ? dados.empresa().getNomeFantasia() : dados.empresa().getRazaoSocial());

        XWPFParagraph titulo4 = doc.createParagraph();
        titulo4.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun r4 = titulo4.createRun();
        r4.setFontSize(11);
        r4.setFontFamily("Calibri");
        r4.setText(dados.pesquisa().getNomeCiclo());

        titulo(doc, "APRESENTAÇÃO", 1);
        paragrafos(doc, TextoRelatorioEstatico.APRESENTACAO);
        quebraPagina(doc);
    }

    // ---- secao 1 --------------------------------------------------------------

    private void secao1Identificacao(XWPFDocument doc, RelatorioDados dados) {
        titulo(doc, "1. IDENTIFICAÇÃO DA EMPRESA", 1);

        String cidadeUf = naoInformado(dados.empresa().getCidade())
                + (dados.empresa().getUf() != null && !dados.empresa().getUf().isBlank() ? " - " + dados.empresa().getUf() : "");
        String periodo = formatarData(dados.pesquisa().getDataInicio())
                + (dados.pesquisa().getDataFim() != null ? " a " + formatarData(dados.pesquisa().getDataFim()) : "");
        String responsavelTecnico = naoInformado(dados.empresa().getResponsavelTecnicoNome())
                + (dados.empresa().getResponsavelTecnicoCrp() != null && !dados.empresa().getResponsavelTecnicoCrp().isBlank()
                        ? " - CRP " + dados.empresa().getResponsavelTecnicoCrp() : "");

        String[][] linhas = {
                {"EMPRESA", (dados.empresa().getNomeFantasia() != null && !dados.empresa().getNomeFantasia().isBlank())
                        ? dados.empresa().getNomeFantasia() : dados.empresa().getRazaoSocial()},
                {"CNPJ", dados.empresa().getCnpj()},
                {"NÚMERO DE COLABORADORES", String.valueOf(dados.totalColaboradores())},
                {"NÚMERO DE RESPONDENTES", String.valueOf(dados.totalRespondentes())},
                {"TAXA DE PARTICIPAÇÃO", String.format(PT_BR, "%.0f%%", dados.taxaParticipacao())},
                {"PERÍODO DE APLICAÇÃO", periodo},
                {"CIDADE/UF", cidadeUf},
                {"RESPONSÁVEL TÉCNICO", responsavelTecnico},
        };

        XWPFTable table = doc.createTable(linhas.length, 2);
        for (int i = 0; i < linhas.length; i++) {
            celula(table.getRow(i).getCell(0), linhas[i][0], true);
            celula(table.getRow(i).getCell(1), linhas[i][1], false);
        }
        quebraPagina(doc);
    }

    // ---- secao 2 --------------------------------------------------------------

    private void secao2Objetivo(XWPFDocument doc) {
        titulo(doc, "2. OBJETIVO", 1);
        paragrafos(doc, TextoRelatorioEstatico.OBJETIVO);
    }

    // ---- secao 3 --------------------------------------------------------------

    private void secao3Fundamentacao(XWPFDocument doc) {
        titulo(doc, "3. FUNDAMENTAÇÃO TÉCNICA", 1);
        paragrafos(doc, TextoRelatorioEstatico.FUNDAMENTACAO_INTRO);

        titulo(doc, "3.1 Norma Regulamentadora nº 01 – Disposições Gerais e Gerenciamento de Riscos Ocupacionais (GRO)", 2);
        paragrafos(doc, TextoRelatorioEstatico.NR01);

        titulo(doc, "3.2 Norma Regulamentadora nº 17 – Ergonomia", 2);
        paragrafos(doc, TextoRelatorioEstatico.NR17);

        titulo(doc, "3.3 Manual de Avaliação dos Fatores de Riscos Psicossociais Relacionados ao Trabalho – MTE", 2);
        paragrafos(doc, TextoRelatorioEstatico.MANUAL_MTE);

        titulo(doc, "3.4 ISO 45003 – Gestão da Saúde Psicológica e Segurança no Trabalho", 2);
        paragrafos(doc, TextoRelatorioEstatico.ISO45003);

        titulo(doc, "3.5 Metodologia DHI de Investigação Psicossocial Organizacional", 2);
        paragrafos(doc, TextoRelatorioEstatico.METODOLOGIA_DHI_3_5);
    }

    // ---- secao 4 --------------------------------------------------------------

    private void secao4Metodologia(XWPFDocument doc) {
        titulo(doc, "4. METODOLOGIA", 1);

        titulo(doc, "4.1 Metodologia DHI® de Investigação Psicossocial Organizacional (MDIPO)", 2);
        paragrafos(doc, TextoRelatorioEstatico.MDIPO_4_1);

        titulo(doc, "4.2 Instrumento de Investigação", 2);
        paragrafos(doc, TextoRelatorioEstatico.INSTRUMENTO_4_2_INTRO);

        titulo(doc, "4.2.1 Referenciais Científicos Utilizados", 3);
        paragrafos(doc, TextoRelatorioEstatico.REFERENCIAIS_CIENTIFICOS_4_2_1);

        titulo(doc, "4.2.2 Estrutura Conceitual da MDIPO", 3);
        paragrafos(doc, TextoRelatorioEstatico.ESTRUTURA_CONCEITUAL_4_2_2_INTRO);

        int numero = 1;
        for (TextoRelatorioEstatico.DescricaoDimensao dimensao : TextoRelatorioEstatico.DIMENSOES) {
            titulo(doc, "Dimensão " + numero + " – " + dimensao.nome(), 3);
            paragrafo(doc, dimensao.descricao());
            paragrafo(doc, "Base conceitual:");
            listaBullet(doc, dimensao.baseConceitual());
            numero++;
        }

        titulo(doc, "4.2.3 Integração com o Gerenciamento de Riscos Ocupacionais", 3);
        paragrafos(doc, TextoRelatorioEstatico.INTEGRACAO_GRO_4_2_3);

        titulo(doc, "4.2.4 Limitações Metodológicas", 3);
        paragrafos(doc, TextoRelatorioEstatico.LIMITACOES_METODOLOGICAS_4_2_4);

        titulo(doc, "4.3 Procedimentos de Aplicação", 2);
        paragrafos(doc, TextoRelatorioEstatico.PROCEDIMENTOS_APLICACAO_4_3);

        titulo(doc, "4.4 Tratamento e Análise dos Dados", 2);
        paragrafos(doc, TextoRelatorioEstatico.TRATAMENTO_DADOS_4_4);

        titulo(doc, "4.5 Integração com a Avaliação Técnica dos Cargos", 2);
        paragrafos(doc, TextoRelatorioEstatico.INTEGRACAO_AVALIACAO_CARGOS_4_5);
    }

    // ---- secao 5 --------------------------------------------------------------

    private void secao5Amostra(XWPFDocument doc, RelatorioDados dados) throws IOException {
        titulo(doc, "5. CARACTERIZAÇÃO DA AMOSTRA", 1);
        paragrafo(doc, String.format(PT_BR,
                "A presente investigação contou com a participação de %d colaboradores, correspondendo a uma "
                        + "taxa de adesão de %.0f%% em relação ao número total de trabalhadores elegíveis para "
                        + "participação na pesquisa.",
                dados.totalRespondentes(), dados.taxaParticipacao()));
        paragrafos(doc, TextoRelatorioEstatico.CARACTERIZACAO_AMOSTRA_5_INTRO_2);

        titulo(doc, "5.1 Participação Geral", 2);
        paragrafo(doc, String.format(PT_BR,
                "Total de colaboradores da empresa: %d. Colaboradores participantes: %d. Taxa de participação: %.0f%%.",
                dados.totalColaboradores(), dados.totalRespondentes(), dados.taxaParticipacao()));
        imagem(doc, dados.graficoParticipacao(), 380, 290);

        int numeroSubsecao = 2;
        for (AmostraCategoria categoria : dados.amostraCategorias()) {
            titulo(doc, "5." + numeroSubsecao + " " + categoria.titulo(), 2);
            imagem(doc, categoria.graficoPng(), 380, 290);
            numeroSubsecao++;
        }

        titulo(doc, "5.8 Síntese da Amostra", 2);
        paragrafos(doc, TextoRelatorioEstatico.SINTESE_AMOSTRA_5_8);
        quebraPagina(doc);
    }

    // ---- secao 6 --------------------------------------------------------------

    private void secao6PainelGeral(XWPFDocument doc, RelatorioDados dados) {
        titulo(doc, "6. PAINEL GERAL DOS RESULTADOS DA INVESTIGAÇÃO PSICOSSOCIAL ORGANIZACIONAL", 1);
        paragrafos(doc, TextoRelatorioEstatico.PAINEL_GERAL_6_INTRO);

        titulo(doc, "6.1 Painel Geral das Dimensões Avaliadas", 2);
        tabelaPainel(doc, dados.blocos());

        titulo(doc, "6.2 Síntese Técnica dos Resultados", 2);
        paragrafos(doc, TextoRelatorioEstatico.SINTESE_TECNICA_RESULTADOS_6_2);
        quebraPagina(doc);
    }

    private void tabelaPainel(XWPFDocument doc, List<BlocoRelatorio> blocos) {
        XWPFTable table = doc.createTable(blocos.size() + 1, 3);
        celula(table.getRow(0).getCell(0), "Dimensão Avaliada", true);
        celula(table.getRow(0).getCell(1), "Situação Encontrada", true);
        celula(table.getRow(0).getCell(2), "Prioridade de Intervenção", true);
        for (int i = 0; i < blocos.size(); i++) {
            BlocoRelatorio bloco = blocos.get(i);
            celula(table.getRow(i + 1).getCell(0), bloco.nome(), false);
            celula(table.getRow(i + 1).getCell(1), bloco.situacao(), false);
            celula(table.getRow(i + 1).getCell(2), bloco.prioridade(), false);
        }
    }

    // ---- secao 7 --------------------------------------------------------------

    private void secao7ResultadosPorDimensao(XWPFDocument doc, RelatorioDados dados) throws IOException {
        titulo(doc, "7. RESULTADOS POR DIMENSÃO", 1);
        int numeroDimensao = 1;
        for (BlocoRelatorio bloco : dados.blocos()) {
            titulo(doc, "7." + numeroDimensao + " " + bloco.nome(), 2);
            for (PerguntaRelatorio pergunta : bloco.perguntas()) {
                paragrafo(doc, pergunta.texto());
                imagem(doc, pergunta.graficoPng(), 380, 290);
                paragrafo(doc, pergunta.interpretacao());
            }
            titulo(doc, "Síntese Técnica da Dimensão", 3);
            paragrafo(doc, bloco.sinteseTecnica());
            numeroDimensao++;
        }
        quebraPagina(doc);
    }

    // ---- secao 8 --------------------------------------------------------------

    private void secao8AnaliseQualitativa(XWPFDocument doc, RelatorioDados dados) {
        titulo(doc, "8. ANÁLISE QUALITATIVA DAS MANIFESTAÇÕES DOS COLABORADORES", 1);
        paragrafo(doc, "As respostas às questões abertas foram organizadas por tema, a partir de um dicionário "
                + "de termos recorrentes (sem uso de inteligência artificial), separando manifestações que "
                + "indicam aspectos positivos das que sinalizam pontos de atenção. Respostas sem conteúdo "
                + "relevante (ex.: \"não\", \"n/a\") não entram nas listas abaixo.");

        titulo(doc, "Aspectos Positivos", 2);
        if (dados.aspectosPositivos().isEmpty()) {
            paragrafo(doc, "Não foram identificadas manifestações classificadas como aspectos positivos neste ciclo.");
        } else {
            listaBullet(doc, dados.aspectosPositivos());
        }

        titulo(doc, "Pontos de Atenção", 2);
        if (dados.pontosDeAtencao().isEmpty()) {
            paragrafo(doc, "Não foram identificadas manifestações classificadas como pontos de atenção neste ciclo.");
        } else {
            listaBullet(doc, dados.pontosDeAtencao());
        }
        quebraPagina(doc);
    }

    // ---- secao 9 --------------------------------------------------------------

    private void secao9AnaliseIntegrada(XWPFDocument doc, RelatorioDados dados) {
        titulo(doc, "9. ANÁLISE TÉCNICA INTEGRADA", 1);
        paragrafos(doc, TextoRelatorioEstatico.ANALISE_TECNICA_INTEGRADA_9_INTRO);

        titulo(doc, "9.1 Considerações Técnicas da Empresa Avaliada", 2);
        for (String paragrafo : dados.consideracoesTecnicas().split("\n\n")) {
            paragrafo(doc, paragrafo);
        }
        tabelaPainel(doc, dados.blocos());
        quebraPagina(doc);
    }

    // ---- secao 10 --------------------------------------------------------------

    private void secao10PlanoDeAcao(XWPFDocument doc) {
        titulo(doc, "10. PLANO DE AÇÃO SUGERIDO", 1);
        paragrafo(doc, "O plano de ação detalhado é elaborado pelo consultor a partir do modelo de devolutiva "
                + "próprio, com base nos achados deste relatório.");

        String[] cabecalho = {"AÇÃO", "RESPONSÁVEL", "PRAZO", "INDICADOR", "STATUS"};
        int linhasVazias = 6;
        XWPFTable table = doc.createTable(linhasVazias + 1, cabecalho.length);
        for (int c = 0; c < cabecalho.length; c++) {
            celula(table.getRow(0).getCell(c), cabecalho[c], true);
        }
        for (int linha = 1; linha <= linhasVazias; linha++) {
            for (int c = 0; c < cabecalho.length; c++) {
                celula(table.getRow(linha).getCell(c), "", false);
            }
        }

        paragrafo(doc, "Data de emissão: " + LocalDate.now().format(DATA_BR));
        paragrafo(doc, TextoRelatorioEstatico.RECOMENDACAO_REAVALIACAO);
    }

    // ---- secao 11 --------------------------------------------------------------

    private void secao11Conclusao(XWPFDocument doc, RelatorioDados dados) {
        titulo(doc, "11. CONCLUSÃO", 1);
        for (String paragrafo : dados.conclusaoTexto().split("\n\n")) {
            paragrafo(doc, paragrafo);
        }
    }

    // ---- secao 12 --------------------------------------------------------------

    private void secao12Limitacoes(XWPFDocument doc) {
        titulo(doc, "12. LIMITAÇÕES", 1);
        paragrafos(doc, TextoRelatorioEstatico.LIMITACOES_12);
    }

    // ---- secao 13 --------------------------------------------------------------

    private void secao13Encerramento(XWPFDocument doc, RelatorioDados dados) {
        titulo(doc, "13. ENCERRAMENTO", 1);
        String nomeEmpresa = (dados.empresa().getNomeFantasia() != null && !dados.empresa().getNomeFantasia().isBlank())
                ? dados.empresa().getNomeFantasia() : dados.empresa().getRazaoSocial();
        paragrafo(doc, String.format(TextoRelatorioEstatico.ENCERRAMENTO_13_TEMPLATE, nomeEmpresa));
    }

    // ---- secao 14 --------------------------------------------------------------

    private void secao14ResponsabilidadeTecnica(XWPFDocument doc, RelatorioDados dados) {
        titulo(doc, "14. RESPONSABILIDADE TÉCNICA", 1);
        paragrafos(doc, TextoRelatorioEstatico.RESPONSABILIDADE_TECNICA_14_INTRO);

        paragrafo(doc, "Responsável Técnico:");
        paragrafo(doc, "Nome: " + naoInformado(dados.empresa().getResponsavelTecnicoNome()));
        paragrafo(doc, "Formação: Psicólogo");
        paragrafo(doc, "Registro Profissional (CRP): " + naoInformado(dados.empresa().getResponsavelTecnicoCrp()));
        paragrafo(doc, "Instituição: Instituto DHI");
        paragrafo(doc, "Data de Emissão do Relatório: " + LocalDate.now().format(DATA_BR));
        paragrafo(doc, "");
        paragrafo(doc, "Assinatura do Responsável Técnico: ____________________________________");
        quebraPagina(doc);
    }

    // ---- referencias --------------------------------------------------------------

    private void referencias(XWPFDocument doc) {
        titulo(doc, "REFERÊNCIAS", 1);
        paragrafos(doc, TextoRelatorioEstatico.REFERENCIAS);
    }
}
