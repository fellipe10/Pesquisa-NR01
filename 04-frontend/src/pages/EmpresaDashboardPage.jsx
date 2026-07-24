import { useEffect, useMemo, useState } from 'react';
import { Link, useOutletContext } from 'react-router-dom';
import { api } from '../api/client';
import GraficoPizza from '../components/GraficoPizza';
import Carregando from '../components/Carregando';

const BADGE_STATUS = {
  ATIVA: 'badge-ativa',
  ENCERRADA: 'badge-encerrada',
  RASCUNHO: 'badge-rascunho',
};

/** Escolhe a pesquisa mais relevante para o resumo: a ATIVA mais recente,
 * ou, se nao houver nenhuma ativa, a mais recente de qualquer status. */
function escolherPesquisaDestaque(pesquisas) {
  if (!pesquisas || pesquisas.length === 0) return null;
  const ativas = pesquisas.filter((p) => p.status === 'ATIVA');
  const lista = ativas.length > 0 ? ativas : pesquisas;
  return lista.reduce((maisRecente, p) => (p.id > maisRecente.id ? p : maisRecente), lista[0]);
}

export default function EmpresaDashboardPage() {
  const { empresa, departamentos, colaboradores, pesquisas, recarregar } = useOutletContext();
  const [dadosPesquisa, setDadosPesquisa] = useState(null);
  const [erro, setErro] = useState(null);

  const [editandoHeadcount, setEditandoHeadcount] = useState(false);
  const [headcount, setHeadcount] = useState('');
  const [salvandoHeadcount, setSalvandoHeadcount] = useState(false);

  // Dados usados na geracao automatica do Relatorio Tecnico Final (Fase A) e
  // no texto de abertura do formulario publico.
  const [editandoRelatorio, setEditandoRelatorio] = useState(false);
  const [dadosRelatorio, setDadosRelatorio] = useState({
    cidade: '',
    uf: '',
    responsavelTecnicoNome: '',
    responsavelTecnicoCrp: '',
    textoAberturaFormulario: '',
  });
  const [salvandoRelatorio, setSalvandoRelatorio] = useState(false);

  const pesquisaDestaque = useMemo(() => escolherPesquisaDestaque(pesquisas), [pesquisas]);

  useEffect(() => {
    if (!pesquisaDestaque) {
      setDadosPesquisa(null);
      return;
    }
    api
      .get(`/api/pesquisas/${pesquisaDestaque.id}/dashboard`)
      .then(setDadosPesquisa)
      .catch((err) => setErro(err.message));
  }, [pesquisaDestaque]);

  useEffect(() => {
    if (empresa) setHeadcount(empresa.quantidadeColaboradores ?? '');
  }, [empresa]);

  useEffect(() => {
    if (empresa) {
      setDadosRelatorio({
        cidade: empresa.cidade || '',
        uf: empresa.uf || '',
        responsavelTecnicoNome: empresa.responsavelTecnicoNome || '',
        responsavelTecnicoCrp: empresa.responsavelTecnicoCrp || '',
        textoAberturaFormulario: empresa.textoAberturaFormulario || '',
      });
    }
  }, [empresa]);

  async function salvarHeadcount(e) {
    e.preventDefault();
    setSalvandoHeadcount(true);
    setErro(null);
    try {
      await api.put(`/api/empresas/${empresa.id}`, {
        razaoSocial: empresa.razaoSocial,
        nomeFantasia: empresa.nomeFantasia,
        cnpj: empresa.cnpj,
        contatoNome: empresa.contatoNome,
        contatoEmail: empresa.contatoEmail,
        contatoTelefone: empresa.contatoTelefone,
        quantidadeColaboradores: headcount ? Number(headcount) : null,
        cidade: empresa.cidade,
        uf: empresa.uf,
        responsavelTecnicoNome: empresa.responsavelTecnicoNome,
        responsavelTecnicoCrp: empresa.responsavelTecnicoCrp,
        textoAberturaFormulario: empresa.textoAberturaFormulario,
      });
      setEditandoHeadcount(false);
      await recarregar();
      if (pesquisaDestaque) {
        api.get(`/api/pesquisas/${pesquisaDestaque.id}/dashboard`).then(setDadosPesquisa);
      }
    } catch (err) {
      setErro(err.message);
    } finally {
      setSalvandoHeadcount(false);
    }
  }

  async function salvarDadosRelatorio(e) {
    e.preventDefault();
    setSalvandoRelatorio(true);
    setErro(null);
    try {
      await api.put(`/api/empresas/${empresa.id}`, {
        razaoSocial: empresa.razaoSocial,
        nomeFantasia: empresa.nomeFantasia,
        cnpj: empresa.cnpj,
        contatoNome: empresa.contatoNome,
        contatoEmail: empresa.contatoEmail,
        contatoTelefone: empresa.contatoTelefone,
        quantidadeColaboradores: empresa.quantidadeColaboradores,
        cidade: dadosRelatorio.cidade || null,
        uf: dadosRelatorio.uf || null,
        responsavelTecnicoNome: dadosRelatorio.responsavelTecnicoNome || null,
        responsavelTecnicoCrp: dadosRelatorio.responsavelTecnicoCrp || null,
        textoAberturaFormulario: dadosRelatorio.textoAberturaFormulario || null,
      });
      setEditandoRelatorio(false);
      await recarregar();
    } catch (err) {
      setErro(err.message);
    } finally {
      setSalvandoRelatorio(false);
    }
  }

  const pesquisasAtivas = pesquisas.filter((p) => p.status === 'ATIVA').length;

  return (
    <div>
      <h1>{empresa?.razaoSocial}</h1>
      <p className="muted">CNPJ {empresa?.cnpj}</p>
      {erro && <div className="error-msg">{erro}</div>}

      <section className="card kpi-row">
        <div className="kpi">
          <span className="kpi-valor">{departamentos.length}</span>
          <span className="kpi-label">Departamentos</span>
        </div>
        <div className="kpi">
          <span className="kpi-valor">{colaboradores.length}</span>
          <span className="kpi-label">Colaboradores cadastrados</span>
        </div>
        <div className="kpi">
          <span className="kpi-valor">{pesquisasAtivas}</span>
          <span className="kpi-label">Pesquisas ativas</span>
        </div>
      </section>

      <section className="card">
        <h2>Quantidade de pessoas na empresa</h2>
        <p className="muted">
          Usado como base para calcular a taxa de adesão real (respondentes ÷ total de pessoas), já
          que nem todo colaborador precisa estar cadastrado no sistema — sem esse número, a adesão é
          calculada só sobre quem já está cadastrado e pode ficar sempre próxima de 100%.
        </p>
        {!editandoHeadcount ? (
          <p>
            <strong>{empresa?.quantidadeColaboradores ?? 'não informado'}</strong>{' '}
            <button type="button" onClick={() => setEditandoHeadcount(true)}>Editar</button>
          </p>
        ) : (
          <form className="form-row" onSubmit={salvarHeadcount}>
            <input
              type="number"
              min="0"
              placeholder="Ex: 250"
              value={headcount}
              onChange={(e) => setHeadcount(e.target.value)}
            />
            <button type="submit" disabled={salvandoHeadcount}>
              {salvandoHeadcount ? 'Salvando...' : 'Salvar'}
            </button>
            <button type="button" onClick={() => setEditandoHeadcount(false)}>Cancelar</button>
          </form>
        )}
      </section>

      <section className="card">
        <h2>Dados para o Relatório Técnico e formulário público</h2>
        <p className="muted">
          Cidade/UF e responsável técnico entram no Relatório Técnico Final gerado automaticamente. O texto de
          abertura aparece para o colaborador antes de começar a responder o formulário público (modelo em{' '}
          <code>RASCUNHO.docx</code>).
        </p>
        {!editandoRelatorio ? (
          <>
            <p><strong>Cidade/UF:</strong> {empresa?.cidade || 'não informado'}{empresa?.uf ? ` - ${empresa.uf}` : ''}</p>
            <p><strong>Responsável técnico:</strong> {empresa?.responsavelTecnicoNome || 'não informado'}{empresa?.responsavelTecnicoCrp ? ` (CRP ${empresa.responsavelTecnicoCrp})` : ''}</p>
            <p><strong>Texto de abertura:</strong> {empresa?.textoAberturaFormulario ? 'preenchido' : 'não informado'}</p>
            <button type="button" onClick={() => setEditandoRelatorio(true)}>Editar</button>
          </>
        ) : (
          <form className="form-grid-2col" onSubmit={salvarDadosRelatorio}>
            <input
              placeholder="Cidade"
              value={dadosRelatorio.cidade}
              onChange={(e) => setDadosRelatorio({ ...dadosRelatorio, cidade: e.target.value })}
            />
            <input
              placeholder="UF"
              maxLength={2}
              value={dadosRelatorio.uf}
              onChange={(e) => setDadosRelatorio({ ...dadosRelatorio, uf: e.target.value.toUpperCase() })}
            />
            <input
              placeholder="Nome do responsável técnico"
              value={dadosRelatorio.responsavelTecnicoNome}
              onChange={(e) => setDadosRelatorio({ ...dadosRelatorio, responsavelTecnicoNome: e.target.value })}
            />
            <input
              placeholder="CRP (ex: 09/21428)"
              value={dadosRelatorio.responsavelTecnicoCrp}
              onChange={(e) => setDadosRelatorio({ ...dadosRelatorio, responsavelTecnicoCrp: e.target.value })}
            />
            <label style={{ gridColumn: '1 / -1' }}>
              Texto de abertura do formulário público
              <textarea
                rows={6}
                value={dadosRelatorio.textoAberturaFormulario}
                onChange={(e) => setDadosRelatorio({ ...dadosRelatorio, textoAberturaFormulario: e.target.value })}
              />
            </label>
            <div>
              <button type="submit" disabled={salvandoRelatorio}>
                {salvandoRelatorio ? 'Salvando...' : 'Salvar'}
              </button>
              <button type="button" onClick={() => setEditandoRelatorio(false)}>Cancelar</button>
            </div>
          </form>
        )}
      </section>

      {!pesquisaDestaque && (
        <section className="card">
          <p className="muted">
            Nenhuma pesquisa disparada ainda. Vá em <Link to="pesquisas">Pesquisas</Link> para começar.
          </p>
        </section>
      )}

      {pesquisaDestaque && (
        <section className="card">
          <h2>{pesquisaDestaque.nomeCiclo}</h2>
          <p className="muted">
            Status: <span className={`badge ${BADGE_STATUS[pesquisaDestaque.status] || 'badge-encerrada'}`}>{pesquisaDestaque.status}</span>
          </p>
          {!dadosPesquisa ? (
            <Carregando texto="Carregando dados da pesquisa..." />
          ) : (
            <>
              <GraficoPizza
                titulo="Quem já respondeu"
                fatias={[
                  { label: 'Responderam', valor: dadosPesquisa.respondentesConcluidos, cor: '#2e7d32' },
                  {
                    label: 'Ainda não responderam',
                    valor: Math.max(dadosPesquisa.colaboradoresAtivos - dadosPesquisa.respondentesConcluidos, 0),
                    cor: '#c62828',
                  },
                ]}
              />
              <p>
                <Link to={`/pesquisas/${pesquisaDestaque.id}/dashboard`} className="btn-secundario btn-link">
                  Ver dashboard completo desta pesquisa →
                </Link>
              </p>
            </>
          )}
        </section>
      )}
    </div>
  );
}
