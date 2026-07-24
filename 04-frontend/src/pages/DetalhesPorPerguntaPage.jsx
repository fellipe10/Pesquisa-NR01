import { Link, useParams } from 'react-router-dom';
import RespostasPorPergunta from '../components/RespostasPorPergunta';

/**
 * Pagina propria (nao mais uma secao dentro do dashboard da pesquisa - a
 * pedido do Fellipe, pra nao deixar aquela pagina longa demais) com a
 * distribuicao literal das respostas por pergunta, estilo Google Forms.
 */
export default function DetalhesPorPerguntaPage() {
  const { pesquisaId } = useParams();

  return (
    <div>
      <p><Link to={`/pesquisas/${pesquisaId}/dashboard`} className="link-voltar">&larr; Voltar ao dashboard</Link></p>
      <h1>Detalhes por pergunta</h1>
      <RespostasPorPergunta pesquisaId={pesquisaId} />
    </div>
  );
}
