import { useRef, useState } from 'react';
import { useOutletContext } from 'react-router-dom';
import { api } from '../api/client';

export default function ColaboradoresPage() {
  const { colaboradores, departamentos, empresaId, recarregar } = useOutletContext();
  const [novoColaborador, setNovoColaborador] = useState({ nome: '', email: '', departamentoId: '' });
  const [erro, setErro] = useState(null);

  const arquivoRef = useRef(null);
  const [importando, setImportando] = useState(false);
  const [resumoImportacao, setResumoImportacao] = useState(null);

  async function criarColaborador(e) {
    e.preventDefault();
    setErro(null);
    try {
      await api.post('/api/colaboradores', {
        empresaId: Number(empresaId),
        nome: novoColaborador.nome,
        email: novoColaborador.email || null,
        departamentoId: novoColaborador.departamentoId ? Number(novoColaborador.departamentoId) : null,
      });
      setNovoColaborador({ nome: '', email: '', departamentoId: '' });
      await recarregar();
    } catch (err) {
      setErro(err.message);
    }
  }

  async function importarCsv(e) {
    e.preventDefault();
    setErro(null);
    setResumoImportacao(null);
    const arquivo = arquivoRef.current?.files?.[0];
    if (!arquivo) {
      setErro('Selecione um arquivo CSV antes de importar.');
      return;
    }
    setImportando(true);
    try {
      const formData = new FormData();
      formData.append('arquivo', arquivo);
      const resumo = await api.upload(`/api/colaboradores/importar?empresaId=${empresaId}`, formData);
      setResumoImportacao(resumo);
      arquivoRef.current.value = '';
      await recarregar();
    } catch (err) {
      setErro(err.message);
    } finally {
      setImportando(false);
    }
  }

  return (
    <div>
      <h1>Colaboradores</h1>
      {erro && <div className="error-msg">{erro}</div>}
      <section className="card">
        <table className="data-table">
          <thead>
            <tr><th>Nome</th><th>Email</th><th>Departamento</th></tr>
          </thead>
          <tbody>
            {colaboradores.map((c) => (
              <tr key={c.id}>
                <td>{c.nome}</td>
                <td>{c.email || '-'}</td>
                <td>{c.departamentoNome || '-'}</td>
              </tr>
            ))}
            {colaboradores.length === 0 && (
              <tr><td colSpan={3} className="muted">Nenhum colaborador ainda.</td></tr>
            )}
          </tbody>
        </table>
        <form className="form-row" onSubmit={criarColaborador}>
          <input
            placeholder="Nome"
            value={novoColaborador.nome}
            onChange={(e) => setNovoColaborador({ ...novoColaborador, nome: e.target.value })}
            required
          />
          <input
            placeholder="Email (opcional)"
            value={novoColaborador.email}
            onChange={(e) => setNovoColaborador({ ...novoColaborador, email: e.target.value })}
          />
          <select
            value={novoColaborador.departamentoId}
            onChange={(e) => setNovoColaborador({ ...novoColaborador, departamentoId: e.target.value })}
          >
            <option value="">Sem departamento</option>
            {departamentos.map((d) => (
              <option key={d.id} value={d.id}>{d.nome}</option>
            ))}
          </select>
          <button type="submit">Adicionar</button>
        </form>
      </section>

      <section className="card">
        <h2>Importar colaboradores em massa (CSV)</h2>
        <p className="muted">
          Arquivo CSV com cabeçalho na primeira linha. Coluna <code>nome</code> é obrigatória; as
          demais são opcionais: <code>email, departamento, unidade, ghe, grupo_ocupacional, tempo_empresa</code>.
          Departamento é criado automaticamente se ainda não existir. Unidade/GHE/grupo ocupacional/tempo
          de empresa precisam ter o mesmo texto usado no formulário (ex: &quot;Matriz&quot;, &quot;Administrativo
          (escritório)&quot;) — se não reconhecer, o colaborador ainda é importado, só fica sem aquele campo.
        </p>
        <form className="form-row" onSubmit={importarCsv}>
          <input type="file" accept=".csv,text/csv" ref={arquivoRef} />
          <button type="submit" disabled={importando}>
            {importando ? 'Importando...' : 'Importar CSV'}
          </button>
        </form>

        {resumoImportacao && (
          <div className="muted" style={{ marginTop: 12 }}>
            <p>
              {resumoImportacao.totalLinhas} linha(s) processada(s): <strong>{resumoImportacao.criados}</strong> criado(s),{' '}
              <strong>{resumoImportacao.pulados}</strong> pulado(s).
            </p>
            {resumoImportacao.avisos.length > 0 && (
              <ul className="simple-list">
                {resumoImportacao.avisos.map((aviso, i) => (
                  <li key={i}>{aviso}</li>
                ))}
              </ul>
            )}
          </div>
        )}
      </section>
    </div>
  );
}
