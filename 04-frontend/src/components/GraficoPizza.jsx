import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer } from 'recharts';

/**
 * Gráfico de pizza usando Recharts (antes era conic-gradient em CSS puro).
 * Mantém a mesma API de props do componente anterior para não exigir
 * mudança nas páginas que já o usam:
 *   fatias: [{ label, valor, cor }]
 *   layout: 'horizontal' (pizza ao lado da legenda, padrão) ou 'vertical'
 *   (pizza em cima, legenda embaixo ocupando a largura toda - melhor quando
 *   os labels são longos, ex: texto completo de uma pergunta).
 */
function formatarValor(v) {
  return Number.isInteger(v) ? String(v) : v.toFixed(2);
}

function TooltipCustom({ active, payload, total }) {
  if (!active || !payload || !payload.length) return null;
  const item = payload[0];
  const valor = item.value;
  const pct = total > 0 ? ((valor / total) * 100).toFixed(1) : '0';
  return (
    <div
      style={{
        background: '#1a1d29',
        color: '#fff',
        padding: '6px 10px',
        borderRadius: 8,
        fontSize: 13,
        boxShadow: '0 4px 12px rgba(0,0,0,0.2)',
      }}
    >
      <strong>{item.name}</strong>: {formatarValor(valor)} ({pct}%)
    </div>
  );
}

export default function GraficoPizza({ titulo, fatias, layout = 'horizontal' }) {
  const total = fatias.reduce((soma, f) => soma + f.valor, 0);
  const tamanho = layout === 'vertical' ? 220 : 150;

  return (
    <div className="grafico-bloco">
      {titulo && <h3 className="grafico-titulo">{titulo}</h3>}
      <div className={layout === 'vertical' ? 'grafico-corpo grafico-corpo-vertical' : 'grafico-corpo'}>
        {total > 0 ? (
          <div className="grafico-pizza-svg" style={{ width: tamanho, height: tamanho }}>
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={fatias}
                  dataKey="valor"
                  nameKey="label"
                  cx="50%"
                  cy="50%"
                  innerRadius={layout === 'vertical' ? '55%' : '50%'}
                  outerRadius="100%"
                  paddingAngle={fatias.length > 1 ? 2 : 0}
                  isAnimationActive
                  animationDuration={500}
                >
                  {fatias.map((f, i) => (
                    <Cell key={i} fill={f.cor} stroke="#fff" strokeWidth={1} />
                  ))}
                </Pie>
                <Tooltip content={<TooltipCustom total={total} />} />
              </PieChart>
            </ResponsiveContainer>
          </div>
        ) : (
          <div className="grafico-pizza-svg" style={{ width: tamanho, height: tamanho, borderRadius: '50%', background: '#e5e7ef' }} />
        )}
        <ul className="grafico-legenda-custom">
          {fatias.map((f) => (
            <li key={f.label}>
              <span className="dot" style={{ background: f.cor }} />
              <span>
                {f.label}: <strong>{formatarValor(f.valor)}</strong>
                {total > 0 ? ` (${((f.valor / total) * 100).toFixed(2)}%)` : ''}
              </span>
            </li>
          ))}
          {total === 0 && <li className="grafico-vazio">Sem dados ainda.</li>}
        </ul>
      </div>
    </div>
  );
}
