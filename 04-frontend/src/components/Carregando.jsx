/** Estado de carregamento padrão (spinner + texto), para não repetir
 * "Carregando..." como texto puro em cada página. */
export default function Carregando({ texto = 'Carregando...' }) {
  return (
    <div className="estado-carregando">
      <span className="spinner" />
      <span>{texto}</span>
    </div>
  );
}
