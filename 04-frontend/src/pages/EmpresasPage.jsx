import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api/client';
import { useAuth } from '../context/AuthContext';
import Carregando from '../components/Carregando';

export default function EmpresasPage() {
  const { isConsultor, usuario } = useAuth();
  const [empresas, setEmpresas] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState(null);
  const [novo, setNovo] = useState({ razaoSocial: '', nomeFantasia: '', cnpj: '', quantidadeColaboradores: '' });
  const [salvando, setSalvando] = useState(false);

  async function carregar() {
    setCarregando(true);
    try {
      if (isConsultor) {
        const lista = await api.get('/api/empresas');
        setEmpresas(lista);
      } else if (usuario?.empresaId) {
        const empresa = await api.get(`/api/empresas/${usuario.empresaId}`);
        setEmpresas([empresa]);
      }
    } catch (err) {
      setErro(err.message);
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => {
    carregar();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  async function handleCriar(e) {
    e.preventDefault();
    setSalvando(true);
    setErro(null);
    try {
      await api.post('/api/empresas', {
        ...novo,
        quantidadeColaboradores: novo.quantidadeColaboradores ? Number(novo.quantidadeColaboradores) : null,
      });
      setNovo({ razaoSocial: '', nomeFantasia: '', cnpj: '', quantidadeColaboradores: '' });
      await carregar();
    } catch (err) {
      setErro(err.message);
    } finally {
      setSalvando(false);
    }
  }

  return (
    <div>
      <h1>Empresas clientes</h1>

      {isConsultor && (
        <form className="card inline-form" onSubmit={handleCriar}>
          <h2>Nova empresa</h2>
          <div className="form-row">
            <label>
              Razão social
              <input
                value={novo.razaoSocial}
                onChange={(e) => setNovo({ ...novo, razaoSocial: e.target.value })}
                required
              />
            </label>
            <label>
              Nome fantasia
              <input
                value={novo.nomeFantasia}
                onChange={(e) => setNovo({ ...novo, nomeFantasia: e.target.value })}
              />
            </label>
            <label>
              CNPJ (14 dígitos)
              <input
                value={novo.cnpj}
                onChange={(e) => setNovo({ ...novo, cnpj: e.target.value })}
                pattern="\d{14}"
                required
              />
            </label>
            <label>
              Quantidade de colaboradores (opcional)
              <input
                type="number"
                min="0"
                value={novo.quantidadeColaboradores}
                onChange={(e) => setNovo({ ...novo, quantidadeColaboradores: e.target.value })}
              />
            </label>
            <button type="submit" disabled={salvando}>
              {salvando ? 'Salvando...' : 'Cadastrar'}
            </button>
          </div>
        </form>
      )}

      {erro && <div className="error-msg">{erro}</div>}
      {carregando ? (
        <Carregando texto="Carregando empresas..." />
      ) : (
        <table className="data-table">
          <thead>
            <tr>
              <th>Razão social</th>
              <th>Nome fantasia</th>
              <th>CNPJ</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {empresas.map((empresa) => (
              <tr key={empresa.id}>
                <td>{empresa.razaoSocial}</td>
                <td>{empresa.nomeFantasia}</td>
                <td>{empresa.cnpj}</td>
                <td>
                  <Link to={`/empresas/${empresa.id}`}>Ver detalhes</Link>
                </td>
              </tr>
            ))}
            {empresas.length === 0 && (
              <tr>
                <td colSpan={4} className="muted">Nenhuma empresa cadastrada ainda.</td>
              </tr>
            )}
          </tbody>
        </table>
      )}
    </div>
  );
}
