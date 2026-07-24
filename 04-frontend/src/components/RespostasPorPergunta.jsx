import { useEffect, useMemo, useState } from 'react';
import { api } from '../api/client';
import GraficoPizza from './GraficoPizza';
import Carregando from './Carregando';

// Paleta por opcao de resposta (nao por nivel de risco - aqui a cor identifica
// a opcao literal, tipo "Nunca"/"Raramente"/"As vezes"/"Sempre", igual ao
// Google Forms). Indexada pela ordem da opcao; repete se houver mais opcoes
// que cores (nenhuma pergunta do questionario tem mais que 4-5 hoje).
const PALETA_OPCOES = ['#1a73e8', '#d93025', '#f9ab00', '#1e8e3e', '#8430ce', '#12b5cb', '#795548'];

// Cada filtro combina campo de segmentacao (chave/rotulo vindos de
// RespostaDetalheResponse) com o rotulo mostrado no dropdown.
const FILTROS_SEGMENTACAO = [
  { chave: 'departamentoId', rotuloChave: 'departamentoNome', label: 'Departamento' },
  { chave: 'unidadeCodigo', rotuloChave: 'unidadeDescricao', label: 'Unidade' },
  { chave: 'gheCodigo', rotuloChave: 'gheDescricao', label: 'GHE' },
  { chave: 'grupoOcupacionalId', rotuloChave: 'grupoOcupacionalDescricao', label: 'Grupo ocupacional' },
  { chave: 'sexoId', rotuloChave: 'sexoDescricao', label: 'Sexo' },
  { chave: 'faixaEtariaId', rotuloChave: 'faixaEtariaDescricao', label: 'Faixa etária' },
  { chave: 'tempoEmpresaId', rotuloChave: 'tempoEmpresaDescricao', label: 'Tempo de empresa' },
];

function contagem(n) {
  return `${n} resposta${n === 1 ? '' : 's'}`;
}

function PerguntaDetalhe({ pergunta, numero, respostas }) {
  const dessaPergunta = useMemo(
    () => respostas.filter((r) => r.perguntaId === pergunta.id),
    [respostas, pergunta.id]
  );

  if (pergunta.tipo === 'TEXTO_ABERTO') {
    const textos = dessaPergunta.map((r) => r.textoLivre).filter((t) => t && t.trim());
    return (
      <div className="pergunta-detalhe">
        <h4>{numero}. {pergunta.texto}</h4>
        <p className="muted">{contagem(textos.length)}</p>
        {textos.length === 0 ? (
          <p className="muted">Sem respostas para esse filtro.</p>
        ) : (
          <ul className="lista-texto-livre">
            {textos.map((texto, indice) => (
              <li key={indice}>{texto}</li>
            ))}
          </ul>
        )}
      </div>
    );
  }

  // Mostra todas as opcoes da pergunta, mesmo as com 0 respostas - igual ao
  // resumo nativo do Google Forms, para nao "sumir" com a opcao no filtro.
  const fatias = pergunta.opcoes.map((opcao, indice) => ({
    label: opcao.texto,
    valor: dessaPergunta.filter((r) => r.opcaoRespostaId === opcao.id).length,
    cor: PALETA_OPCOES[indice % PALETA_OPCOES.length],
  }));

  return (
    <div className="pergunta-detalhe">
      <h4>{numero}. {pergunta.texto}</h4>
      <p className="muted">{contagem(dessaPergunta.length)}</p>
      <GraficoPizza fatias={fatias} layout="vertical" />
    </div>
  );
}

export default function RespostasPorPergunta({ pesquisaId }) {
  const [dados, setDados] = useState(null);
  const [erro, setErro] = useState(null);
  const [filtros, setFiltros] = useState({});

  useEffect(() => {
    api
      .get(`/api/pesquisas/${pesquisaId}/dashboard/respostas-detalhadas`)
      .then(setDados)
      .catch((err) => setErro(err.message));
  }, [pesquisaId]);

  // Opcoes de cada dropdown, extraidas das proprias respostas (so aparecem
  // valores que de fato existem nessa pesquisa).
  const opcoesFiltro = useMemo(() => {
    if (!dados) return {};
    const mapa = {};
    for (const campo of FILTROS_SEGMENTACAO) {
      const vistos = new Map();
      for (const r of dados.respostas) {
        const chave = r[campo.chave];
        const rotulo = r[campo.rotuloChave];
        if (chave != null && rotulo != null) {
          vistos.set(String(chave), rotulo);
        }
      }
      mapa[campo.chave] = [...vistos.entries()].sort((a, b) => a[1].localeCompare(b[1], 'pt-BR'));
    }
    return mapa;
  }, [dados]);

  // Filtros combinaveis (AND entre todos os campos preenchidos).
  const respostasFiltradas = useMemo(() => {
    if (!dados) return [];
    return dados.respostas.filter((r) =>
      FILTROS_SEGMENTACAO.every((campo) => {
        const valorFiltro = filtros[campo.chave];
        return !valorFiltro || String(r[campo.chave]) === valorFiltro;
      })
    );
  }, [dados, filtros]);

  function atualizarFiltro(chave, valor) {
    setFiltros((atual) => ({ ...atual, [chave]: valor }));
  }

  const filtrosAtivos = Object.values(filtros).some(Boolean);

  // Numeracao sequencial (1, 2, 3...) das perguntas na ordem em que aparecem
  // na tela (blocos > perguntas, ja ordenados pelo backend).
  const numerosPorPergunta = useMemo(() => {
    if (!dados) return {};
    const mapa = {};
    let contador = 0;
    for (const bloco of dados.estrutura) {
      for (const pergunta of bloco.perguntas) {
        contador += 1;
        mapa[pergunta.id] = contador;
      }
    }
    return mapa;
  }, [dados]);

  if (erro) return <p className="error-msg">{erro}</p>;
  if (!dados) return <Carregando texto="Carregando detalhes por pergunta..." />;

  return (
    <section className="card" id="detalhes-por-pergunta">
      {filtrosAtivos && (
        <div className="acoes-filtros">
          <button type="button" className="btn-secundario" onClick={() => setFiltros({})}>
            Limpar filtros
          </button>
        </div>
      )}

      <div className="filtros-pergunta filtros-segmentacao">
        {FILTROS_SEGMENTACAO.map((campo) => (
          <label key={campo.chave} className="filtro-departamento">
            {campo.label}
            <select value={filtros[campo.chave] || ''} onChange={(e) => atualizarFiltro(campo.chave, e.target.value)}>
              <option value="">Todos</option>
              {(opcoesFiltro[campo.chave] || []).map(([valor, rotulo]) => (
                <option key={valor} value={valor}>{rotulo}</option>
              ))}
            </select>
          </label>
        ))}
      </div>

      {dados.estrutura.map((bloco) => (
        <div key={bloco.id} className="detalhe-bloco">
          <h3>{bloco.nome}</h3>
          {bloco.perguntas.map((pergunta) => (
            <PerguntaDetalhe
              key={pergunta.id}
              pergunta={pergunta}
              numero={numerosPorPergunta[pergunta.id]}
              respostas={respostasFiltradas}
            />
          ))}
        </div>
      ))}
    </section>
  );
}
