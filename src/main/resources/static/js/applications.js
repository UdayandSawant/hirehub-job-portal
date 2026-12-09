const listEl = $('#applications');
const countEl = $('#count');

async function init() {
  const user = await getCurrentUser();

  // Only logged-in candidates belong on this page
  if (!user) {
    window.location.href = 'login.html';
    return;
  }
  if (user.role !== 'CANDIDATE') {
    window.location.href = '/';
    return;
  }
  renderNav(user);

  try {
    const applications = await request('/api/my-applications');
    render(applications);
  } catch (error) {
    toast(error.message, true);
  }
}

function render(applications) {
  countEl.textContent = applications.length === 1
    ? '1 application'
    : `${applications.length} applications`;

  if (applications.length === 0) {
    listEl.innerHTML = `
      <div class="empty">
        You haven't applied to any jobs yet.<br><br>
        <a class="btn btn-primary" href="/">Browse jobs</a>
      </div>`;
    return;
  }

  listEl.innerHTML = applications.map((a, index) => `
    <article class="card" style="animation-delay:${index * 60}ms">
      <div class="card-head">
        <div class="avatar">${esc(a.company.charAt(0).toUpperCase())}</div>
        <div>
          <h3>${esc(a.jobTitle)}</h3>
          <div class="company">${esc(a.company)}</div>
        </div>
      </div>

      <div class="badges">
        <span class="badge">📍 ${esc(a.location)}</span>
        ${a.jobType ? `<span class="badge type">${esc(a.jobType)}</span>` : ''}
        ${a.salary ? `<span class="badge">💰 ${esc(a.salary)}</span>` : ''}
      </div>

      ${a.coverLetter ? `<p class="desc">"${esc(a.coverLetter)}"</p>` : '<p class="desc"></p>'}
      <div class="posted">✓ Applied on ${formatDate(a.appliedAt)}</div>
    </article>
  `).join('');
}

init();
