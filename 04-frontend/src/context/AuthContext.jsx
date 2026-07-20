import { createContext, useContext, useState, useCallback } from 'react';
import { api } from '../api/client';

const AuthContext = createContext(null);

const STORAGE_KEY = 'rh_analytics_token';
const USER_KEY = 'rh_analytics_user';

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(() => {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
  });

  const login = useCallback(async (email, senha) => {
    const resposta = await api.post('/api/auth/login', { email, senha }, { auth: false });
    localStorage.setItem(STORAGE_KEY, resposta.token);
    const dadosUsuario = { email: resposta.email, papel: resposta.papel, empresaId: resposta.empresaId };
    localStorage.setItem(USER_KEY, JSON.stringify(dadosUsuario));
    setUsuario(dadosUsuario);
    return dadosUsuario;
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem(STORAGE_KEY);
    localStorage.removeItem(USER_KEY);
    setUsuario(null);
  }, []);

  const isConsultor = usuario?.papel === 'CONSULTOR';

  return (
    <AuthContext.Provider value={{ usuario, login, logout, isConsultor, autenticado: !!usuario }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth precisa estar dentro de um AuthProvider');
  return ctx;
}
