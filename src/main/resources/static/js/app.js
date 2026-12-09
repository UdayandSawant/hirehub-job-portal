const API = '/api/jobs';

const jobsEl = $('#jobs');
const countEl = $('#count');
const jobDialog = $('#jobDialog');
const applyDialog = $('#applyDialog');
const applicantsDialog = $('#applicantsDialog');
const jobForm = $('#jobForm');
const applyForm = $('#applyForm');

let jobs = [];
let currentUser = null;
let appliedJobIds = new Set(); // jobs the logged-in candidate already applied to

/* ---------- Start ---------- */

async function init() {
  currentUser = await getCurrentUser();
  renderNav(currentUser);

  const postBtn = $('#postJobBtn');
  if (postBtn) postBtn.addEventListener('click', () => openJobForm());

  if (currentUser && currentUser.role === 'CANDIDATE') {
    await loadAppliedIds();
  }
  if (currentUser && currentUser.role === 'RECRUITER') {
    $('#mineWrap').hidden = false;
  }
  loadJobs();
}

async function loadAppliedIds() {
  try {
    const applications = await request('/api/my-applications');
    appliedJobIds = new Set(applications.map((a) => a.jobId));
  } catch (e) { /* not critical */ }
}

/* ---------- Load & render jobs ---------- */

async function loadJobs() {
  const params = new URLSearchParams();
  const title = $('#searchTitle').value.trim();
  const location = $('#searchLocation').value.trim();
  if (title) params.set('title', title);
  if (location) params.set('location', location);

  try {
    jobs = await request(`${API}?${params.toString()}`);

    // Recruiters can filter to only the jobs they posted
    if (currentUser && $('#mineOnly').checked) {
      jobs = jobs.filter((job) => job.recruiterId === currentUser.id);
    }
    renderJobs();
  } catch (error) {
    toast(error.message, true);
  }
}

// Which buttons a visitor sees on a job card depends on who they are
function actionButtons(job) {
  if (!currentUser) {
    return `<button class="btn btn-primary btn-sm" data-action="apply" data-id="${job.id}">Login to apply</button>`;
  }
  if (currentUser.role === 'CANDIDATE') {
    return appliedJobIds.has(job.id)
      ? '<button class="btn btn-soft btn-sm" disabled>✓ Applied</button>'
      : `<button class="btn btn-primary btn-sm" data-action="apply" data-id="${job.id}">Apply</button>`;
  }
  if (job.recruiterId === currentUser.id) {
    return `
      <button class="btn btn-soft btn-sm" data-action="applicants" data-id="${job.id}">Applicants</button>
      <button class="btn btn-soft btn-sm" data-action="edit" data-id="${job.id}">Edit</button>
      <button class="btn btn-danger btn-sm" data-action="delete" data-id="${job.id}">Delete</button>`;
  }
  return '';
}

function renderJobs() {
  countEl.textContent = jobs.length === 1 ? '1 opening' : `${jobs.length} openings`;

  if (jobs.length === 0) {
    jobsEl.innerHTML = '<div class="empty">No jobs found. Try a different search.</div>';
    return;
  }

  jobsEl.innerHTML = jobs.map((job, index) => {
    const isMine = currentUser && job.recruiterId === currentUser.id;
    return `
    <article class="card" style="animation-delay:${index * 60}ms">
      <div class="card-head">
        <div class="avatar">${esc(job.company.charAt(0).toUpperCase())}</div>
        <div>
          <h3>${esc(job.title)}</h3>
          <div class="company">${esc(job.company)}</div>
        </div>
      </div>

      <div class="badges">
        <span class="badge">📍 ${esc(job.location)}</span>
        ${job.jobType ? `<span class="badge type">${esc(job.jobType)}</span>` : ''}
        ${job.salary ? `<span class="badge">💰 ${esc(job.salary)}</span>` : ''}
        ${isMine ? '<span class="badge mine">Your posting</span>' : ''}
      </div>

      <p class="desc">${esc(job.description || 'No description provided.')}</p>
      <div class="posted">Posted on ${formatDate(job.postedAt)}</div>

      <div class="card-actions">${actionButtons(job)}</div>
    </article>`;
  }).join('');
}

/* ---------- Post / Edit job (recruiters) ---------- */

function openJobForm(job = null) {
  jobForm.reset();
  $('#jobDialogTitle').textContent = job ? 'Edit Job' : 'Post a Job';

  if (job) {
    jobForm.jobId.value = job.id;
    jobForm.title.value = job.title;
    jobForm.company.value = job.company;
    jobForm.location.value = job.location;
    jobForm.jobType.value = job.jobType || 'Full-time';
    jobForm.salary.value = job.salary || '';
    jobForm.description.value = job.description || '';
  }
  jobDialog.showModal();
}

jobForm.addEventListener('submit', async (event) => {
  event.preventDefault();

  const data = Object.fromEntries(new FormData(jobForm));
  const id = data.jobId;
  delete data.jobId;

  try {
    await request(id ? `${API}/${id}` : API, {
      method: id ? 'PUT' : 'POST',
      body: JSON.stringify(data)
    });
    jobDialog.close();
    toast(id ? 'Job updated' : 'Job posted');
    loadJobs();
  } catch (error) {
    toast(error.message, true);
  }
});

/* ---------- Apply to a job (candidates) ---------- */

function openApplyForm(job) {
  applyForm.reset();
  applyForm.jobId.value = job.id;
  $('#applyDialogTitle').textContent = `Apply for ${job.title}`;
  $('#applyAs').textContent = `Applying as ${currentUser.name} (${currentUser.email})`;
  applyDialog.showModal();
}

applyForm.addEventListener('submit', async (event) => {
  event.preventDefault();

  const data = Object.fromEntries(new FormData(applyForm));
  const jobId = Number(data.jobId);
  delete data.jobId;

  try {
    await request(`${API}/${jobId}/applications`, {
      method: 'POST',
      body: JSON.stringify(data)
    });
    applyDialog.close();
    appliedJobIds.add(jobId);
    renderJobs();
    toast('Application submitted. Good luck!');
  } catch (error) {
    toast(error.message, true);
  }
});

/* ---------- View applicants (recruiters) ---------- */

async function openApplicants(job) {
  $('#applicantsTitle').textContent = `Applicants for ${job.title}`;
  const list = $('#applicantsList');
  list.innerHTML = '<p>Loading...</p>';
  applicantsDialog.showModal();

  try {
    const applicants = await request(`${API}/${job.id}/applications`);
    if (applicants.length === 0) {
      list.innerHTML = '<p>No applications yet.</p>';
      return;
    }
    list.innerHTML = applicants.map((a) => `
      <div class="applicant">
        <strong>${esc(a.applicantName)}</strong>
        <small>${esc(a.email)}${a.phone ? ' · ' + esc(a.phone) : ''} · ${formatDate(a.appliedAt)}</small>
        ${a.coverLetter ? `<p>${esc(a.coverLetter)}</p>` : ''}
      </div>
    `).join('');
  } catch (error) {
    list.innerHTML = `<p>${esc(error.message)}</p>`;
  }
}

/* ---------- Delete (recruiters) ---------- */

async function deleteJob(job) {
  if (!confirm(`Delete "${job.title}" and all its applications?`)) return;
  try {
    await request(`${API}/${job.id}`, { method: 'DELETE' });
    toast('Job deleted');
    loadJobs();
  } catch (error) {
    toast(error.message, true);
  }
}

/* ---------- Events ---------- */

jobsEl.addEventListener('click', (event) => {
  const button = event.target.closest('button[data-action]');
  if (!button) return;

  const job = jobs.find((j) => j.id === Number(button.dataset.id));
  if (!job) return;

  switch (button.dataset.action) {
    case 'apply':
      if (!currentUser) {
        window.location.href = 'login.html';
      } else {
        openApplyForm(job);
      }
      break;
    case 'applicants': openApplicants(job); break;
    case 'edit':       openJobForm(job); break;
    case 'delete':     deleteJob(job); break;
  }
});

$('#searchForm').addEventListener('submit', (event) => {
  event.preventDefault();
  loadJobs();
});

$('#clearBtn').addEventListener('click', () => {
  $('#searchTitle').value = '';
  $('#searchLocation').value = '';
  loadJobs();
});

$('#mineOnly').addEventListener('change', loadJobs);

// Close buttons and clicking outside a dialog
document.addEventListener('click', (event) => {
  if (event.target.matches('[data-close]')) {
    event.target.closest('dialog').close();
  } else if (event.target.tagName === 'DIALOG') {
    event.target.close();
  }
});

init();
