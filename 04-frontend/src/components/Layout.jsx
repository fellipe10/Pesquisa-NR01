import { Link, Outlet } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Layout() {
  const { usuario, isConsultor, logout } = useAuth();

  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="app-header-nav">
          <Link to="/empresas" className="brand">RH Analytics</Link>
          {isConsultor && <Link to="/usuarios" className="app-header-link">Usuários</Link>}
        </div>
        {usuario && (
          <div className="user-box">
            <span>{usuario.email} ({usuario.papel})</span>
            <button onClick={logout}>Sair</button>
          </div>
        )}
      </header>
      <main className="app-content">
        <Outlet />
      </main>
    </div>
  );
}
