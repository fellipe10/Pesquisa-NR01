import { useEffect, useState } from 'react';
import { api } from '../api/client';
import { useAuth } from '../context/AuthContext';
import Carregando from '../components/Carregando';

const PAPEL_LABEL = {
  CONSULTOR: 'Consultor (acesso total)',
  ADMIN_EMPRESA: 'Admin da empresa cliente',
};

export default function UsuariosPage() {
  const { isConsultor } = useAuth();
  const [usuarios, setUsuarios] = useState([]);
  const [empresas, setEmpresas] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState(null);
  const [novo, setNovo] = useState({ nome: '', email: '', senha: '', papel: 'ADMIN_EMPRESA', empresaId: '' });
  const [salvando, setSalvando] = useState(false);
  const [trocandoSenhaId, setTrocandoSenhaId] = useState(null);
  const [novaSenha, setNovaSenha] = useState('');

  async function carregar() {
    setCarregando(true);
    try {
      const [listaUsuarios, listaEmpresas] = await Promise.all([
        api.get('/api/usuarios'),
        api.get('/api/empresas'),
      ]);
      setUsuarios(listaUsuarios);
      setEmpresas(listaEmpresas);
    } catch (err) {
      setErro(err.message);
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => {
    if (isConsultor) carregar();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [isConsultor]);

  async function handleCriar(e) {
    e.preventDefault();
    setErro(null);
    if (novo.senha.length < 8) {
      setErro('A senha deve ter pelo menos 8 caracteres.');
      return;
    }
    setSalvando(true);
    try {
      await api.post('/api/usuarios', {
        nome: novo.nome,
        email: novo.email,
        senha: novo.senha,
        papel: novo.papel,
        empresaId: novo.papel === 'ADMIN_EMPRESA' ? Number(novo.empresaId) : null,
      });
      setNovo({ nome: '', email: '', senha: '', papel: 'ADMIN_EMPRESA', empresaId: '' });
      await carregar();
    } catch (err) {
      setErro(err.message);
    } finally {
      setSalvando(false);
    }
  }

  async function handleDesativar(id) {
    setErro(null);
    try {
      await api.post(`/api/usuarios/${id}/desativar`);
      await carregar();
    } catch (err) {
      setErro(err.message);
    }
  }

  async function handleTrocarSenha(id) {
    setErro(null);
    if (novaSenha.length < 8) {
      setErro('A nova senha deve ter pelo menos 8 caracteres.');
      return;
    }
    try {
      await api.put(`/api/usuarios/${id}/senha`, { novaSenha });
      setTrocandoSenhaId(null);
      setNovaSenha('');
    } catch (err) {
      setErro(err.message);
    }
  }

  if (!isConsultor) {
    return (
      <div>
        <h1>Usuários</h1>
        <p className="muted">Somente o Consultor gerencia usuários com login.</p>
      </div>
    );
  }

  return (
    <div>
      <h1>Usuários</h1>
      <p className="muted">
        Contas com login no sistema (Consultor ou Admin de uma empresa cliente). O colaborador que
        responde à pesquisa não usa login — ver formulário público.
      </p>

      <form className="card inline-form" onSubmit={handleCriar}>
        <h2>Novo usuário</h2>
        <div className="form-row">
          <label>
            Nome
            <input value={novo.nome} onChange={(e) => setNovo({ ...novo, nome: e.target.value })} required />
          </label>
          <label>
            E-mail
            <input
              type="email"
              value={novo.email}
              onChange={(e) => setNovo({ ...novo, email: e.target.value })}
              required
            />
          </label>
          <label>
            Senha (mín. 8 caracteres)
            <input
              type="password"
              value={novo.senha}
              onChange={(e) => setNovo({ ...novo, senha: e.target.value })}
              required
            />
          </label>
          <label>
            Papel
            <select value={novo.papel} onChange={(e) => setNovo({ ...novo, papel: e.target.value })}>
              <option value="ADMIN_EMPRESA">Admin da empresa cliente</option>
              <option value="CONSULTOR">Consultor (acesso total)</option>
            </select>
          </label>
          {novo.papel === 'ADMIN_EMPRESA' && (
            <label>
              Empresa
              <select
                value={novo.empresaId}
                onChange={(e) => setNovo({ ...novo, empresaId: e.target.value })}
                required
              >
                <option value="">Selecione...</option>
                {empresas.map((emp) => (
                  <option key={emp.id} value={emp.id}>{emp.nomeFantasia || emp.razaoSocial}</option>
                ))}
              </select>
            </label>
          )}
          <button type="submit" disabled={salvando}>
            {salvando ? 'Salvando...' : 'Criar usuário'}
          </button>
        </div>
      </form>

      {erro && <div className="error-msg">{erro}</div>}

      {carregando ? (
        <Carregando texto="Carregando usuários..." />
      ) : (
        <table className="data-table">
          <thead>
            <tr>
              <th>Nome</th>
              <th>E-mail</th>
              <th>Papel</th>
              <th>Empresa</th>
              <th>Status</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {usuarios.map((u) => {
              const empresa = empresas.find((e) => e.id === u.empresaId);
              return (
                <tr key={u.id}>
                  <td>{u.nome}</td>
                  <td>{u.email}</td>
                  <td>{PAPEL_LABEL[u.papel] || u.papel}</td>
                  <td>{empresa ? (empresa.nomeFantasia || empresa.razaoSocial) : '—'}</td>
                  <td><span className={`badge ${u.ativo ? 'badge-ativa' : 'badge-encerrada'}`}>{u.ativo ? 'Ativo' : 'Inativo'}</span></td>
                  <td>
                    {trocandoSenhaId === u.id ? (
                      <span className="form-row">
                        <input
                          type="password"
                          placeholder="Nova senha"
                          value={novaSenha}
                          onChange={(e) => setNovaSenha(e.target.value)}
                        />
                        <button type="button" onClick={() => handleTrocarSenha(u.id)}>Salvar</button>
                        <button
                          type="button"
                          className="btn-secundario"
                          onClick={() => { setTrocandoSenhaId(null); setNovaSenha(''); }}
                        >
                          Cancelar
                        </button>
                      </span>
                    ) : (
                      <span className="form-row">
                        <button type="button" onClick={() => { setTrocandoSenhaId(u.id); setNovaSenha(''); }}>
                          Trocar senha
                        </button>
                        {u.ativo && (
                          <button type="button" className="btn-secundario" onClick={() => handleDesativar(u.id)}>
                            Desativar
                          </button>
                        )}
                      </span>
                    )}
                  </td>
                </tr>
              );
            })}
            {usuarios.length === 0 && (
              <tr>
                <td colSpan={6} className="muted">Nenhum usuário cadastrado ainda.</td>
              </tr>
            )}
          </tbody>
        </table>
      )}
    </div>
  );
}
