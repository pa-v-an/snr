const $ = s => document.querySelector(s);
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => '&#' + c.charCodeAt(0) + ';');   // blocks XSS
const money = n => '₹' + Number(n).toLocaleString('en-IN');
let U = JSON.parse(sessionStorage.getItem('u') || 'null'), slot = null, tab = null;

function toast(msg, bad) { const t = $('#toast'); t.textContent = msg; t.className = bad ? 'bad show' : 'show'; setTimeout(() => t.className = '', 3200); }

async function api(path, method = 'GET', body) {
  const res = await fetch('/api/' + path, { method, body: body ? JSON.stringify(body) : undefined,
    headers: { 'Content-Type': 'application/json', ...(sessionStorage.t ? { Authorization: 'Bearer ' + sessionStorage.t } : {}) } });
  if (res.status === 401 && sessionStorage.t) { logout(); throw new Error('expired'); }   // token expired
  const data = await res.json().catch(() => null);
  if (!res.ok) { toast(data?.message || 'Something went wrong (' + res.status + ')', true); throw new Error('api'); }
  return data;
}

/** Opens the popup form. fields = [name, label, type, extraAttributes]. */
function form(title, fields, button, onSubmit) {
  $('#fdt').textContent = title;
  $('#ff').innerHTML = fields.map(([n, l, t, x]) => `<label>${l}` + (
    t === 'textarea' ? `<textarea name="${n}" ${x || 'required'}></textarea>` :
    t === 'select' ? `<select name="${n}">${x.map(o => `<option>${o}</option>`).join('')}</select>` :
    `<input name="${n}" type="${t}" ${x || 'required'}>`) + '</label>').join('') + `<button class="btn">${button}</button>`;
  $('#ff').onsubmit = async e => { e.preventDefault(); try { await onSubmit(Object.fromEntries(new FormData(e.target))); $('#fd').close(); } catch { } };
  $('#fd').showModal();
}

async function auth(kind, data) {
  const r = await api('auth/' + kind, 'POST', data);
  sessionStorage.t = r.token; sessionStorage.u = JSON.stringify(r.user); location.href = location.pathname.endsWith('book.html') ? 'book.html' : 'portal.html';
}
function logout() { sessionStorage.clear(); location.reload(); }

// ---------- public page ----------
const flipCard = x => `<div class="flip" tabindex="0"><div><div class="f"><div class="i">${esc(x.icon)}</div><h3>${esc(x.name)}</h3><b>from ${money(x.price)}</b></div><div class="b"><p>${esc(x.description)}</p><a class="btn sm" href="book.html?service=${encodeURIComponent(x.name)}">Book this</a></div></div></div>`;
async function init() {
  const [services, doctors] = await Promise.all([api('services'), api('doctors')]);
  if ($('#sv')) $('#sv').innerHTML = services.slice(0, +($('#sv').dataset.limit || 99)).map(flipCard).join('');
  if ($('#bs')) {
    $('#bs').innerHTML = services.map(x => `<option>${esc(x.name)}</option>`).join('');
    const want = new URLSearchParams(location.search).get('service'); if (want) $('#bs').value = want;
    $('#bd').innerHTML = doctors.map(x => `<option value="${x.id}">${esc(x.name)}</option>`).join('');
    $('#bdt').min = new Date(Date.now() - new Date().getTimezoneOffset() * 6e4).toISOString().slice(0, 10);
    $('#bd').addEventListener('change', loadSlots); $('#bdt').addEventListener('change', loadSlots);
  }
  if (U) {
    $('#auth').innerHTML = `<a class="btn sm" href="portal.html">Dashboard</a> <button class="ghost sm" data-act="logout">Logout</button>`;
    if ($('#book') && !['PATIENT', 'RECEPTIONIST'].includes(U.role)) $('#book').hidden = true;
    if ($('#bpw') && U.role === 'RECEPTIONIST') {
      const p = await api('patients');
      $('#bpw').innerHTML = `<label>Patient<select id="bp">${p.map(x => `<option value="${x.id}">${esc(x.name)} (${esc(x.email)})</option>`).join('')}</select></label>`;
    }
    if ($('#dash')) startDash();
  } else {
    $('#auth').innerHTML = '<button class="sm" data-act="login">Login</button> <button class="ghost sm" data-act="register">Register</button>';
    if ($('#need')) $('#need').hidden = false;
  }
}

async function loadSlots() {
  slot = null; const doc = $('#bd').value, date = $('#bdt').value, box = $('#slots');
  if (!doc || !date) { box.innerHTML = ''; return; }
  const times = await api(`appointments/slots?doctorId=${doc}&date=${date}`);
  box.innerHTML = times.length ? times.map(t => `<button class="slot" data-act="slot" data-t="${t}">${t}</button>`).join('') : '<p class="mu">No free slots on this day.</p>';
}

async function book() {
  if (!U) return ACT.login();
  if (!slot) return toast('Pick a time slot first', true);
  const body = { service: $('#bs').value, doctorId: +$('#bd').value, date: $('#bdt').value, time: slot };
  if (U.role === 'RECEPTIONIST') body.patientId = +$('#bp').value;
  await api('appointments', 'POST', body);
  toast('Appointment booked ✅'); loadSlots(); refresh();
}

// ---------- dashboard ----------
const TABS = { PATIENT: ['appts', 'records', 'bills', 'pw'], DOCTOR: ['appts', 'records', 'pw'], RECEPTIONIST: ['appts', 'bills', 'patients', 'pw'], ASSISTANT: ['appts', 'pw'], ADMIN: ['appts', 'records', 'bills', 'reports', 'services', 'staff', 'pw'] };
const LABEL = { appts: 'Appointments', records: 'Medical records', bills: 'Billing', patients: 'Patients', staff: 'Staff', pw: 'Password', services: 'Services', reports: 'Reports' };
const table = (head, rows) => rows.length ? `<div class="scroll"><table><tr>${head.map(h => `<th>${h}</th>`).join('')}</tr>${rows.map(r => `<tr>${r.map(c => `<td>${c}</td>`).join('')}</tr>`).join('')}</table></div>` : '<p class="mu">Nothing here yet.</p>';
const btn = (act, id, label, x = '') => `<button class="sm" data-act="${act}" data-id="${id}" ${x}>${label}</button> `;
const badge = s => `<span class="badge ${s}">${s}</span>`;
const isStaffBilling = () => ['RECEPTIONIST', 'ADMIN'].includes(U.role);

const VIEWS = {
  async appts() {
    const list = await api('appointments');
    return table(['#', 'Patient', 'Doctor', 'Service', 'When', 'Status', ''], list.map(x => {
      const open = x.status === 'PENDING' || x.status === 'CONFIRMED'; let a = '';
      if (open && ['PATIENT', 'RECEPTIONIST', 'ADMIN'].includes(U.role)) a += btn('status', x.id, 'Cancel', 'data-s="CANCELLED"');
      if (x.status === 'PENDING' && U.role !== 'PATIENT') a += btn('status', x.id, 'Confirm', 'data-s="CONFIRMED"');
      if (open && U.role === 'DOCTOR') a += btn('treat', x.id, 'Treat');
      if (x.status === 'COMPLETED' && isStaffBilling()) a += btn('bill', x.id, 'Bill');
      return [x.id, esc(x.patientName), esc(x.doctorName), esc(x.service), esc(x.date) + ' ' + esc(x.time), badge(x.status), a];
    }));
  },
  async records() {
    const list = await api('records');
    return table(['Date', 'Doctor', 'Diagnosis', 'Prescription'], list.map(x => [esc(x.createdAt.slice(0, 10)), esc(x.doctorName), esc(x.diagnosis), esc(x.prescription)]));
  },
  async bills() {
    const list = window.INV = await api('invoices');
    return table(['#', 'Patient', 'Description', 'Amount', 'Status', ''], list.map(x => [x.id, esc(x.patientName), esc(x.description), money(x.amount), badge(x.paid ? 'PAID' : 'UNPAID'), (!x.paid && isStaffBilling() ? btn('pay', x.id, 'Mark paid') : '') + btn('print', x.id, 'Print')]));
  },
  async patients() {
    const list = await api('patients');
    return table(['#', 'Name', 'Email', 'Phone'], list.map(x => [x.id, esc(x.name), esc(x.email), esc(x.phone)]));
  },
  async staff() {
    const list = await api('admin/users');
    return btn('addStaff', 0, '+ Add staff') + table(['#', 'Name', 'Email', 'Role', ''], list.map(x => [x.id, esc(x.name), esc(x.email), x.role, x.id === U.id ? '' : btn('delUser', x.id, 'Delete')]));
  },
  async services() {
    const list = window.SVC = await api('services');
    return btn('addSvc', 0, '+ Add service') + table(['#', 'Service', 'Description', 'Starting price', ''], list.map(x => [x.id, esc(x.icon) + ' ' + esc(x.name), esc(x.description), money(x.price), btn('editSvc', x.id, 'Edit') + btn('delSvc', x.id, 'Delete')]));
  },
  async reports() {
    const [a, inv] = await Promise.all([api('appointments'), api('invoices')]);
    const sum = f => inv.filter(f).reduce((s, i) => s + Number(i.amount), 0), count = s => a.filter(x => x.status === s).length, by = {};
    const today = new Date(Date.now() - new Date().getTimezoneOffset() * 6e4).toISOString().slice(0, 10);
    a.forEach(x => by[x.doctorName] = (by[x.doctorName] || 0) + 1);
    const card = (n, l) => `<div class="card"><b>${n}</b><p class="mu">${l}</p></div>`;
    return `<div class="grid">${card(a.filter(x => x.date === today).length, 'Appointments today')}${card(count('PENDING'), 'Pending')}${card(count('COMPLETED'), 'Completed')}${card(money(sum(i => i.paid)), 'Collected')}${card(money(sum(i => !i.paid)), 'Unpaid')}</div><h3 style="margin:18px 0 8px">Appointments per doctor</h3>` + table(['Doctor', 'Appointments'], Object.entries(by).map(([k, v]) => [esc(k), v]));
  },
  async pw() { return '<button class="btn" data-act="pw">Change my password</button>'; }
};

function startDash() {
  $('#dash').hidden = false; $('#dt').textContent = U.role + ' dashboard';
  $('#tabs').innerHTML = TABS[U.role].map(t => `<button class="tab" data-act="tab" data-t="${t}">${LABEL[t]}</button>`).join('');
  show(TABS[U.role][0]);
}
async function show(t) {
  tab = t; document.querySelectorAll('.tab').forEach(b => b.classList.toggle('on', b.dataset.t === t));
  $('#panel').innerHTML = await VIEWS[t]();
}
const refresh = () => U && show(tab);

// ---------- button actions (CSP-safe: no inline onclick) ----------
const ACT = {
  close: () => $('#fd').close(),
  logout,
  login: () => form('Login', [['email', 'Email', 'email'], ['password', 'Password', 'password']], 'Login', f => auth('login', f)),
  register: () => form('Create account', [['name', 'Full name', 'text'], ['email', 'Email', 'email'], ['password', 'Password (min 8)', 'password', 'required minlength=8'], ['phone', 'Phone (optional)', 'tel', ' ']], 'Register', f => auth('register', f)),
  tab: d => show(d.t),
  slot: (d, el) => { slot = d.t; document.querySelectorAll('.slot').forEach(b => b.classList.toggle('on', b === el)); },
  book,
  status: async d => { await api('appointments/' + d.id, 'PATCH', { status: d.s }); refresh(); },
  treat: d => form('Treatment record', [['diagnosis', 'Diagnosis', 'textarea'], ['prescription', 'Prescription (optional)', 'textarea', ' ']], 'Save', async f => { await api('records', 'POST', { apptId: +d.id, ...f }); toast('Record saved'); refresh(); }),
  bill: d => form('Create invoice', [['amount', 'Amount (₹)', 'number', 'required min=1 step=0.01'], ['description', 'Description (optional)', 'text', ' ']], 'Create', async f => { await api('invoices', 'POST', { appointmentId: +d.id, description: f.description, amount: +f.amount }); toast('Invoice created'); refresh(); }),
  pay: async d => { await api(`invoices/${d.id}/pay`, 'PATCH'); refresh(); },
  addStaff: () => form('Add staff', [['name', 'Name', 'text'], ['email', 'Email', 'email'], ['password', 'Password (min 8)', 'password', 'required minlength=8'], ['role', 'Role', 'select', ['DOCTOR', 'RECEPTIONIST', 'ASSISTANT', 'ADMIN']]], 'Add', async f => { await api('admin/users', 'POST', f); toast('Staff added'); refresh(); }),
  delUser: async d => { if (confirm('Delete this user?')) { await api('admin/users/' + d.id, 'DELETE'); refresh(); } },
  pw: () => form('Change password', [['currentPassword', 'Current password', 'password'], ['newPassword', 'New password (min 8)', 'password', 'required minlength=8']], 'Update', async f => { await api('me/password', 'POST', f); toast('Password updated'); })
};
document.addEventListener('click', async e => {
  const el = e.target.closest('[data-act]');
  if (el) try { await ACT[el.dataset.act](el.dataset, el); } catch { /* error already shown as a toast */ }
});
// ---------- theme, gallery, scroll animation ----------
Object.assign(ACT, {
  theme: () => { const r = document.documentElement, n = r.dataset.theme === 'dark' ? 'light' : 'dark'; r.dataset.theme = n; try { localStorage.setItem('theme', n); } catch { } },
  filter: (d, el) => { document.querySelectorAll('.gtab').forEach(b => b.classList.toggle('on', b === el)); document.querySelectorAll('.g').forEach(g => g.hidden = d.c !== 'all' && g.dataset.cat !== d.c); },
  zoom: d => { $('#lbi').src = d.src; $('#lbi').alt = d.alt || ''; $('#lb').showModal(); },
  zoomclose: () => $('#lb').close()
});
if ($('#gal')) $('#gal').innerHTML = GAL.map(([c, f, a]) => `<button class="g" data-cat="${c}" data-act="zoom" data-src="img/${f}.webp" data-alt="${a}"><img src="img/${f}.webp" alt="${a}" loading="lazy"></button>`).join('');
const svcFields = [['name', 'Name', 'text'], ['icon', 'Icon (emoji, optional)', 'text', ' '], ['description', 'Description', 'text'], ['price', 'Starting price (₹)', 'number', 'required min=0']];
Object.assign(ACT, {
  addSvc: () => form('Add service', svcFields, 'Add', async f => { await api('admin/treatments', 'POST', { ...f, price: +f.price }); toast('Service added'); refresh(); }),
  editSvc: d => {
    const x = SVC.find(s => s.id == d.id);
    form('Edit service', svcFields, 'Save', async f => { await api('admin/treatments/' + d.id, 'PUT', { ...f, price: +f.price }); toast('Service updated'); refresh(); });
    Object.entries({ name: x.name, icon: x.icon, description: x.description, price: x.price }).forEach(([k, v]) => $(`#ff [name="${k}"]`).value = v ?? '');
  },
  delSvc: async d => { if (confirm('Delete this service?')) { await api('admin/treatments/' + d.id, 'DELETE'); refresh(); } },
  print: d => {   // fills a hidden invoice page and opens the print dialog (choose "Save as PDF")
    const x = INV.find(i => i.id == d.id); let pa = $('#pa');
    if (!pa) { pa = document.createElement('div'); pa.id = 'pa'; document.body.appendChild(pa); }
    pa.innerHTML = `<img src="img/logo.webp" alt="SNR Dental" style="height:60px"><h2>Invoice #${x.id}</h2><p>Date: ${esc(x.createdAt.slice(0, 10))}</p><p>Patient: ${esc(x.patientName)}</p><table><tr><th>Description</th><th>Amount</th></tr><tr><td>${esc(x.description)}</td><td>${money(x.amount)}</td></tr></table><p><b>Status: ${x.paid ? 'PAID' : 'UNPAID'}</b></p><p>SNR Dental Laser &amp; Implant Centre, Arihant Complex, Kachiguda, Hyderabad 500027 · 072868 22125</p>`;
    window.print();
  }
});
const io = new IntersectionObserver(list => list.forEach(e => { if (e.isIntersecting) { e.target.classList.add('in'); io.unobserve(e.target); } }), { threshold: .1 });
document.querySelectorAll('.rv').forEach(el => io.observe(el));
init();
