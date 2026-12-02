const BASE = import.meta.env.VITE_API_URL ?? '';

export async function api(path, { method = 'GET', body } = {}) {
  const token = localStorage.getItem('token');
  const res = await fetch(`${BASE}/api${path}`, {
    method,
    headers: { 'Content-Type': 'application/json', ...(token && { Authorization: `Bearer ${token}` }) },
    body: body ? JSON.stringify(body) : undefined,
  });
  if (res.status === 401 && !path.startsWith('/auth')) {
    localStorage.clear();
    window.location.href = '/login';
  }
  if (!res.ok) {
    let msg = 'Algo deu errado. Tente novamente.';
    try { msg = (await res.json()).message || msg; } catch { /* corpo vazio */ }
    throw new Error(msg);
  }
  return res.status === 204 ? null : res.json().catch(() => null);
}
