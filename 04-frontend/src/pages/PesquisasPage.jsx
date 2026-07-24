import { useState } from 'react';
import { Link, useOutletContext } from 'react-router-dom';
import { api } from '../api/client';

// Opcoes de prazo de resposta (Fase F) - o consultor pensa o prazo em dias
// ("5 dias", "2 dias"), entao oferecemos atalhos comuns em vez de pedir
// datas exatas. "" = sem prazo definido (encerramento so manual).
const BADGE_STATUS = {
  ATIVA: 'badge-ativa',
  ENCERRADA: 'badge-encerrada',
  RASCUNHO: 'badge-rascunho',
};

function BadgeStatus({ status }) {
  return <span className={`badge ${BADGE_STATUS[status] || 'badge-encerrada'}`}>{status}</span>;
}

const OPCOES_DURACAO = [
  { valor: '', label: 'Sem prazo definido' },
  { valor: '2', label: '2 dias' },
  { valor: '5', label: '5 dias' },
  { valor: '7', label: '7 dias' },
  { valor: '15', label: '15 dias' },
  { valor: '30', label: '30 dias' },
];

export default function PesquisasPage() {
  const { pesquisas, empresaId, recarregar } = useOutletContext();
  const [erro, setErro] = useState(null);
  const [encerrando, setEncerrando] = useState(null);
  const [novaPesquisa, setNovaPesquisa] = useState({
    nomeCiclo: '',
    formularioVersaoId: '1',
    permiteRespostaAnonima: true,
    duracaoDias: '',
  });

  async function dispararPesquisa(e) {
    e.preventDefault();
    setErro(null);
    try {
      await api.post('/api/pesquisas', {
        empresaId: Number(empresaId),
        formularioVersaoId: Number(novaPesquisa.formularioVersaoId),
        nomeCiclo: novaPesquisa.nomeCiclo,
        permiteRespostaAnonima: novaPesquisa.permiteRespostaAnonima,
        duracaoDias: novaPesquisa.duracaoDias ? Number(novaPesquisa.duracaoDias) : null,
      });
      setNovaPesquisa({ nomeCiclo: '', formularioVersaoId: '1', permiteRespostaAnonima: true, duracaoDias: '' });
      await recarregar();
    } catch (err) {
      setErro(err.message);
    }
  }

  async function encerrarAgora(pesquisaId) {
    if (!window.confirm('Encerrar esta pesquisa agora? O link público para de aceitar respostas imediatamente.')) {
      return;
    }
    setEncerrando(pesquisaId);
    setErro(null);
    try {
      await api.post(`/api/pesquisas/${pesquisaId}/encerrar`, {});
      await recarregar();
    } catch (err) {
      setErro(err.message);
    } finally {
      setEncerrando(null);
    }
  }

  function formatarPrazo(p) {
    if (!p.dataFim) return '—';
    return new Date(p.dataFim).toLocaleDateString('pt-BR');
  }

  return (
    <div>
      <h1>Pesquisas</h1>
      {erro && <div className="error-msg">{erro}</div>}
      <section className="card">
        <table className="data-table">
          <thead>
            <tr><th>Ciclo</th><th>Status</th><th>Prazo até</th><th>Link público</th><th></th><th></th></tr>
          </thead>
          <tbody>
            {pesquisas.map((p) => (
              <tr key={p.id}>
                <td>{p.nomeCiclo}</td>
                <td><BadgeStatus status={p.status} /></td>
                <td>{formatarPrazo(p)}</td>
                <td><code className="link-token">{p.linkPublico}</code></td>
                <td><Link to={`/pesquisas/${p.id}/dashboard`}>Dashboard</Link></td>
                <td>
                  {p.status === 'ATIVA' && (
                    <button
                      type="button"
                      className="btn-secundario"
                      disabled={encerrando === p.id}
                      onClick={() => encerrarAgora(p.id)}
                    >
                      {encerrando === p.id ? 'Encerrando...' : 'Encerrar agora'}
                    </button>
                  )}
                </td>
              </tr>
            ))}
            {pesquisas.length === 0 && (
              <tr><td colSpan={6} className="muted">Nenhuma pesquisa disparada ainda.</td></tr>
            )}
          </tbody>
        </table>
        <form className="form-row" onSubmit={dispararPesquisa}>
          <input
            placeholder="Nome do ciclo (ex: NR-1 2026 - Ciclo 1)"
            value={novaPesquisa.nomeCiclo}
            onChange={(e) => setNovaPesquisa({ ...novaPesquisa, nomeCiclo: e.target.value })}
            required
          />
          <input
            type="number"
            title="ID da versao de formulario (1 = modelo NR-1 seedado)"
            value={novaPesquisa.formularioVersaoId}
            onChange={(e) => setNovaPesquisa({ ...novaPesquisa, formularioVersaoId: e.target.value })}
            required
          />
          <label>
            Prazo de resposta
            <select
              value={novaPesquisa.duracaoDias}
              onChange={(e) => setNovaPesquisa({ ...novaPesquisa, duracaoDias: e.target.value })}
            >
              {OPCOES_DURACAO.map((o) => (
                <option key={o.valor} value={o.valor}>{o.label}</option>
              ))}
            </select>
          </label>
          <label className="checkbox-label">
            <input
              type="checkbox"
              checked={novaPesquisa.permiteRespostaAnonima}
              onChange={(e) => setNovaPesquisa({ ...novaPesquisa, permiteRespostaAnonima: e.target.checked })}
            />
            Permite anônimo
          </label>
          <button type="submit">Disparar pesquisa</button>
        </form>
        <p className="muted">
          ID da versão de formulário 1 = modelo NR-1 pré-carregado (ver <code>Modelo_Questionario_NR1.xlsx</code>).
        </p>
      </section>
    </div>
  );
}
