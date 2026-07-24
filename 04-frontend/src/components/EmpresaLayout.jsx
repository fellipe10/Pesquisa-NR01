import { useEffect, useState } from 'react';
import { NavLink, Outlet, useParams } from 'react-router-dom';
import { api } from '../api/client';
import Carregando from './Carregando';

const ICONES = {
  dashboard: (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="3" width="7" height="9" rx="1.5" /><rect x="14" y="3" width="7" height="5" rx="1.5" />
      <rect x="14" y="12" width="7" height="9" rx="1.5" /><rect x="3" y="16" width="7" height="5" rx="1.5" />
    </svg>
  ),
  departamentos: (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M3 21V7l9-4 9 4v14" /><path d="M9 21V12h6v9" /><path d="M3 7l9 4 9-4" />
    </svg>
  ),
  colaboradores: (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="9" cy="8" r="3.2" /><path d="M2.5 20c0-3.6 2.9-6.2 6.5-6.2s6.5 2.6 6.5 6.2" />
      <circle cx="17.5" cy="8.5" r="2.4" /><path d="M15.8 13.9c2.9.4 4.9 2.7 4.9 6.1" />
    </svg>
  ),
  pesquisas: (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M9 3h6l1 3H8l1-3Z" /><rect x="4" y="6" width="16" height="15" rx="2" />
      <path d="M8 12h8M8 16h5" />
    </svg>
  ),
};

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
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <line x1="4" y1="7" x2="20" y2="7" />
            <line x1="4" y1="12" x2="20" y2="12" />
            <line x1="4" y1="17" x2="20" y2="17" />
          </svg>
        </button>
        <nav className="empresa-nav">
          <NavLink to="/empresas" className="empresa-nav-voltar" end>
            &larr; Empresas
          </NavLink>
          {menuAberto && (
            <div className="empresa-nav-header">
              <span className="empresa-avatar">
                {(empresa?.nomeFantasia || empresa?.razaoSocial || '?').slice(0, 1).toUpperCase()}
              </span>
              <div className="empresa-nav-titulo">{empresa ? empresa.nomeFantasia || empresa.razaoSocial : '...'}</div>
            </div>
          )}
          <NavLink to={`/empresas/${empresaId}`} end className={({ isActive }) => (isActive ? 'ativo' : '')}>
            {ICONES.dashboard} Dashboard
          </NavLink>
          <NavLink
            to={`/empresas/${empresaId}/departamentos`}
            className={({ isActive }) => (isActive ? 'ativo' : '')}
          >
            {ICONES.departamentos} Departamentos
          </NavLink>
          <NavLink
            to={`/empresas/${empresaId}/colaboradores`}
            className={({ isActive }) => (isActive ? 'ativo' : '')}
          >
            {ICONES.colaboradores} Colaboradores
          </NavLink>
          <NavLink
            to={`/empresas/${empresaId}/pesquisas`}
            className={({ isActive }) => (isActive ? 'ativo' : '')}
          >
            {ICONES.pesquisas} Pesquisas
          </NavLink>
        </nav>
      </aside>

      <div className="empresa-conteudo">
        {erro && <div className="error-msg">{erro}</div>}
        {carregando ? <Carregando texto="Carregando empresa..." /> : <Outlet context={contexto} />}
      </div>
    </div>
  );
}
