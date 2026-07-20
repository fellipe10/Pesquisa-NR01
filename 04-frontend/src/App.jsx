import { Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import Layout from './components/Layout';
import EmpresaLayout from './components/EmpresaLayout';
import LoginPage from './pages/LoginPage';
import EmpresasPage from './pages/EmpresasPage';
import EmpresaDashboardPage from './pages/EmpresaDashboardPage';
import DepartamentosPage from './pages/DepartamentosPage';
import ColaboradoresPage from './pages/ColaboradoresPage';
import PesquisasPage from './pages/PesquisasPage';
import PesquisaDashboardPage from './pages/PesquisaDashboardPage';
import DetalhesPorPerguntaPage from './pages/DetalhesPorPerguntaPage';
import RespostaPublicaPage from './pages/RespostaPublicaPage';
import UsuariosPage from './pages/UsuariosPage';

export default function App() {
  return (
    <AuthProvider>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/publico/pesquisas/:linkToken" element={<RespostaPublicaPage />} />

        <Route
          element={
            <ProtectedRoute>
              <Layout />
            </ProtectedRoute>
          }
        >
          <Route path="/empresas" element={<EmpresasPage />} />
          <Route path="/usuarios" element={<UsuariosPage />} />

          <Route path="/empresas/:empresaId" element={<EmpresaLayout />}>
            <Route index element={<EmpresaDashboardPage />} />
            <Route path="departamentos" element={<DepartamentosPage />} />
            <Route path="colaboradores" element={<ColaboradoresPage />} />
            <Route path="pesquisas" element={<PesquisasPage />} />
          </Route>

          <Route path="/pesquisas/:pesquisaId/dashboard" element={<PesquisaDashboardPage />} />
          <Route path="/pesquisas/:pesquisaId/detalhes-por-pergunta" element={<DetalhesPorPerguntaPage />} />
        </Route>

        <Route path="/" element={<Navigate to="/empresas" replace />} />
        <Route path="*" element={<Navigate to="/empresas" replace />} />
      </Routes>
    </AuthProvider>
  );
}
