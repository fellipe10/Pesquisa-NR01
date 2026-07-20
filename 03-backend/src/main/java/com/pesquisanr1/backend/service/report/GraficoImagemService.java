package com.pesquisanr1.backend.service.report;

import java.awt.Color;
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

    // Mesma ideia de paleta por opcao/categoria usada em RespostasPorPergunta.jsx
    // (PALETA_OPCOES) - mantem a cor consistente entre a tela e o relatorio.
    private static final Color[] PALETA = {
            new Color(0x1a, 0x73, 0xe8), new Color(0xd9, 0x30, 0x25), new Color(0xf9, 0xab, 0x00),
            new Color(0x1e, 0x8e, 0x3e), new Color(0x84, 0x30, 0xce), new Color(0x12, 0xb5, 0xcb),
            new Color(0x79, 0x55, 0x48),
    };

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

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        // Sem rotulo/callout em cima da fatia (poluia o grafico, ficava
        // sobreposto em fatias pequenas) - o rotulo + percentual aparece
        // so na legenda, reposicionada para baixo do grafico.
        plot.setLabelGenerator(null);
        plot.setLegendLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1} ({2})"));

        int indiceCor = 0;
        for (String rotulo : valoresPorLabel.keySet()) {
            plot.setSectionPaint(rotulo, PALETA[indiceCor % PALETA.length]);
            indiceCor++;
        }

        LegendTitle legenda = chart.getLegend();
        if (legenda != null) {
            legenda.setPosition(RectangleEdge.BOTTOM);
            legenda.setItemFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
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
