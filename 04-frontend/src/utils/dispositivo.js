// Gera (e persiste) um identificador aleatorio por navegador, usado como
// "fingerprint" simples para reduzir respostas duplicadas/automatizadas no
// formulario publico (escopo 5.4). Nao e a prova de um usuario tecnico
// (limpar o localStorage ou abrir em outro navegador contorna), mas cobre
// o caso comum de clique duplo, F5 ou reabrir a mesma aba sem querer.
const CHAVE = 'rh_analytics_dispositivo';

export function getDispositivoHash() {
  let valor = localStorage.getItem(CHAVE);
  if (!valor) {
    valor = crypto.randomUUID();
    localStorage.setItem(CHAVE, valor);
  }
  return valor;
}
