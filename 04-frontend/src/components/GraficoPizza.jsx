/**
 * Grafico de pizza simples via CSS conic-gradient (sem lib externa, mesmo
 * padrao "grafico em CSS puro" ja usado nas barras do dashboard).
 * fatias: [{ label, valor, cor }]
 * layout: 'horizontal' (pizza ao lado da legenda, padrao) ou 'vertical'
 * (pizza em cima, legenda embaixo ocupando a largura toda - melhor quando
 * os labels sao longos, ex: texto completo de uma pergunta).
 */
function formatarValor(v) {
  return Number.isInteger(v) ? String(v) : v.toFixed(2);
}

export default function GraficoPizza({ titulo, fatias, layout = 'horizontal' }) {
  const total = fatias.reduce((soma, f) => soma + f.valor, 0);

  let acumulado = 0;
  const paradas = fatias.map((f) => {
    const inicio = total > 0 ? (acumulado / total) * 360 : 0;
    acumulado += f.valor;
    const fim = total > 0 ? (acumulado / total) * 360 : 0;
    return `${f.cor} ${inicio}deg ${fim}deg`;
  });
  const background = total > 0 ? `conic-gradient(${paradas.join(', ')})` : '#e5e7eb';

  return (
    <div className="pizza-bloco">
      {titulo && <h3 className="pizza-titulo">{titulo}</h3>}
      <div className={layout === 'vertical' ? 'pizza-corpo pizza-corpo-vertical' : 'pizza-corpo'}>
        <div className="pizza-grafico" style={{ background }} />
        <ul className="pizza-legenda">
          {fatias.map((f) => (
            <li key={f.label}>
              <span className="pizza-dot" style={{ background: f.cor }} />
              <span>
                {f.label}: <strong>{formatarValor(f.valor)}</strong>
                {total > 0 ? ` (${((f.valor / total) * 100).toFixed(2)}%)` : ''}
              </span>
            </li>
          ))}
          {total === 0 && <li className="muted">Sem dados ainda.</li>}
        </ul>
      </div>
    </div>
  );
}
