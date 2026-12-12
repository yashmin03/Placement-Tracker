const $ = id => document.getElementById(id);
const api = (path, opts) => fetch('/api/' + path, opts).then(r => r.json());
const post = (path, data) => api(path, { method: 'POST', body: new URLSearchParams(data) });
const STATUSES = ['APPLIED', 'SHORTLISTED', 'REJECTED', 'SELECTED'];

function fill(sel, rows, label) {
  sel.innerHTML = '';
  rows.forEach(r => sel.add(new Option(label(r), r.id)));
}

function table(el, rows, cellFn) {
  el.innerHTML = '';
  if (!rows.length) return;
  const keys = Object.keys(rows[0]);
  const head = el.createTHead().insertRow();
  keys.forEach(k => head.appendChild(Object.assign(document.createElement('th'), { textContent: k })));
  const body = el.createTBody();
  rows.forEach(r => {
    const tr = body.insertRow();
    keys.forEach(k => {
      const td = tr.insertCell();
      cellFn ? cellFn(td, k, r) : (td.textContent = r[k]);
    });
  });
}

async function refresh() {
  table($('apps'), await api('applications'), (td, k, r) => {
    if (k !== 'status') { td.textContent = r[k]; return; }
    const sel = document.createElement('select');
    STATUSES.forEach(s => sel.add(new Option(s, s, false, s === r.status)));
    sel.onchange = async () => { await post('status', { id: r.id, status: sel.value }); refresh(); };
    td.appendChild(sel);
  });
  table($('stats'), await api('stats'));
}

async function init() {
  const students = await api('students'), companies = await api('companies');
  fill($('student'), students, s => `${s.name} (CGPA ${s.cgpa})`);
  fill($('company'), companies, c => `${c.name} (min ${c.min_cgpa})`);
  fill($('aiCompany'), companies, c => c.name);
  $('aiCompany').onchange = null;
  refresh();
}

$('applyBtn').onclick = async () => {
  const res = await post('apply', { studentId: $('student').value, companyId: $('company').value });
  $('msg').className = res.error ? 'err' : 'ok';
  $('msg').textContent = res.error || 'Application submitted!';
  refresh();
};

$('aiBtn').onclick = async () => {
  $('aiOut').textContent = 'Thinking...';
  const company = $('aiCompany').selectedOptions[0].text;
  const res = await api(`ai/questions?company=${encodeURIComponent(company)}&skill=${encodeURIComponent($('aiSkill').value)}`);
  $('aiOut').textContent = res.text || res.error;
};

init();
