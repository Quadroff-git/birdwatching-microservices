import { portrait } from './portraits.js';

const $ = selector => document.querySelector(selector);
const dialog = $('dialog');
const list = $('#list');
const editor = $('#editor');
const credentials = $('#credentials');
const language = $('#lang');
const titles = {birds:'Птицы', sightings:'Наблюдения', subscriptions:'Подписки', notifications:'Уведомления'};
const statuses = {
  LEAST_CONCERN:'Вне опасности', NEAR_THREATENED:'Близок к уязвимому положению', VULNERABLE:'Уязвимый вид',
  ENDANGERED:'Исчезающий вид', CRITICALLY_ENDANGERED:'На грани исчезновения',
  EXTINCT_IN_WILD:'Исчез в дикой природе', EXTINCT:'Вымерший вид', DATA_DEFICIENT:'Недостаточно данных'
};
let token = sessionStorage.getItem('access');
let me, register = false, tab = 'birds', page = 0, mine = false, version = 0, timer;
let birds = new Map(), subscriptions = new Map(), sightings = new Map();

function escape(text) {
  return String(text ?? '').replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;')
    .replaceAll('"','&quot;').replaceAll("'",'&#39;');
}
function toast(text) {
  $('#toast').textContent = text;
  $('#toast').hidden = false;
  clearTimeout(timer);
  timer = setTimeout(() => $('#toast').hidden = true, 4500);
}
function signOut() {
  version++;
  document.title = 'Пернатые · Журнал наблюдений';
  if (dialog.open) dialog.close();
  me = token = null;
  sessionStorage.removeItem('access');
  birds.clear(); subscriptions.clear(); sightings.clear();
  page = 0; tab = 'birds'; mine = false;
  list.replaceChildren();
  $('#count').textContent = '';
  $('#journal').hidden = true;
  $('#auth').hidden = false;
  credentials.reset();
  $('#filters').reset();
  authMode(false);
}
async function api(path, method = 'GET', body) {
  const headers = {'Accept-Language':language.value};
  if (method !== 'GET' && path.startsWith('birds')) headers['Content-Language'] = language.value;
  if (body) headers['Content-Type'] = 'application/json';
  const access = token;
  if (access) headers.Authorization = 'Bearer ' + access;
  let response;
  try {
    response = await fetch('./' + path, {method, headers, body: JSON.stringify(body), signal: AbortSignal.timeout(20000)});
  } catch {
    throw Error('Нет связи с сервером. Проверьте подключение и повторите попытку.');
  }
  if (!response.ok) {
    if (response.status === 401 && access && access === token) {
      signOut();
      throw Error('Сеанс истёк. Войдите снова.');
    }
    const errors = {
      400:'Проверьте значения полей и дату.', 401:'Неверное имя пользователя или пароль.',
      403:'Недостаточно прав для этого действия.', 404:'Запись больше недоступна.',
      409:path === 'subscriptions' ? 'Вы уже подписаны на этот вид.' : 'Запись с такими данными уже существует.',
      422:'Птица или пользователь не найдены.'
    };
    throw Error(errors[response.status] || 'Сервис временно недоступен. Повторите попытку.');
  }
  const text = await response.text();
  return text ? JSON.parse(text) : null;
}

function authMode(create) {
  register = create;
  const email = credentials.elements.email;
  email.disabled = email.parentElement.hidden = !create;
  email.required = create;
  credentials.elements.password.autocomplete = create ? 'new-password' : 'current-password';
  $('#login').setAttribute('aria-pressed', !create);
  $('#signup').setAttribute('aria-pressed', create);
  $('#credentials .primary').textContent = create ? 'Зарегистрироваться' : 'Войти';
  $('#credentials .error').textContent = '';
}
$('#signup').onclick = () => authMode(true);
$('#login').onclick = () => authMode(false);
$('#logout').onclick = signOut;

credentials.onsubmit = async event => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(credentials));
  const submit = $('#credentials .primary');
  submit.disabled = true;
  $('#credentials .error').textContent = '';
  try {
    if (register) {
      await api('auth/register','POST', data);
      authMode(false);
    }
    const result = await api('auth/login','POST', {username:data.username,password:data.password});
    token = result.access_token;
    sessionStorage.setItem('access', token);
    credentials.reset();
    await enter();
  } catch (error) {
    $('#credentials .error').textContent = error.message;
  } finally { submit.disabled = false; }
};

async function enter() {
  try {
    const id = JSON.parse(atob(token.split('.')[1].replaceAll('-','+').replaceAll('_','/'))).sub;
    me = await api('users/' + encodeURIComponent(id));
  } catch (error) {
    signOut();
    throw error;
  }
  $('#logout').textContent = 'Выйти · ' + me.username;
  $('#auth').hidden = true;
  $('#journal').hidden = false;
  await show();
  updateCount();
}
const canEdit = () => me.roles.some(role => role === 'ADMIN' || role === 'RESEARCHER');
// The API uses LocalDateTime. Demo services store UTC, the form uses the observer's clock.
const fromApi = value => new Date(value + 'Z');
const time = date => fromApi(date).toLocaleString('ru-RU', {dateStyle:'medium',timeStyle:'short'});
const coords = point => point ? `${point.latitude.toFixed(5)}, ${point.longitude.toFixed(5)}` : 'Место не указано';
const button = (action, label, id = '', style = '') =>
  `<button type="button" class="${style}" data-action="${action}" data-id="${escape(id)}">${label}</button>`;
const nameOf = id => escape(birds.get(id)?.commonName || birds.get(id)?.scientificName || 'Вид №' + id);
const art = bird => /^https?:\/\//i.test(bird?.imageUrl)
  ? `<img loading="lazy" class="portrait" src="${escape(bird.imageUrl)}" alt="" referrerpolicy="no-referrer">`
  : portrait(bird?.scientificName);

function birdRow(bird) {
  const subscribed = subscriptions.has(bird.id);
  return `<article>${art(bird)}<div class="info"><h3>${nameOf(bird.id)}</h3>
    <i lang="la">${escape(bird.scientificName)}</i><p>${escape(bird.typicalHabitat)}</p></div>
    <div class="actions">${button('details','Подробнее',bird.id,'link')}
      ${button('record','Я видел',bird.id)}
      ${button('subscribe',subscribed ? 'Отписаться' : 'Подписаться',bird.id,subscribed ? 'active' : '')}
    </div></article>`;
}
function sightingRow(s) {
  const editable = s.userId === me.id || me.roles.includes('ADMIN');
  return `<article>${art(birds.get(s.birdId))}<div class="info"><h3>${nameOf(s.birdId)}</h3>
    <p>${time(s.sightedAt)} · ${s.userId === me.id ? 'Моё наблюдение' : 'Наблюдатель №'+s.userId}</p>
    <p>${coords(s.location)}</p></div>
    ${editable ? `<div class="actions">${button('edit','Изменить',s.id)}${button('remove','Удалить',s.id,'danger')}</div>` : ''}
    </article>`;
}
function notificationRow(n) {
  const s = n.sighting;
  return `<article class="${n.read ? '' : 'unread'}"><div class="info"><h3>${escape(n.birdName)} · наблюдение №${s.id}</h3>
    <p>${time(s.sightedAt)} · ${coords(s.location)}</p>
    <small>${n.emailed ? 'Письмо отправлено' : 'Письмо ожидает отправки'}</small></div>
    ${n.read ? '' : button('read','Прочитано',n.id)}</article>`;
}
async function all(path) {
  const items = [];
  for (let index = 0; ; index++) {
    const data = await api(`${path}?page=${index}&size=100&sort=id,asc`);
    items.push(...data.content);
    if (index + 1 >= data.totalPages || !data.content.length) return items;
  }
}
async function show() {
  const request = ++version;
  $('#title').textContent = titles[tab];
  document.title = titles[tab] + ' · Пернатые';
  for (const el of document.querySelectorAll('nav button')) {
    if (el.dataset.tab === tab) el.setAttribute('aria-current','page');
    else el.removeAttribute('aria-current');
  }
  $('#filters').hidden = tab !== 'birds';
  $('#newBird').hidden = !canEdit();
  $('#tools').innerHTML = tab === 'sightings' ? button('mine',mine ? 'Показать все' : 'Только мои') :
    tab === 'notifications' ? button('refresh','Обновить') :
    tab === 'subscriptions' ? '<p class="muted">Уведомления о новых наблюдениях придут в раздел «Уведомления» и на ' + escape(me.email) + '.</p>' : '';
  $('#paging').replaceChildren();
  list.innerHTML = '<p class="empty">Загрузка…</p>';
  try {
    const params = new URLSearchParams({page,size:10});
    const search = $('#filters').elements.commonName.value.trim();
    if (tab === 'birds' && search) params.set('commonName', search);
    if (tab === 'sightings') {
      params.set('sort','sightedAt,desc');
      if (mine) params.set('userId',me.id);
    }
    const [data, catalog, subs] = await Promise.all([
      api(tab + '?' + params),
      tab === 'sightings' || tab === 'subscriptions' ? all('birds') : null,
      tab === 'birds' ? all('subscriptions') : null
    ]);
    if (version !== request) return;
    if (page && !data.content.length) { page--; return show(); }
    if (catalog || tab === 'birds') birds = new Map((catalog || data.content).map(b => [b.id,b]));
    if (subs || tab === 'subscriptions') subscriptions = new Map((subs || data.content).map(s => [s.birdId,s]));
    if (tab === 'sightings') sightings = new Map(data.content.map(s => [s.id,s]));
    const renderer = {birds:birdRow, sightings:sightingRow, notifications:notificationRow,
      subscriptions:s => birds.has(s.birdId) ? birdRow(birds.get(s.birdId)) :
        `<article>Вид №${s.birdId} удалён ${button('subscribe','Отписаться',s.birdId)}</article>`};
    const hints = {birds:search ? 'Ничего не найдено. Измените запрос.' : 'Птиц пока нет в каталоге.',
      sightings:'Пока нет наблюдений. Добавьте первое.', subscriptions:'Выберите птицу в каталоге и нажмите «Подписаться».',
      notifications:'Здесь появятся новые наблюдения за птицами из ваших подписок.'};
    list.innerHTML = data.content.map(renderer[tab]).join('') || `<p class="empty">${hints[tab]}</p>`;
    if (data.totalPages > 1) $('#paging').innerHTML = (page ? button('prev','Назад') : '') +
      `<span>${page+1} из ${data.totalPages}</span>` + (page+1 < data.totalPages ? button('next','Далее') : '');
  } catch (error) {
    if (request === version) list.innerHTML = `<p class="empty">${escape(error.message)} ${button('refresh','Повторить')}</p>`;
  }
}
async function updateCount() {
  if (!me || document.hidden) return;
  const access = token;
  try {
    const count = await api('notifications/unread-count');
    if (access !== token) return;
    const value = count ? String(count) : '';
    if (value !== $('#count').textContent && tab === 'notifications' && !dialog.open) show();
    $('#count').textContent = value;
  } catch (error) { if (!me) toast(error.message); }
}
setInterval(updateCount, 12000);
document.addEventListener('visibilitychange', updateCount);
$('#filters').onsubmit = e => {
  e.preventDefault();
  const input = e.target.elements.commonName;
  if (input.value.trim().length === 1) return toast('Введите хотя бы две буквы.');
  page = 0; show();
};
language.onchange = () => { page = 0; show(); };

function openForm(title, content, submit, label = 'Сохранить') {
  $('#modalTitle').textContent = title;
  $('#fields').innerHTML = content;
  $('#editor .error').textContent = '';
  const save = $('#editor .primary');
  save.textContent = label;
  save.hidden = !submit;
  save.disabled = false;
  editor.onsubmit = async event => {
    event.preventDefault();
    if (!submit || save.disabled) return;
    save.disabled = true;
    try {
      await submit(Object.fromEntries(new FormData(editor)));
      dialog.close();
      await show();
      updateCount();
    } catch (error) {
      if (dialog.open) $('#editor .error').textContent = error.message;
      else toast(error.message);
    } finally { save.disabled = false; }
  };
  if (!dialog.open) dialog.showModal();
}
const field = (label,name,value,options='') =>
  `<label>${label}<input name="${name}" value="${escape(value)}" ${options}></label>`;
const localTime = d => new Date(d.getTime()-d.getTimezoneOffset()*60000).toISOString().slice(0,16);

async function record(id, original) {
  const options = await all('birds');
  if (!options.length) return toast('Сначала добавьте птицу в каталог.');
  const when = localTime(original ? fromApi(original.sightedAt) : new Date());
  openForm(original ? 'Изменить наблюдение' : 'Новое наблюдение',
    `<label>Вид птицы<select name="birdId" required><option value="">Выберите вид</option>${options.map(b =>
      `<option value="${b.id}" ${b.id === id ? 'selected' : ''}>${escape(b.commonName || b.scientificName)}</option>`
    ).join('')}</select></label>` +
    field('Дата и время','sightedAt',when,`type="datetime-local" required max="${localTime(new Date())}"`) +
    '<p class="muted">Координаты необязательны. Их увидят другие наблюдатели.</p>' +
    field('Широта','latitude',original?.location?.latitude,'type="number" step="any" min="-90" max="90"') +
    field('Долгота','longitude',original?.location?.longitude,'type="number" step="any" min="-180" max="180"'),
    async data => {
      if (!!data.latitude !== !!data.longitude) throw Error('Заполните обе координаты или оставьте обе пустыми.');
      const location = data.latitude ? {latitude:+data.latitude, longitude:+data.longitude} : null;
      const sightedAt = new Date(data.sightedAt).toISOString().slice(0,19);
      await api(original ? 'sightings/'+original.id : 'sightings',original ? 'PUT' : 'POST',
        {userId:original?.userId || me.id,birdId:+data.birdId,sightedAt,location});
      tab = 'sightings'; page = 0;
      toast(original ? 'Наблюдение изменено' : 'Наблюдение добавлено');
    });
}

function details(id) {
  const b = birds.get(id);
  openForm(b.commonName || b.scientificName, `<i lang="la">${escape(b.scientificName)}</i>
    <p>${escape(b.description)}</p>` + [
      ['Семейство', b.family],['Места обитания', b.typicalHabitat],['Питание', b.diet],
      ['Размах крыльев',b.averageWingspan && b.averageWingspan+' см'],
      ['Масса',b.averageWeight && b.averageWeight+' г'], ['Охранный статус',statuses[b.conservationStatus]]
    ].filter(([,v])=>v).map(([k,v])=>`<p><b>${k}</b><br>${escape(v)}</p>`).join('') +
    (canEdit() ? `<div class="actions">${button('bird','Изменить',id)}${button('deleteBird','Удалить вид',id,'danger')}</div>` : ''));
}
async function editBird(id) {
  const b = birds.get(id) || {};
  const code = language.value;
  let translation = {};
  if (id) {
    const versions = await api(`birds/${id}/translations`);
    translation = versions.find(v => v.languageCode === code) || {};
  }
  openForm(`${id ? 'Изменить вид' : 'Новый вид'} · ${code.toUpperCase()}`,
    field('Название','commonName',translation.commonName,'minlength="2" maxlength="100" required') +
    field('Научное название','scientificName',b.scientificName,'required pattern="[A-Z][a-z]+ [a-z]+" placeholder="Parus major" maxlength="150"') +
    field('Семейство','family',b.family,'maxlength="100"') +
    `<label>Охранный статус<select name="conservationStatus">${Object.entries(statuses).map(([key,v]) =>
      `<option value="${key}" ${key === b.conservationStatus ? 'selected':''}>${v}</option>`).join('')}</select></label>` +
    field('Место обитания','typicalHabitat',translation.typicalHabitat,'maxlength="200"') +
    field('Питание','diet',translation.diet,'maxlength="200"') +
    field('Размах крыльев, см','averageWingspan',b.averageWingspan,'type="number" min=".1" max="500" step="any"') +
    field('Масса, г','averageWeight',b.averageWeight,'type="number" min=".1" max="50000" step="any"') +
    field('Ссылка на изображение','imageUrl',b.imageUrl,'type="url" pattern="https?://.+" maxlength="500"') +
    `<label>Описание<textarea name="description" rows="3" maxlength="1000">${escape(translation.description)}</textarea></label>`,
    async data => {
      for (const key of ['averageWingspan','averageWeight']) data[key] = data[key] ? +data[key] : null;
      if (!data.imageUrl) data.imageUrl = null;
      await api(id ? 'birds/'+id : 'birds',id ? 'PUT' : 'POST',data);
      toast('Изменения сохранены');
    });
}

document.addEventListener('click', async event => {
  const el = event.target.closest('button');
  if (!el || !me) return;
  if (el.dataset.tab) {
    tab = el.dataset.tab; page = 0;
    await show();
    return;
  }
  const action = el.dataset.action;
  if (!action) return;
  const key = el.dataset.id, id = Number(key);
  el.disabled = true;
  try {
    switch (action) {
      case 'close': return dialog.close();
      case 'record': return await record(id);
      case 'edit': return await record(sightings.get(id).birdId,sightings.get(id));
      case 'details': return details(id);
      case 'bird': return await editBird(id);
      case 'deleteBird':
      case 'remove': {
        const isBird = action === 'deleteBird';
        return openForm(isBird ? 'Удалить вид?' : 'Удалить наблюдение?',
          '<p>Отменить действие не получится.</p>',async () => {
            await api((isBird ? 'birds/' : 'sightings/')+id,'DELETE');
            toast('Запись удалена');
          },'Удалить');
      }
      case 'subscribe': {
        const sub = subscriptions.get(id);
        if (sub) await api('subscriptions/' + sub.id,'DELETE');
        else await api('subscriptions','POST',{birdId:id});
        toast(sub ? 'Подписка отменена' : 'Подписка оформлена. Уведомления придут на почту.');
        break;
      }
      case 'read': await api('notifications/'+encodeURIComponent(key)+'/read','PATCH'); break;
      case 'mine': mine = !mine; page = 0; break;
      case 'prev': page--; break;
      case 'next': page++; break;
    }
    await show();
    updateCount();
  } catch (error) {
    if (dialog.open) $('#editor .error').textContent = error.message;
    else toast(error.message);
  } finally { el.disabled = false; }
});
if (token) enter().catch(error => toast(error.message));
