import { BarChart, Bar, XAxis, YAxis, Tooltip, Cell, ResponsiveContainer, CartesianGrid, LabelList } from 'recharts';

/**
 * Gráfico de barras horizontais (Recharts) — usado para comparar valores
 * entre várias categorias (ex.: risco médio por departamento), onde barras
 * lado a lado são muito mais legíveis que fatias de pizza.
 * itens: [{ label, valor, cor }]
 * max: valor máximo do eixo (opcional, ex: 4 para escala de risco 1-4)
 */
function formatarValor(v) {
  return Number.isInteger(v) ? String(v) : v.toFixed(2);
}

function TooltipCustom({ active, payload }) {
  if (!active || !payload || !payload.length) return null;
  const item = payload[0];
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
      <strong>{item.payload.label}</strong>: {formatarValor(item.value)}
    </div>
  );
}

export default function GraficoBarras({ titulo, itens, max }) {
  if (!itens || itens.length === 0) {
    return (
      <div className="grafico-bloco">
        {titulo && <h3 className="grafico-titulo">{titulo}</h3>}
        <p className="grafico-vazio">Sem dados ainda.</p>
      </div>
    );
  }

  const altura = Math.max(itens.length * 38, 60);

  return (
    <div className="grafico-bloco">
      {titulo && <h3 className="grafico-titulo">{titulo}</h3>}
      <div style={{ width: '100%', height: altura }}>
        <ResponsiveContainer width="100%" height="100%">
          <BarChart data={itens} layout="vertical" margin={{ top: 4, right: 36, bottom: 4, left: 0 }}>
            <CartesianGrid horizontal={false} stroke="#eef0f6" />
            <XAxis type="number" domain={[0, max || 'auto']} tick={{ fontSize: 12, fill: '#9297a8' }} axisLine={false} tickLine={false} />
            <YAxis
              type="category"
              dataKey="label"
              width={150}
              tick={{ fontSize: 13, fill: '#1a1d29' }}
              axisLine={false}
              tickLine={false}
            />
            <Tooltip content={<TooltipCustom />} cursor={{ fill: 'rgba(79,70,229,0.06)' }} />
            <Bar dataKey="valor" radius={[0, 6, 6, 0]} barSize={16} isAnimationActive animationDuration={500}>
              {itens.map((item, i) => (
                <Cell key={i} fill={item.cor || '#4f46e5'} />
              ))}
              <LabelList
                dataKey="valor"
                position="right"
                formatter={formatarValor}
                style={{ fontSize: 12, fontWeight: 600, fill: '#1a1d29' }}
              />
            </Bar>
          </BarChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}
