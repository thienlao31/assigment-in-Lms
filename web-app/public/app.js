// Frontend for the CRUD REST API (GET/POST/PUT/DELETE /items)
const form = document.getElementById('item-form');
const tbody = document.getElementById('items-body');
const message = document.getElementById('message');
const searchInput = document.getElementById('search');
const cancelBtn = document.getElementById('cancel-btn');

let items = [];          // data loaded from the server
let editingId = null;    // id of the assignment being edited (null = creating a new one)

// ---------- helpers ----------
const esc = value => String(value ?? '').replace(/[&<>"']/g,
  c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

function showMessage(text, type) {
  message.textContent = text;
  message.className = type;
}

async function api(method, url, body) {
  const options = { method, headers: {} };
  if (body !== undefined) {
    options.headers['Content-Type'] = 'application/json';
    options.body = JSON.stringify(body);
  }
  const response = await fetch(url, options);
  const data = response.status === 204 ? null : await response.json().catch(() => null);
  if (!response.ok) throw new Error((data && data.error) || `Request failed (${response.status})`);
  return data;
}

function statusOf(dueDate) {
  const today = new Date(); today.setHours(0, 0, 0, 0);
  const due = new Date(dueDate + 'T00:00:00');
  const days = Math.round((due - today) / 86400000);
  if (days < 0) return { text: 'Overdue', css: 'overdue' };
  if (days <= 7) return { text: days === 0 ? 'Due today' : `Due in ${days} d`, css: 'soon' };
  return { text: 'Open', css: 'open' };
}

// ---------- rendering ----------
function render() {
  const term = searchInput.value.trim().toLowerCase();
  const visible = items.filter(i => i.title.toLowerCase().includes(term) || i.course.toLowerCase().includes(term));
  document.getElementById('count').textContent = visible.length;
  document.getElementById('empty').hidden = visible.length > 0;

  tbody.innerHTML = visible.map(i => {
    const st = statusOf(i.due_date);
    return `<tr>
      <td>${i.id}</td>
      <td><strong>${esc(i.title)}</strong>${i.description ? `<div class="desc">${esc(i.description)}</div>` : ''}</td>
      <td>${esc(i.course)}</td>
      <td>${esc(i.due_date)}</td>
      <td>${i.max_points}</td>
      <td><span class="status ${st.css}">${st.text}</span></td>
      <td class="actions">
        <button class="small secondary" data-action="edit" data-id="${i.id}">Edit</button>
        <button class="small danger" data-action="delete" data-id="${i.id}">Delete</button>
      </td>
    </tr>`;
  }).join('');
}

async function loadItems() {
  try {
    items = await api('GET', '/items');
    render();
  } catch (err) {
    showMessage('Cannot load data: ' + err.message, 'error');
  }
}

// ---------- form ----------
function readForm() {
  const f = form.elements;
  return {
    title: f.title.value.trim(),
    course: f.course.value.trim(),
    due_date: f.due_date.value,
    max_points: Number(f.max_points.value),
    description: f.description.value.trim()
  };
}

function checkForm(data) {
  form.querySelectorAll('input').forEach(el => el.classList.remove('invalid'));
  const problems = [];
  const mark = (name, text) => { form.elements[name].classList.add('invalid'); problems.push(text); };
  if (!data.title) mark('title', 'Title is required');
  if (!data.course) mark('course', 'Course is required');
  if (!data.due_date) mark('due_date', 'Due date is required');
  if (!Number.isInteger(data.max_points) || data.max_points < 1 || data.max_points > 100) {
    mark('max_points', 'Max points must be between 1 and 100');
  }
  return problems;
}

function resetForm() {
  editingId = null;
  form.reset();
  form.elements.max_points.value = 100;
  document.getElementById('form-title').textContent = 'New assignment';
  document.getElementById('save-btn').textContent = 'Create';
  cancelBtn.hidden = true;
}

form.addEventListener('submit', async event => {
  event.preventDefault();
  const data = readForm();
  const problems = checkForm(data);
  if (problems.length) return showMessage(problems.join('. '), 'error');

  try {
    if (editingId === null) {
      await api('POST', '/items', data);                  // Create
      showMessage('Assignment created.', 'ok');
    } else {
      await api('PUT', `/items/${editingId}`, data);      // Update
      showMessage('Assignment updated.', 'ok');
    }
    resetForm();
    await loadItems();
  } catch (err) {
    showMessage(err.message, 'error');
  }
});

cancelBtn.addEventListener('click', () => { resetForm(); showMessage('', ''); });
searchInput.addEventListener('input', render);

// ---------- table buttons (Edit / Delete) ----------
tbody.addEventListener('click', async event => {
  const button = event.target.closest('button[data-action]');
  if (!button) return;
  const id = Number(button.dataset.id);

  if (button.dataset.action === 'edit') {
    try {
      const item = await api('GET', `/items/${id}`);      // Read one
      editingId = id;
      const f = form.elements;
      f.title.value = item.title;
      f.course.value = item.course;
      f.due_date.value = item.due_date;
      f.max_points.value = item.max_points;
      f.description.value = item.description || '';
      document.getElementById('form-title').textContent = `Edit assignment #${id}`;
      document.getElementById('save-btn').textContent = 'Save changes';
      cancelBtn.hidden = false;
      showMessage('', '');
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } catch (err) {
      showMessage(err.message, 'error');
    }
  }

  if (button.dataset.action === 'delete') {
    if (!confirm(`Delete assignment #${id}?`)) return;
    try {
      await api('DELETE', `/items/${id}`);                // Delete
      if (editingId === id) resetForm();
      showMessage('Assignment deleted.', 'ok');
      await loadItems();
    } catch (err) {
      showMessage(err.message, 'error');
    }
  }
});

loadItems();
