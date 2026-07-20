import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api/client';

export default function EmpresaDetalhePage() {
  const { empresaId } = useParams();
  const [empresa, setEmpresa] = useState(null);
  const [departamentos, setDepartamentos] = useState([]);
  const [colaboradores, setColaboradores] = useState([]);
  const [pesquisas, setPesquisas] = useState([]);
  const [erro, setErro] = useState(null);

  const [novoDepartamento, setNovoDepartamento] = useState('');
  const [novoColaborador, setNovoColaborador] = useState({ nome: '', email: '', departamentoId: '' });
  const [novaPesquisa, setNovaPesquisa] = useState({
    nomeCiclo: '',
    formularioVersaoId: '1',
    permiteRespostaAnonima: true,
  });

  async function carregarTudo() {
    setErro(null);
    try {
      const [empresaData, deps, cols, pesqs] = await Promise.all([
        api.get(`/api/empresas/${empresaId}`),
        api.get(`/api/departamentos?empresaId=${empresaId}`),
        api.get(`/api/colaboradores?empresaId=${empresaId}`),
        api.get(`/api/pesquisas?empresaId=${empresaId}`),
      ]);
      setEmpresa(empresaData);
      setDepartamentos(deps);
      setColaboradores(cols);
      setPesquisas(pesqs);
    } catch (err) {
      setErro(err.message);
    }
  }

  useEffect(() => {
    carregarTudo();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [empresaId]);

  async function criarDepartamento(e) {
    e.preventDefault();
    try {
      await api.post('/api/departamentos', { empresaId: Number(empresaId), nome: novoDepartamento });
      setNovoDepartamento('');
      await carregarTudo();
    } catch (err) {
      setErro(err.message);
    }
  }

  async function criarColaborador(e) {
    e.preventDefault();
    try {
      await api.post('/api/colaboradores', {
        empresaId: Number(empresaId),
        nome: novoColaborador.nome,
        email: novoColaborador.email || null,
        departamentoId: novoColaborador.departamentoId ? Number(novoColaborador.departamentoId) : null,
      });
      setNovoColaborador({ nome: '', email: '', departamentoId: '' });
      await carregarTudo();
    } catch (err) {
      setErro(err.message);
    }
  }

  async function dispararPesquisa(e) {
    e.preventDefault();
    try {
      await api.post('/api/pesquisas', {
        empresaId: Number(empresaId),
        formularioVersaoId: Number(novaPesquisa.formularioVersaoId),
        nomeCiclo: novaPesquisa.nomeCiclo,
        permiteRespostaAnonima: novaPesquisa.permiteRespostaAnonima,
      });
      setNovaPesquisa({ nomeCiclo: '', formularioVersaoId: '1', permiteRespostaAnonima: true });
      await carregarTudo();
    } catch (err) {
      setErro(err.message);
    }
  }

  if (!empresa) return <p>Carregando...</p>;

  return (
    <div>
      <p><Link to="/empresas">&larr; Voltar</Link></p>
      <h1>{empresa.razaoSocial}</h1>
      <p className="muted">CNPJ {empresa.cnpj}</p>
      {erro && <div className="error-msg">{erro}</div>}

      <section className="card">
        <h2>Departamentos</h2>
        <ul className="simple-list">
          {departamentos.map((d) => (
            <li key={d.id}>{d.nome}</li>
          ))}
          {departamentos.length === 0 && <li className="muted">Nenhum departamento ainda.</li>}
        </ul>
        <form className="form-row" onSubmit={criarDepartamento}>
          <input
            placeholder="Nome do departamento"
            value={novoDepartamento}
            onChange={(e) => setNovoDepartamento(e.target.value)}
            required
          />
          <button type="submit">Adicionar</button>
        </form>
      </section>

      <section className="card">
        <h2>Colaboradores</h2>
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
        <h2>Pesquisas</h2>
        <table className="data-table">
          <thead>
            <tr><th>Ciclo</th><th>Status</th><th>Link público</th><th></th></tr>
          </thead>
          <tbody>
            {pesquisas.map((p) => (
              <tr key={p.id}>
                <td>{p.nomeCiclo}</td>
                <td>{p.status}</td>
                <td><code className="link-token">{p.linkPublico}</code></td>
                <td><Link to={`/pesquisas/${p.id}/dashboard`}>Dashboard</Link></td>
              </tr>
            ))}
            {pesquisas.length === 0 && (
              <tr><td colSpan={4} className="muted">Nenhuma pesquisa disparada ainda.</td></tr>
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
