import { useEffect, useMemo, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api/client';
import GraficoPizza from '../components/GraficoPizza';

const CORES_NIVEL = {
  BAIXO: '#2e7d32',
  MEDIO: '#f9a825',
  ALTO: '#c62828',
};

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

export default function PesquisaDashboardPage() {
  const { pesquisaId } = useParams();
  const [dados, setDados] = useState(null);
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

  // Gera o Relatório Técnico Final (.docx) - 100% automático a partir dos
  // dados da pesquisa, sem IA (ver ReportService no backend). Ainda precisa
  // de revisão do consultor antes de assinar/enviar ao cliente.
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
  if (!dados) return <p>Carregando...</p>;

  const naoResponderam = Math.max(dados.colaboradoresAtivos - dados.respondentesConcluidos, 0);

  return (
    <div>
      <p><Link to="/empresas">&larr; Voltar</Link></p>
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
        O relatório é gerado automaticamente a partir dos dados desta pesquisa (sem uso de IA). Revise o
        conteúdo antes de assinar e enviar ao cliente.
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
        <GraficoPizza fatias={fatiasDeRisco(dados.porDimensao, 'nome')} />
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
          <GraficoPizza fatias={fatiasDeRisco(porDepartamentoFiltrado, 'nome')} />
        )}
      </section>

      <p className="muted">
        Classificação: verde = baixo risco (≤2.0), amarelo = médio (≤3.0), vermelho = alto risco (&gt;3.0).
        Limiares assumidos, a validar com o consultor. A fatia da pizza representa o peso da média de
        risco (1-4) de cada item, não uma proporção de pessoas.
      </p>
    </div>
  );
}
