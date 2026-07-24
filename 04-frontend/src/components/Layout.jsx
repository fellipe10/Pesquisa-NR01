import { Link, Outlet } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Layout() {
  const { usuario, isConsultor, logout } = useAuth();

  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="app-header-nav">
          <Link to="/empresas" className="brand">
            <span className="brand-mark">RH</span>
            RH Analytics
          </Link>
          {isConsultor && <Link to="/usuarios" className="app-header-link">Usuários</Link>}
        </div>
        {usuario && (
          <div className="user-box">
            <span className="user-avatar">{usuario.email.slice(0, 1).toUpperCase()}</span>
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
