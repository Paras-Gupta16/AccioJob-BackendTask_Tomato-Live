const API = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '');

export async function api(path, { method = 'GET', token, body, headers = {} } = {}) {
  const response = await fetch(API + path, {
    method,
    headers: {
      ...(body ? { 'Content-Type': 'application/json' } : {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...headers,
    },
    body: body ? JSON.stringify(body) : undefined,
  });
  const text = await response.text();
  let data = text;
  try { data = text ? JSON.parse(text) : null; } catch {}
  if (!response.ok) {
    const message = typeof data === 'object' ? (data.message || data.error || JSON.stringify(data)) : data;
    throw new Error(message || `HTTP ${response.status}`);
  }
  return data;
}

export const apiBase = API;
