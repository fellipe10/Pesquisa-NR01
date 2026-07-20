import { useState } from 'react';
import { useOutletContext } from 'react-router-dom';
import { api } from '../api/client';

export default function DepartamentosPage() {
  const { departamentos, empresaId, recarregar } = useOutletContext();
  const [novoDepartamento, setNovoDepartamento] = useState('');
  const [erro, setErro] = useState(null);

  async function criarDepartamento(e) {
    e.preventDefault();
    setErro(null);
    try {
      await api.post('/api/departamentos', { empresaId: Number(empresaId), nome: novoDepartamento });
      setNovoDepartamento('');
      await recarregar();
    } catch (err) {
      setErro(err.message);
    }
  }

  return (
    <div>
      <h1>Departamentos</h1>
      {erro && <div className="error-msg">{erro}</div>}
      <section className="card">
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
    </div>
  );
}
