package com.pesquisanr1.backend.service.report;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.xwpf.usermodel.Borders;
import org.apache.poi.xwpf.usermodel.BreakType;
import org.apache.poi.xwpf.usermodel.Document;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.util.Units;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblPr;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTTblWidth;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STTblWidth;

/**
 * Monta o .docx do Relatorio Tecnico Final via Apache POI (XWPF), seguindo a
 * estrutura de 14 secoes do modelo "RELATORIO TECNICO FINAL - V2.docx"
 * (Instituto DHI). So formatacao/escrita aqui - todo calculo/agregacao ja
 * veio pronto em RelatorioDados (ver ReportService).
 *
 * Nao tenta reproduzir a capa/identidade visual exata do modelo original
 * (imagem de capa, sumario automatico com numero de pagina) - gera um
 * documento Word limpo e completo, com uma identidade visual propria
 * (paleta consistente com o sistema web) que o consultor pode revisar antes
 * de assinar e enviar ao cliente (mesmo fluxo de revisao humana que ele ja
 * faz hoje).
 */
class DocxRelatorioBuilder {

    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    // Paleta alinhada com o design system do frontend (indigo + neutros).
    private static final String COR_PRIMARIA = "4F46E5";
    private static final String COR_PRIMARIA_ESCURA = "4338CA";
    private static final String COR_TEXTO = "1A1D29";
    private static final String COR_TEXTO_MUTED = "64697B";
    private static final String COR_BORDA = "D9DCE6";
    private static final String COR_FUNDO_CLARO = "F3F4F9";
    private static final String COR_BRANCO = "FFFFFF";

    // Cores da legenda de classificação (mesmos 4 niveis de ClassificacaoRisco).
    private static final String COR_MUITO_FAVORAVEL = "15803D";
    private static final String COR_FAVORAVEL = "65A30D";
    private static final String COR_ATENCAO = "B45309";
    private static final String COR_PREOCUPANTE = "B91C1C";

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
        secao10PlanoDeAcao(doc, dados);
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
        XWPFRun run = p.createRun();
        run.setBold(true);
        run.setFontFamily("Calibri");
        if (nivel == 1) {
            p.setSpacingBefore(360);
            p.setSpacingAfter(180);
            p.setBorderBottom(Borders.SINGLE);
            run.setFontSize(16);
            run.setColor(COR_PRIMARIA_ESCURA);
        } else if (nivel == 2) {
            p.setSpacingBefore(260);
            p.setSpacingAfter(140);
            run.setFontSize(13);
            run.setColor(COR_TEXTO);
        } else {
            p.setSpacingBefore(200);
            p.setSpacingAfter(120);
            run.setFontSize(12);
            run.setColor(COR_TEXTO);
        }
        run.setText(texto);
    }

    private void paragrafo(XWPFDocument doc, String texto) {
        XWPFParagraph p = doc.createParagraph();
        p.setAlignment(ParagraphAlignment.BOTH);
        p.setSpacingAfter(160);
        p.setSpacingBetween(1.15);
        XWPFRun run = p.createRun();
        run.setFontFamily("Calibri");
        run.setFontSize(11);
        run.setColor(COR_TEXTO);
        run.setText(texto);
    }

    private void paragrafos(XWPFDocument doc, List<String> textos) {
        for (String texto : textos) {
            paragrafo(doc, texto);
        }
    }

    /** Fase E: nota de transparência exibida quando o texto da seção veio de IA (Claude), não do template. */
    private void notaTransparenciaIa(XWPFDocument doc) {
        XWPFParagraph p = doc.createParagraph();
        p.setAlignment(ParagraphAlignment.BOTH);
        p.setSpacingAfter(160);
        XWPFRun run = p.createRun();
        run.setFontFamily("Calibri");
        run.setFontSize(9);
        run.setItalic(true);
        run.setColor(COR_TEXTO_MUTED);
        run.setText("Texto gerado com auxílio de Inteligência Artificial a partir dos dados agregados desta "
                + "pesquisa. Revisão e validação pelo responsável técnico são recomendadas antes da entrega deste "
                + "relatório.");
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
        p.setSpacingAfter(160);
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
            run.setColor(COR_TEXTO);
            run.setText("• " + item);
        }
    }

    private void celula(XWPFTableCell celula, String texto, boolean negrito) {
        celula(celula, texto, negrito, null, null);
    }

    private void celula(XWPFTableCell celula, String texto, boolean negrito, String corTexto, String corFundo) {
        XWPFParagraph p = celula.getParagraphs().get(0);
        p.setSpacingAfter(0);
        XWPFRun run = p.createRun();
        run.setBold(negrito);
        run.setFontFamily("Calibri");
        run.setFontSize(10);
        run.setColor(corTexto != null ? corTexto : COR_TEXTO);
        run.setText(texto != null ? texto : "-");
        if (corFundo != null) {
            celula.setColor(corFundo);
        }
        celula.setVerticalAlignment(XWPFTableCell.XWPFVertAlign.CENTER);
    }

    /** Aplica bordas finas e consistentes (cor neutra) em toda a tabela - as
     * tabelas criadas "cruas" pelo POI não têm nenhuma borda visível. */
    private void bordaTabela(XWPFTable table) {
        table.setTopBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, COR_BORDA);
        table.setBottomBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, COR_BORDA);
        table.setLeftBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, COR_BORDA);
        table.setRightBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, COR_BORDA);
        table.setInsideHBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, COR_BORDA);
        table.setInsideVBorder(XWPFTable.XWPFBorderType.SINGLE, 4, 0, COR_BORDA);
    }

    /** Estica a tabela para ocupar 100% da largura útil da página (por
     * padrão o POI não faz isso, e a tabela fica "encolhida" no Word). */
    private void larguraTotal(XWPFTable table) {
        CTTblPr tblPr = table.getCTTbl().getTblPr();
        CTTblWidth largura = tblPr.isSetTblW() ? tblPr.getTblW() : tblPr.addNewTblW();
        largura.setType(STTblWidth.PCT);
        largura.setW(java.math.BigInteger.valueOf(5000));
    }

    /** Cabeçalho de tabela com fundo na cor de marca e texto branco em negrito. */
    private void cabecalhoTabela(XWPFTable table, String... colunas) {
        XWPFTableRow linha = table.getRow(0);
        for (int i = 0; i < colunas.length; i++) {
            celula(linha.getCell(i), colunas[i], true, COR_BRANCO, COR_PRIMARIA_ESCURA);
        }
    }

    private String naoInformado(String valor) {
        return (valor == null || valor.isBlank()) ? "[a preencher]" : valor;
    }

    private String formatarData(java.time.OffsetDateTime data) {
        return data != null ? data.toLocalDate().format(DATA_BR) : "[a preencher]";
    }

    // ---- capa ---------------------------------------------------------------

    private void capa(XWPFDocument doc, RelatorioDados dados) throws IOException {
        String nomeEmpresa = (dados.empresa().getNomeFantasia() != null && !dados.empresa().getNomeFantasia().isBlank())
                ? dados.empresa().getNomeFantasia() : dados.empresa().getRazaoSocial();

        // Faixa colorida no topo da capa (tabela 1x1 sombreada) com o título
        // principal - em vez de texto preto solto, dá uma identidade visual
        // ao relatório logo na primeira página.
        XWPFParagraph espacoTopo = doc.createParagraph();
        espacoTopo.setSpacingBefore(600);

        XWPFTable banner = doc.createTable(1, 1);
        larguraTotal(banner);
        banner.setTopBorder(XWPFTable.XWPFBorderType.NONE, 0, 0, COR_BRANCO);
        banner.setBottomBorder(XWPFTable.XWPFBorderType.NONE, 0, 0, COR_BRANCO);
        banner.setLeftBorder(XWPFTable.XWPFBorderType.NONE, 0, 0, COR_BRANCO);
        banner.setRightBorder(XWPFTable.XWPFBorderType.NONE, 0, 0, COR_BRANCO);
        banner.setInsideHBorder(XWPFTable.XWPFBorderType.NONE, 0, 0, COR_BRANCO);
        banner.setInsideVBorder(XWPFTable.XWPFBorderType.NONE, 0, 0, COR_BRANCO);

        XWPFTableCell bannerCelula = banner.getRow(0).getCell(0);
        bannerCelula.setColor(COR_PRIMARIA_ESCURA);
        XWPFParagraph pTitulo = bannerCelula.getParagraphs().get(0);
        pTitulo.setAlignment(ParagraphAlignment.CENTER);
        pTitulo.setSpacingBefore(500);
        pTitulo.setSpacingAfter(80);
        XWPFRun rTitulo = pTitulo.createRun();
        rTitulo.setBold(true);
        rTitulo.setFontSize(26);
        rTitulo.setFontFamily("Calibri");
        rTitulo.setColor(COR_BRANCO);
        rTitulo.setText("RELATÓRIO TÉCNICO FINAL");

        XWPFParagraph pSubtitulo = bannerCelula.addParagraph();
        pSubtitulo.setAlignment(ParagraphAlignment.CENTER);
        pSubtitulo.setSpacingAfter(500);
        XWPFRun rSubtitulo = pSubtitulo.createRun();
        rSubtitulo.setFontSize(13);
        rSubtitulo.setFontFamily("Calibri");
        rSubtitulo.setColor("E0E7FF");
        rSubtitulo.setText("Investigação Psicossocial Organizacional — Metodologia DHI® (MDIPO)");

        XWPFParagraph titulo3 = doc.createParagraph();
        titulo3.setAlignment(ParagraphAlignment.CENTER);
        titulo3.setSpacingBefore(500);
        XWPFRun r3 = titulo3.createRun();
        r3.setBold(true);
        r3.setFontSize(15);
        r3.setFontFamily("Calibri");
        r3.setColor(COR_TEXTO);
        r3.setText(nomeEmpresa);

        XWPFParagraph titulo4 = doc.createParagraph();
        titulo4.setAlignment(ParagraphAlignment.CENTER);
        titulo4.setSpacingAfter(500);
        XWPFRun r4 = titulo4.createRun();
        r4.setFontSize(12);
        r4.setFontFamily("Calibri");
        r4.setColor(COR_TEXTO_MUTED);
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
        larguraTotal(table);
        bordaTabela(table);
        for (int i = 0; i < linhas.length; i++) {
            celula(table.getRow(i).getCell(0), linhas[i][0], true, COR_TEXTO, COR_FUNDO_CLARO);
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
        legendaClassificacao(doc);
        tabelaPainel(doc, dados.blocos());

        titulo(doc, "6.2 Síntese Técnica dos Resultados", 2);
        paragrafos(doc, TextoRelatorioEstatico.SINTESE_TECNICA_RESULTADOS_6_2);
        quebraPagina(doc);
    }

    /** Cor associada a cada situação (ver ClassificacaoRisco) - usada tanto na
     * legenda quanto na coluna "Situação Encontrada" da tabela do painel, para
     * a cor ter o mesmo significado nos dois lugares. */
    private String corPorSituacao(String situacao) {
        if (situacao == null) {
            return COR_TEXTO_MUTED;
        }
        return switch (situacao) {
            case "Muito Favorável" -> COR_MUITO_FAVORAVEL;
            case "Favorável" -> COR_FAVORAVEL;
            case "Atenção" -> COR_ATENCAO;
            case "Preocupante" -> COR_PREOCUPANTE;
            default -> COR_TEXTO_MUTED;
        };
    }

    /** Legenda da classificação de risco (escala 1-4) - antes de qualquer
     * resultado por dimensão ser apresentado (painel 6.1 e, por extensão,
     * seção 7), explica o que cada faixa/cor significa. */
    private void legendaClassificacao(XWPFDocument doc) {
        paragrafo(doc, "Os resultados de cada dimensão são expressos por uma média em escala contínua de 1 a 4: "
                + "quanto menor a média, mais favorável é a percepção dos colaboradores sobre aquele aspecto; "
                + "quanto maior, maior a frequência do fator de risco psicossocial investigado. Essa média é "
                + "traduzida na classificação a seguir, utilizada em todo o relatório:");

        String[][] linhas = {
                {"Muito Favorável", "média até 2,0", COR_MUITO_FAVORAVEL},
                {"Favorável", "média de 2,01 a 2,5", COR_FAVORAVEL},
                {"Atenção", "média de 2,51 a 3,0", COR_ATENCAO},
                {"Preocupante", "média acima de 3,0", COR_PREOCUPANTE},
        };
        XWPFTable table = doc.createTable(linhas.length, 2);
        larguraTotal(table);
        bordaTabela(table);
        for (int i = 0; i < linhas.length; i++) {
            celula(table.getRow(i).getCell(0), linhas[i][0], true, COR_BRANCO, linhas[i][2]);
            celula(table.getRow(i).getCell(1), linhas[i][1] + " (escala de 1 a 4)", false);
        }
    }

    private void tabelaPainel(XWPFDocument doc, List<BlocoRelatorio> blocos) {
        XWPFTable table = doc.createTable(blocos.size() + 1, 3);
        larguraTotal(table);
        bordaTabela(table);
        cabecalhoTabela(table, "Dimensão Avaliada", "Situação Encontrada", "Prioridade de Intervenção");
        for (int i = 0; i < blocos.size(); i++) {
            BlocoRelatorio bloco = blocos.get(i);
            String corFundo = (i % 2 == 0) ? COR_BRANCO : COR_FUNDO_CLARO;
            celula(table.getRow(i + 1).getCell(0), bloco.nome(), true, COR_TEXTO, corFundo);
            celula(table.getRow(i + 1).getCell(1), bloco.situacao(), true, corPorSituacao(bloco.situacao()), corFundo);
            celula(table.getRow(i + 1).getCell(2), bloco.prioridade(), false, COR_TEXTO, corFundo);
        }
    }

    // ---- secao 7 --------------------------------------------------------------

    private void secao7ResultadosPorDimensao(XWPFDocument doc, RelatorioDados dados) throws IOException {
        titulo(doc, "7. RESULTADOS POR DIMENSÃO", 1);
        int numeroDimensao = 1;
        for (BlocoRelatorio bloco : dados.blocos()) {
            titulo(doc, "7." + numeroDimensao + " " + bloco.nome(), 2);
            for (PerguntaRelatorio pergunta : bloco.perguntas()) {
                paragrafo(doc, pergunta.numero() + ". " + pergunta.texto());
                imagem(doc, pergunta.graficoPng(), 380, 290);
                paragrafo(doc, pergunta.interpretacao());
            }
            titulo(doc, "Síntese Técnica da Dimensão", 3);
            paragrafo(doc, bloco.sinteseTecnica());
            numeroDimensao++;
        }
        if (dados.textosGeradosPorIa()) {
            notaTransparenciaIa(doc);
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
        if (dados.textosGeradosPorIa()) {
            notaTransparenciaIa(doc);
        }
        tabelaPainel(doc, dados.blocos());
        quebraPagina(doc);
    }

    // ---- secao 10 --------------------------------------------------------------

    private void secao10PlanoDeAcao(XWPFDocument doc, RelatorioDados dados) {
        titulo(doc, "10. PLANO DE AÇÃO SUGERIDO", 1);
        paragrafo(doc, "As ações e indicadores abaixo são sugestões de partida a partir dos achados deste "
                + "relatório; o plano de ação final - incluindo responsável, prazo e status - é definido e "
                + "validado pelo consultor em conjunto com a empresa.");

        String[] cabecalho = {"AÇÃO", "RESPONSÁVEL", "PRAZO", "INDICADOR", "STATUS"};
        List<ItemPlanoAcao> itens = dados.planoDeAcao();
        int totalLinhas = Math.max(6, itens.size());
        XWPFTable table = doc.createTable(totalLinhas + 1, cabecalho.length);
        larguraTotal(table);
        bordaTabela(table);
        cabecalhoTabela(table, cabecalho);
        for (int linha = 1; linha <= totalLinhas; linha++) {
            ItemPlanoAcao item = linha <= itens.size() ? itens.get(linha - 1) : null;
            String acao = item != null ? "[" + item.dimensao() + "] " + item.acao() : "";
            String indicador = item != null ? item.indicador() : "";
            String corFundo = (linha % 2 == 0) ? COR_FUNDO_CLARO : COR_BRANCO;
            celula(table.getRow(linha).getCell(0), acao, false, COR_TEXTO, corFundo);
            celula(table.getRow(linha).getCell(1), "", false, COR_TEXTO, corFundo);
            celula(table.getRow(linha).getCell(2), "", false, COR_TEXTO, corFundo);
            celula(table.getRow(linha).getCell(3), indicador, false, COR_TEXTO, corFundo);
            celula(table.getRow(linha).getCell(4), "", false, COR_TEXTO, corFundo);
        }

        if (dados.textosGeradosPorIa()) {
            notaTransparenciaIa(doc);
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
        if (dados.textosGeradosPorIa()) {
            notaTransparenciaIa(doc);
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
    }

    // ---- referencias --------------------------------------------------------------

    private void referencias(XWPFDocument doc) {
        titulo(doc, "REFERÊNCIAS", 1);
        paragrafos(doc, TextoRelatorioEstatico.REFERENCIAS);
    }
}
