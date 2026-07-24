package com.pesquisanr1.backend.service.report;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.title.LegendTitle;
import org.jfree.chart.ui.RectangleEdge;
import org.jfree.data.general.DefaultPieDataset;
import org.springframework.stereotype.Component;

/**
 * Gera os graficos de pizza como imagem PNG para embutir no Relatorio
 * Tecnico Final (.docx) - Fase C. O relatorio e um documento Word estatico,
 * entao os graficos da tela ("Detalhes por pergunta", em CSS/React) precisam
 * ser "impressos" como imagem; usamos JFreeChart para isso no backend, sem
 * depender de renderizar a pagina React em lugar nenhum.
 */
@Component
public class GraficoImagemService {

    // Paleta alinhada com o design system do frontend (indigo/teal como cores
    // de marca, com tons de apoio para categorias adicionais) - mantem a
    // identidade visual consistente entre a tela e o relatorio em Word.
    private static final Color[] PALETA = {
            new Color(0x4f, 0x46, 0xe5), new Color(0x0d, 0x94, 0x88), new Color(0xf5, 0x9e, 0x0b),
            new Color(0xdc, 0x26, 0x26), new Color(0x7c, 0x3a, 0xed), new Color(0x0e, 0xa5, 0xe9),
            new Color(0x15, 0x80, 0x3d),
    };

    private static final Color COR_TEXTO = new Color(0x1a, 0x1d, 0x29);

    /**
     * @param valoresPorLabel mapa rotulo -> contagem, na ordem em que deve
     *                        aparecer na legenda/fatias (usar LinkedHashMap).
     */
    public byte[] gerarPizzaPng(Map<String, Integer> valoresPorLabel, int larguraPx, int alturaPx) {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        for (Map.Entry<String, Integer> entrada : valoresPorLabel.entrySet()) {
            dataset.setValue(entrada.getKey(), entrada.getValue());
        }

        JFreeChart chart = ChartFactory.createPieChart(null, dataset, true, false, false);
        chart.setBackgroundPaint(Color.WHITE);
        chart.setAntiAlias(true);
        chart.setTextAntiAlias(true);

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setInteriorGap(0.03);
        // Contorno branco fino entre as fatias - visual "flat" mais limpo,
        // em vez do contorno cinza padrao do JFreeChart.
        plot.setSectionOutlinesVisible(true);
        plot.setDefaultSectionOutlinePaint(Color.WHITE);
        plot.setDefaultSectionOutlineStroke(new BasicStroke(2f));
        // Sem rotulo/callout em cima da fatia (poluia o grafico, ficava
        // sobreposto em fatias pequenas) - o rotulo + percentual aparece
        // so na legenda, reposicionada para baixo do grafico.
        plot.setLabelGenerator(null);
        plot.setLegendLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1} ({2})"));

        int indiceCor = 0;
        for (String rotulo : valoresPorLabel.keySet()) {
            plot.setSectionPaint(rotulo, PALETA[indiceCor % PALETA.length]);
            plot.setSectionOutlinePaint(rotulo, Color.WHITE);
            indiceCor++;
        }

        LegendTitle legenda = chart.getLegend();
        if (legenda != null) {
            legenda.setPosition(RectangleEdge.BOTTOM);
            legenda.setItemFont(new Font("SansSerif", Font.PLAIN, 12));
            legenda.setBackgroundPaint(Color.WHITE);
        }

        try {
            ByteArrayOutputStream saida = new ByteArrayOutputStream();
            ChartUtils.writeChartAsPNG(saida, chart, larguraPx, alturaPx);
            return saida.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao gerar imagem do grafico", e);
        }
    }
}
