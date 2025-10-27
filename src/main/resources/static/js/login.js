import { setToken, apiFetch } from '/js/api.js';

const msg = (t) => document.getElementById('msg').textContent = t || '';

document.getElementById('loginForm').addEventListener('submit', async (e) => {
  e.preventDefault(); msg('');
  const email = document.getElementById('email').value.trim();
  const password = document.getElementById('password').value;
  try {
    const data = await apiFetch('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password })
    });
    // { token, tokenType }
    setToken(`${data.tokenType} ${data.token}`);
    location.href = '/html/diaries.html';
  } catch (err) {
    msg('로그인 실패: ' + err.message);
  }
});
