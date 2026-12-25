const $ = id => document.getElementById(id);
let user = {}, timer;
function say(text) {
  $('msg').textContent = text;
  clearTimeout(timer);
  timer = setTimeout(() => $('msg').textContent = '', 6000);
}
async function api(url, body) {
  const options = body === undefined ? {} :
    { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) };
  const res = await fetch(url, options);
  const text = await res.text();
  const data = text ? JSON.parse(text) : {};
  if (!res.ok) throw new Error(data.message || data.error || 'Request failed');
  return data;
}
function onSubmit(id, action) {
  const form = $(id);
  if (!form) return;
  form.addEventListener('submit', async e => {
    e.preventDefault();
    try { await action(Object.fromEntries(new FormData(form)), form); }
    catch (err) { say(err.message); }
  });
}
function el(tag, text, className = '') {
  const node = document.createElement(tag);
  node.textContent = text;
  node.className = className;
  return node;
}
const NAMES = { BAKERY: 'Bakery', PRODUCE: 'Fruit and vegetables', DAIRY: 'Dairy', PREPARED_MEALS: 'Prepared meals', DRY_GOODS: 'Dry goods' };
function card(d) {
  const days = Math.round((new Date(d.expiryDate) - new Date(new Date().toLocaleDateString('en-CA'))) / 86400000);
  const left = days <= 0 ? 'Expires today' : days === 1 ? '1 day left' : `${days} days left`;
  const tag = el('div', '', 'tag');
  tag.append(el('span', NAMES[d.category] || d.category), el('span', left, days <= 2 ? 'soon' : ''));
  const li = el('li', '');
  li.append(tag, el('h3', d.foodName), el('span', `${d.quantityKg} kg`, 'kg'),
    el('p', `From ${d.donorName}`), el('p', `Pickup: ${d.pickupAddress}`), el('p', `Best before ${d.expiryDate}`));
  if (user.role === 'CHARITY') {
    const button = el('button', 'Reserve', 'reserve');
    button.onclick = async () => {
      try { await api('/api/donations/reserve', { donationId: d.id }); say('Donation reserved'); await loadDonations(); }
      catch (err) { say(err.message); }
    };
    li.append(button);
  }
  return li;
}
async function loadDonations() {
  if (!$('list')) return;
  const { donation = [] } = await api('/api/donations');
  $('count').textContent = donation.length ? `(${donation.length})` : '';
  $('list').replaceChildren(...(donation.length ? donation.map(card)
    : [el('li', 'No donations are available yet. New food will appear here.', 'empty')]));
}
onSubmit('loginForm', async data => { await api('/api/auth/login', data); location.href = 'index.html'; });
onSubmit('registerForm', async (data, form) => {
  await api('/api/auth/register', data);
  form.reset();
  say('Account created. You can now log in.');
});
onSubmit('publishForm', async (data, form) => {
  await api('/api/donations', { ...data, quantityKg: Number(data.quantityKg) });
  form.reset();
  say('Donation published');
  await loadDonations();
});
$('logout').onclick = async () => { await api('/api/auth/logout', {}); location.href = 'index.html'; };
(async () => {
  try {
    user = await api('/api/auth/me');
    if (user.role) {
      $('who').textContent = `${user.name} (${user.role.toLowerCase()})`;
      $('account').hidden = true;
      $('logout').hidden = false;
    }
    if ($('publish')) $('publish').hidden = user.role !== 'DONOR';
    await loadDonations();
  } catch (err) { say(err.message); }
})();
