const loginForm = $('#loginForm');
const registerForm = $('#registerForm');
const errorEl = $('#authError');

function showTab(name) {
  const isLogin = name === 'login';
  loginForm.hidden = !isLogin;
  registerForm.hidden = isLogin;
  document.querySelectorAll('.tab').forEach((tab) => {
    tab.classList.toggle('active', tab.dataset.tab === name);
  });
  errorEl.textContent = '';
}

document.querySelectorAll('.tab').forEach((tab) => {
  tab.addEventListener('click', () => showTab(tab.dataset.tab));
});

async function submitAuth(form, url) {
  errorEl.textContent = '';
  const data = Object.fromEntries(new FormData(form));
  try {
    await request(url, { method: 'POST', body: JSON.stringify(data) });
    window.location.href = '/';
  } catch (error) {
    errorEl.textContent = error.message;
  }
}

loginForm.addEventListener('submit', (event) => {
  event.preventDefault();
  submitAuth(loginForm, '/api/auth/login');
});

registerForm.addEventListener('submit', (event) => {
  event.preventDefault();
  submitAuth(registerForm, '/api/auth/register');
});

// Already logged in? Go to the home page.
getCurrentUser().then((user) => {
  if (user) window.location.href = '/';
});
