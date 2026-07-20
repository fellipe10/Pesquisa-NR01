import { useEffect, useState } from 'react';
import { NavLink, Outlet, useParams } from 'react-router-dom';
import { api } from '../api/client';

/**
 * Layout com menu lateral (sanduiche) para as telas de uma empresa
 * especifica: Dashboard, Departamentos, Colaboradores, Pesquisas.
 * Busca os dados uma vez aqui e repassa via Outlet context, para as
 * paginas filhas nao duplicarem as chamadas de API.
 */
export default function EmpresaLayout() {
  const { empresaId } = useParams();
  const [menuAberto, setMenuAberto] = useState(true);

  const [empresa, setEmpresa] = useState(null);
  const [departamentos, setDepartamentos] = useState([]);
  const [colaboradores, setColaboradores] = useState([]);
  const [pesquisas, setPesquisas] = useState([]);
  const [erro, setErro] = useState(null);
  const [carregando, setCarregando] = useState(true);

  async function recarregar() {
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
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => {
    setCarregando(true);
    recarregar();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [empresaId]);

  const contexto = { empresa, departamentos, colaboradores, pesquisas, empresaId, erro, recarregar };

  return (
    <div className={`empresa-shell ${menuAberto ? '' : 'menu-fechado'}`}>
      <aside className="empresa-sidebar">
        <button
          type="button"
          className="hamburguer-btn"
          onClick={() => setMenuAberto((v) => !v)}
          aria-label="Abrir/fechar menu"
          title="Abrir/fechar menu"
        >
          ☰
        </button>
        <nav className="empresa-nav">
          <NavLink to="/empresas" className="empresa-nav-voltar" end>
            &larr; Empresas
          </NavLink>
          <div className="empresa-nav-titulo">{empresa ? empresa.nomeFantasia || empresa.razaoSocial : '...'}</div>
          <NavLink to={`/empresas/${empresaId}`} end className={({ isActive }) => (isActive ? 'ativo' : '')}>
            Dashboard
          </NavLink>
          <NavLink
            to={`/empresas/${empresaId}/departamentos`}
            className={({ isActive }) => (isActive ? 'ativo' : '')}
          >
            Departamentos
          </NavLink>
          <NavLink
            to={`/empresas/${empresaId}/colaboradores`}
            className={({ isActive }) => (isActive ? 'ativo' : '')}
          >
            Colaboradores
          </NavLink>
          <NavLink
            to={`/empresas/${empresaId}/pesquisas`}
            className={({ isActive }) => (isActive ? 'ativo' : '')}
          >
            Pesquisas
          </NavLink>
        </nav>
      </aside>

      <div className="empresa-conteudo">
        {erro && <div className="error-msg">{erro}</div>}
        {carregando ? <p>Carregando...</p> : <Outlet context={contexto} />}
      </div>
    </div>
  );
}
