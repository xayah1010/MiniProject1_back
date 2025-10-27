// 토큰 관리 & 공통 fetch 래퍼
export function getToken() {
  return localStorage.getItem('token'); // "Bearer xxx"
}

export function setToken(bearer) {
  localStorage.setItem('token', bearer);
}

export function clearToken() { localStorage.removeItem('token'); }

export function authHeader() {
  const t = getToken();
  return t ? { 'Authorization': t } : {};
}

export async function apiFetch(url, options = {}) {
  const opts = {
    ...options,
    headers: { 'Content-Type': 'application/json', ...(options.headers||{}), ...authHeader() }
  };
  const res = await fetch(url, opts);
  if (!res.ok) {
    let msg = `HTTP ${res.status}`;
    try { const j = await res.json(); if (j?.message) msg += ` - ${j.message}`; } catch(_){}
    throw new Error(msg);
  }
  const ct = res.headers.get('content-type') || '';
  return ct.includes('application/json') ? res.json() : res.text();
}
