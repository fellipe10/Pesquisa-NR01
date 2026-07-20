const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

function getToken() {
  return localStorage.getItem('rh_analytics_token');
}

async function request(path, { method = 'GET', body, auth = true } = {}) {
  const headers = { 'Content-Type': 'application/json' };
  if (auth) {
    const token = getToken();
    if (token) headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (response.status === 204) return null;

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;

  if (!response.ok) {
    const mensagem = data?.detalhes?.join(', ') || data?.erro || `Erro ${response.status}`;
    throw new Error(mensagem);
  }
  return data;
}

// Upload multipart (ex: importação de CSV) - não define Content-Type
// manualmente, pois o navegador precisa gerar o boundary do multipart
// sozinho ao ver que o body é um FormData.
async function upload(path, formData) {
  const headers = {};
  const token = getToken();
  if (token) headers.Authorization = `Bearer ${token}`;

  const response = await fetch(`${API_BASE_URL}${path}`, {
    method: 'POST',
    headers,
    body: formData,
  });

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;

  if (!response.ok) {
    const mensagem = data?.detalhes?.join(', ') || data?.erro || `Erro ${response.status}`;
    throw new Error(mensagem);
  }
  return data;
}

// Download de arquivo autenticado (ex: exportação CSV) - precisa do header
// Authorization, então não dá pra usar um <a href> comum; baixa como blob e
// dispara o download via um link temporário.
async function download(path, nomeArquivoPadrao) {
  const headers = {};
  const token = getToken();
  if (token) headers.Authorization = `Bearer ${token}`;

  const response = await fetch(`${API_BASE_URL}${path}`, { headers });

  if (!response.ok) {
    const text = await response.text();
    const data = text ? JSON.parse(text) : null;
    const mensagem = data?.detalhes?.join(', ') || data?.erro || `Erro ${response.status}`;
    throw new Error(mensagem);
  }

  const blob = await response.blob();
  const disposicao = response.headers.get('Content-Disposition') || '';
  const match = disposicao.match(/filename="?([^"]+)"?/);
  const nomeArquivo = match ? match[1] : nomeArquivoPadrao;

  const url = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = nomeArquivo;
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
}

export const api = {
  get: (path, opts) => request(path, { ...opts, method: 'GET' }),
  post: (path, body, opts) => request(path, { ...opts, method: 'POST', body }),
  put: (path, body, opts) => request(path, { ...opts, method: 'PUT', body }),
  delete: (path, opts) => request(path, { ...opts, method: 'DELETE' }),
  upload,
  download,
};

export { API_BASE_URL };
