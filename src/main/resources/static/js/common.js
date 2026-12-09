const $ = (selector) => document.querySelector(selector);

// Escape text before putting it into HTML (prevents HTML injection)
function esc(value) {
  const map = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' };
  return String(value ?? '').replace(/[&<>"']/g, (ch) => map[ch]);
}

function formatDate(iso) {
  if (!iso) return '';
  return new Date(iso).toLocaleDateString('en-IN', {
    day: 'numeric', month: 'short', year: 'numeric'
  });
}

function toast(message, isError = false) {
  const el = $('#toast');
  if (!el) return;
  el.textContent = message;
  el.className = 'toast show' + (isError ? ' error' : '');
  clearTimeout(toast.timer);
  toast.timer = setTimeout(() => (el.className = 'toast'), 3000);
}

// Small wrapper around fetch that throws a readable error message.
// Cookies (the login session) are sent automatically on the same origin.
async function request(url, options = {}) {
  const response = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...options
  });

  if (!response.ok) {
    let message = 'Something went wrong. Please try again.';
    try {
      const data = await response.json();
      if (data.message) message = data.message;
    } catch (e) { /* response had no JSON body */ }
    throw new Error(message);
  }
  return response.status === 204 ? null : response.json();
}

// Returns the logged-in user, or null when nobody is logged in
async function getCurrentUser() {
  try {
    return await request('/api/auth/me');
  } catch (e) {
    return null;
  }
}

// Fills the top-right of the navbar depending on who is logged in
function renderNav(user) {
  const nav = $('#navRight');
  if (!nav) return;

  if (!user) {
    nav.innerHTML = '<a class="btn btn-outline" href="login.html">Login / Sign up</a>';
    return;
  }

  const isRecruiter = user.role === 'RECRUITER';
  const mainButton = isRecruiter
    ? '<button class="btn btn-light" id="postJobBtn">+ Post a Job</button>'
    : '<a class="btn btn-light" href="my-applications.html">My Applications</a>';

  nav.innerHTML = `
    <span class="hello">Hi, ${esc(user.name.split(' ')[0])}
      <small>${isRecruiter ? 'Recruiter' : 'Candidate'}</small></span>
    ${mainButton}
    <button class="btn btn-outline" id="logoutBtn">Logout</button>
  `;

  $('#logoutBtn').addEventListener('click', async () => {
    try {
      await request('/api/auth/logout', { method: 'POST' });
    } finally {
      window.location.href = '/';
    }
  });
}
