const navigation = document.querySelector('#table-nav');
const workspace = document.querySelector('#workspace');
const statusLine = document.querySelector('#operation-status');
const databaseStatus = document.querySelector('#database-status');
const tableTitle = document.querySelector('#table-title');
const header = document.querySelector('#records thead');
const body = document.querySelector('#records tbody');
const emptyTable = document.querySelector('#empty-table');
const form = document.querySelector('#record-form');
const fields = document.querySelector('#record-fields');
const formTitle = document.querySelector('#form-title');
const cancelEdit = document.querySelector('#cancel-edit');

let currentTable;
let editingId = null;
let busy = false;

async function request(url, options) {
  const response = await fetch(url, options);
  if (!response.ok) {
    const result = await response.json().catch(() => ({}));
    throw new Error(result.message || 'Не вдалося виконати запит.');
  }
  return response.status === 204 ? null : response.json();
}

function announce(message, error = false) {
  statusLine.textContent = message;
  statusLine.toggleAttribute('data-error', error);
}

function cell(tag, text) {
  const element = document.createElement(tag);
  element.textContent = text;
  return element;
}

function button(text, handler) {
  const element = document.createElement('button');
  element.type = 'button';
  element.textContent = text;
  element.addEventListener('click', handler);
  return element;
}

function resetForm() {
  editingId = null;
  form.reset();
  formTitle.textContent = 'Новий запис';
  cancelEdit.hidden = true;
}

function renderForm(table) {
  fields.replaceChildren(...table.fields.map(field => {
    const label = document.createElement('label');
    label.textContent = field.label;
    const input = document.createElement('input');
    input.name = field.name;
    input.required = true;
    if (field.min !== null) {
      input.type = 'number';
      input.min = field.min;
      input.max = field.max;
    } else {
      input.maxLength = field.maxLength;
    }
    label.append(input);
    return label;
  }));
  resetForm();
}

function edit(row) {
  editingId = row.id;
  for (const field of currentTable.fields) {
    form.elements.namedItem(field.name).value = row[field.name];
  }
  formTitle.textContent = `Запис №${row.id}`;
  cancelEdit.hidden = false;
  fields.querySelector('input').focus();
}

async function readRecords() {
  const rows = await request(`/api/tables/${currentTable.name}`);
  body.replaceChildren(...rows.map(row => {
    const tr = document.createElement('tr');
    const actions = document.createElement('td');
    const group = document.createElement('div');
    group.className = 'row-actions';
    group.append(
      button('Редагувати', () => edit(row)),
      button('Видалити', () => remove(row.id))
    );
    actions.append(group);
    tr.append(cell('td', row.id), ...currentTable.fields.map(field => cell('td', row[field.name])), actions);
    return tr;
  }));
  emptyTable.hidden = rows.length !== 0;
}

function setBusy(value) {
  busy = value;
  for (const control of document.querySelectorAll('nav button, .workspace button, .workspace input')) {
    control.disabled = value;
  }
}

async function selectTable(table) {
  if (busy) return;
  currentTable = table;
  tableTitle.textContent = table.label;
  const heading = document.createElement('tr');
  heading.append(cell('th', 'ID'), ...table.fields.map(field => cell('th', field.label)), cell('th', 'Дії'));
  header.replaceChildren(heading);
  body.replaceChildren();
  emptyTable.hidden = true;
  renderForm(table);
  for (const item of navigation.querySelectorAll('button')) {
    item.setAttribute('aria-pressed', item.dataset.table === table.name);
  }
  workspace.hidden = false;
  announce('Завантажуємо записи…');
  setBusy(true);
  try {
    await readRecords();
    announce('');
  } catch (error) {
    announce(error.message, true);
  } finally {
    setBusy(false);
  }
}

async function save(event) {
  event.preventDefault();
  if (busy) return;
  const values = Object.fromEntries(new FormData(form));
  const editing = editingId !== null;
  const path = `/api/tables/${currentTable.name}${editing ? '/' + editingId : ''}`;
  setBusy(true);
  try {
    await request(path, {
      method: editing ? 'PUT' : 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(values)
    });
    resetForm();
    await readRecords();
    announce(editing ? 'Зміни збережено.' : 'Запис створено.');
  } catch (error) {
    announce(error.message, true);
  } finally {
    setBusy(false);
  }
}

async function remove(id) {
  if (busy || !window.confirm(`Видалити запис №${id}?`)) return;
  setBusy(true);
  try {
    await request(`/api/tables/${currentTable.name}/${id}`, { method: 'DELETE' });
    if (editingId === id) resetForm();
    await readRecords();
    announce('Запис видалено.');
  } catch (error) {
    announce(error.message, true);
  } finally {
    setBusy(false);
  }
}

async function init() {
  request('/api/database/status')
    .then(() => { databaseStatus.textContent = 'PostgreSQL підключено'; })
    .catch(() => { databaseStatus.textContent = 'PostgreSQL недоступний'; });
  try {
    const tables = await request('/api/tables');
    for (const table of tables) {
      const tab = button(table.label, () => selectTable(table));
      tab.dataset.table = table.name;
      navigation.append(tab);
    }
    await selectTable(tables[0]);
  } catch (error) {
    announce(error.message, true);
  }
}

form.addEventListener('submit', save);
cancelEdit.addEventListener('click', resetForm);
init();
