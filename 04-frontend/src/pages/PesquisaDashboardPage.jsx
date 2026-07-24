import { useEffect, useMemo, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api/client';
import GraficoPizza from '../components/GraficoPizza';
import GraficoBarras from '../components/GraficoBarras';
import Carregando from '../components/Carregando';

const CORES_NIVEL = {
  BAIXO: '#2e7d32',
  MEDIO: '#f9a825',
  ALTO: '#c62828',
};

/** Legenda visual (bolinha + faixa numérica) da classificação de risco usada
 * no KPI "Risco geral" e no gráfico "Risco por departamento" logo abaixo -
 * sem isso, verde/amarelo/vermelho não diz nada sobre onde ficam os cortes. */
function LegendaRisco() {
  const niveis = [
    { nivel: 'BAIXO', label: 'Baixo risco', faixa: '≤ 2.0' },
    { nivel: 'MEDIO', label: 'Médio risco', faixa: '≤ 3.0' },
    { nivel: 'ALTO', label: 'Alto risco', faixa: '> 3.0' },
  ];
  return (
    <div className="legenda-risco">
      {niveis.map((n) => (
        <span key={n.nivel} className="legenda-risco-item">
          <span className="legenda-risco-dot" style={{ background: CORES_NIVEL[n.nivel] }} />
          {n.label} <span className="muted">({n.faixa}, escala 1-4)</span>
        </span>
      ))}
    </div>
  );
}

function truncar(texto, tamanho) {
  if (!texto) return '';
  if (!tamanho) return texto;
  return texto.length > tamanho ? `${texto.slice(0, tamanho)}…` : texto;
}

/** Monta as fatias da pizza. O "valor" da fatia e a media de risco (1-4).
 * tamanho = null/undefined mantem o texto completo (sem truncar). */
function fatiasDeRisco(lista, labelKey, tamanho = 28) {
  return lista
    .filter((item) => item.media != null)
    .map((item) => ({ label: truncar(item[labelKey], tamanho), valor: item.media, cor: CORES_NIVEL[item.nivel] || '#999' }));
}

// Em vez de uma media unica por dimensao (que pode "esconder" respostas
// ruins atras de um numero geral favoravel), mostra os dois percentuais
// reais lado a lado: % de respostas nas opcoes mais favoraveis (Otimo/Bom)
// e % nas menos favoraveis (Regular/Ruim) - ja considerando a polaridade
// normalizada de cada pergunta (ver DimensaoRiscoResponse no backend).
// Pedido do consultor: dado assim fica mais defensavel numa fiscalizacao,
// porque os dois numeros somam ~100% das respostas de verdade, em vez de
// uma media que pode parecer boa mesmo havendo bastante gente insatisfeita.
function DimensaoFavorabilidade({ dimensao }) {
  const bom = dimensao.percentualOtimoBom;
  const ruim = dimensao.percentualRegularRuim;

  if (bom == null || ruim == null) {
    return (
      <div className="dimensao-favorabilidade">
        <h3>{dimensao.nome}</h3>
        <p className="muted">Sem respostas suficientes nesta dimensão neste ciclo.</p>
      </div>
    );
  }

  return (
    <div className="dimensao-favorabilidade">
      <h3>{dimensao.nome}</h3>
      <div className="favorabilidade-linha favorabilidade-bom">
        <span className="favorabilidade-percentual">{bom.toFixed(0)}%</span>
        <div>
          <strong>Ótimo/Bom</strong>
          <p className="muted">
            {bom.toFixed(0)}% das respostas desta dimensão ficaram nas opções mais favoráveis da escala
            (ex.: "Nunca"/"Raramente"), já com a polaridade de cada pergunta corrigida.
          </p>
        </div>
      </div>
      <div className="favorabilidade-linha favorabilidade-ruim">
        <span className="favorabilidade-percentual">{ruim.toFixed(0)}%</span>
        <div>
          <strong>Regular/Ruim</strong>
          <p className="muted">
            {ruim.toFixed(0)}% das respostas ficaram nas opções que indicam maior frequência do fator
            avaliado (ex.: "Frequentemente"/"Sempre"), merecendo atenção da gestão.
          </p>
        </div>
      </div>
    </div>
  );
}

export default function PesquisaDashboardPage() {
  const { pesquisaId } = useParams();
  const [dados, setDados] = useState(null);
  const [empresaId, setEmpresaId] = useState(null);
  const [erro, setErro] = useState(null);
  const [erroExportacao, setErroExportacao] = useState(null);
  const [exportando, setExportando] = useState(false);
  const [gerandoRelatorio, setGerandoRelatorio] = useState(false);
  const [filtroDepartamento, setFiltroDepartamento] = useState('');

  useEffect(() => {
    api
      .get(`/api/pesquisas/${pesquisaId}/dashboard`)
      .then(setDados)
      .catch((err) => setErro(err.message));
    // Busca a pesquisa em si (nao so o dashboard) so para saber de qual
    // empresa ela e - o link "Voltar" usa isso para levar de volta ao
    // dashboard daquela empresa, em vez de ir para a lista geral.
    api
      .get(`/api/pesquisas/${pesquisaId}`)
      .then((p) => setEmpresaId(p.empresaId))
      .catch(() => {});
  }, [pesquisaId]);

  const porDepartamentoFiltrado = useMemo(() => {
    if (!dados) return [];
    if (!filtroDepartamento) return dados.porDepartamento;
    return dados.porDepartamento.filter((d) => String(d.departamentoId) === filtroDepartamento);
  }, [dados, filtroDepartamento]);

  // Erro separado do erro de carregamento inicial (acima): uma falha ao
  // exportar nao pode apagar o dashboard inteiro da tela, que ja carregou
  // com sucesso - so mostra um aviso, sem sumir com os graficos.
  async function exportarCsv() {
    setErroExportacao(null);
    setExportando(true);
    try {
      await api.download(
        `/api/pesquisas/${pesquisaId}/dashboard/exportar`,
        `dashboard-pesquisa-${pesquisaId}.csv`
      );
    } catch (err) {
      setErroExportacao(err.message);
    } finally {
      setExportando(false);
    }
  }

  // Gera o Relatório Técnico Final (.docx) - automático a partir dos dados
  // da pesquisa. A partir da Fase E, as seções "Considerações Técnicas"
  // (9.1) e "Conclusão" (11) usam IA (Claude), a pedido do consultor; o
  // restante do relatório continua determinístico (ver ReportService no
  // backend). Ainda precisa de revisão do consultor antes de assinar/enviar
  // ao cliente.
  async function gerarRelatorio() {
    setErroExportacao(null);
    setGerandoRelatorio(true);
    try {
      await api.download(
        `/api/pesquisas/${pesquisaId}/relatorio`,
        `relatorio-tecnico-pesquisa-${pesquisaId}.docx`
      );
    } catch (err) {
      setErroExportacao(err.message);
    } finally {
      setGerandoRelatorio(false);
    }
  }

  if (erro) return <p className="error-msg">{erro}</p>;
  if (!dados) return <Carregando texto="Carregando dashboard da pesquisa..." />;

  const naoResponderam = Math.max(dados.colaboradoresAtivos - dados.respondentesConcluidos, 0);

  return (
    <div>
      <p>
        <Link to={empresaId ? `/empresas/${empresaId}` : '/'} className="link-voltar">&larr; Voltar</Link>
      </p>
      <div className="secao-header-com-filtro">
        <h1>Dashboard da pesquisa</h1>
        <div className="acoes-header-dashboard">
          <Link to={`/pesquisas/${pesquisaId}/detalhes-por-pergunta`} className="btn-secundario btn-link">
            Ver detalhes por pergunta
          </Link>
          <button type="button" className="btn-secundario" onClick={exportarCsv} disabled={exportando}>
            {exportando ? 'Exportando...' : 'Exportar CSV'}
          </button>
          <button type="button" onClick={gerarRelatorio} disabled={gerandoRelatorio}>
            {gerandoRelatorio ? 'Gerando relatório...' : 'Gerar Relatório Técnico'}
          </button>
        </div>
      </div>
      {erroExportacao && <div className="error-msg">{erroExportacao}</div>}
      <p className="muted">
        O relatório é gerado automaticamente a partir dos dados desta pesquisa. As seções "Considerações
        Técnicas" e "Conclusão" contam com auxílio de IA para maior precisão na análise; o restante segue
        um modelo fixo. Revise o conteúdo antes de assinar e enviar ao cliente.
      </p>

      <section className="card kpi-row">
        <div className="kpi">
          <span className="kpi-valor">{dados.respondentesConcluidos}/{dados.colaboradoresAtivos}</span>
          <span className="kpi-label">Taxa de adesão</span>
          <span className="kpi-sub">
            {dados.taxaAdesao != null ? `${(dados.taxaAdesao * 100).toFixed(2)}%` : '-'}
          </span>
        </div>
        <div className="kpi">
          <span className="kpi-valor" style={{ color: CORES_NIVEL[dados.riscoGeralNivel] }}>
            {dados.riscoGeralMedia != null ? dados.riscoGeralMedia.toFixed(2) : '-'}
          </span>
          <span className="kpi-label">Risco geral (1-4)</span>
          <span className="kpi-sub">{dados.riscoGeralNivel || '-'}</span>
        </div>
        <div className="kpi">
          <span className="kpi-valor">{dados.totalRespostas}</span>
          <span className="kpi-label">Total de respostas</span>
        </div>
      </section>

      <section className="card">
        <GraficoPizza
          titulo="Quantidade de pessoas que respondeu vs total da empresa"
          fatias={[
            { label: 'Responderam', valor: dados.respondentesConcluidos, cor: '#2e7d32' },
            { label: 'Ainda não responderam', valor: naoResponderam, cor: '#c62828' },
          ]}
        />
      </section>

      <section className="card">
        <h2>Risco por dimensão psicossocial</h2>
        <p className="muted">
          Para cada dimensão, mostramos o percentual real de respostas favoráveis e desfavoráveis — não
          uma média única — para deixar claro que respostas menos favoráveis não estão "escondidas" atrás
          de uma média boa.
        </p>
        <div className="lista-dimensao-favorabilidade">
          {dados.porDimensao.map((d) => (
            <DimensaoFavorabilidade key={d.blocoId} dimensao={d} />
          ))}
        </div>
      </section>

      <section className="card">
        <div className="secao-header-com-filtro">
          <h2>Risco por departamento</h2>
          {dados.porDepartamento.length > 0 && (
            <label className="filtro-departamento">
              Filtrar por departamento
              <select value={filtroDepartamento} onChange={(e) => setFiltroDepartamento(e.target.value)}>
                <option value="">Todos os departamentos</option>
                {dados.porDepartamento.map((d) => (
                  <option key={d.departamentoId} value={d.departamentoId}>{d.nome}</option>
                ))}
              </select>
            </label>
          )}
        </div>
        {dados.porDepartamento.length === 0 && (
          <p className="muted">Nenhuma resposta com departamento identificado ainda.</p>
        )}
        {porDepartamentoFiltrado.length > 0 && (
          <GraficoBarras itens={fatiasDeRisco(porDepartamentoFiltrado, 'nome')} max={4} />
        )}
      </section>

      <LegendaRisco />

      <p className="muted">
        Limiares de classificação assumidos, a validar com o consultor. Nessa seção, cada barra
        representa a média de risco (1-4) do departamento, não uma proporção de pessoas.
      </p>
    </div>
  );
}
