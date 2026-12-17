import assert from 'node:assert/strict';
import { randomUUID } from 'node:crypto';
import { setTimeout as sleep } from 'node:timers/promises';

const base = process.env.BASE_URL || 'http://127.0.0.1:8080/api/';
const mail = process.env.MAIL_URL || 'http://127.0.0.1:8025/';
const suffix = randomUUID().slice(0,8);
const password = randomUUID();
async function request(path, {token, method = 'GET', body, status, language = 'ru'} = {}) {
  const headers = {'Accept-Language':language};
  if (token) headers.Authorization = 'Bearer ' + token;
  if (body) headers['Content-Type'] = 'application/json';
  const res = await fetch(base + path, {headers, method, body:JSON.stringify(body), signal:AbortSignal.timeout(10000)});
  assert.ok(status ? res.status === status : res.ok, `${method} ${path} returned ${res.status}`);
  if (!res.ok || res.status === 204) return;
  return res.json();
}
async function waitFor(description, check, attempts = 45) {
  let reason;
  for (let i=0; i<attempts; i++) {
    try { const result = await check(); if (result) return result; } catch (e) { reason = e.message; }
    await sleep(2000);
  }
  throw Error(`Timed out waiting for ${description}. ${reason || ''}`);
}
async function account(prefix) {
  const username = prefix + suffix;
  const email = username+'@example.test';
  const user = await request('auth/register',{method:'POST',body:{username,password,email}});
  const {access_token:token} = await request('auth/login',{method:'POST',body:{username,password}});
  assert.equal((await request('users/'+user.id,{token})).email,email);
  return {id:user.id,token,email};
}
await waitFor('gateway', async () => (await (await fetch(base)).text()).includes('Пернатые'), 90);
await waitFor('user service', async () => [401,403].includes((await fetch(base+'users/1')).status));
const subscriber = await account('subscriber');
const observer = await account('observer');
const token = subscriber.token;
const catalog = await waitFor('demo birds',async () => (await request('birds',{token})).content);
const bird = catalog.find(b => b.scientificName === 'Parus major');
assert.equal(bird.commonName,'Большая синица');
assert.equal((await request('birds/'+bird.id,{token,language:'en'})).commonName,'Great tit');
await waitFor('subscription service', () => request('subscriptions',{token}));
await waitFor('sighting service', () => request('sightings',{token}));
const create = {token,method:'POST',body:{birdId:bird.id}};
const sub = await request('subscriptions',{...create,status:201});
assert.equal(sub.userId,subscriber.id);
await request('subscriptions',{...create,status:409});
await request('subscriptions',{...create,body:{birdId:bird.id,userId:observer.id},status:403});
await request('subscriptions/'+sub.id,{token:observer.token,method:'DELETE',status:403});
assert.equal((await request('subscriptions',{token:observer.token})).content.length,0);
console.log('Registration, JWT, translations, subscription uniqueness and ownership OK');
const sight = {token:observer.token,method:'POST',body:{userId:observer.id,birdId:bird.id,
  sightedAt:'2025-03-21T11:00:00',location:{latitude:53.9,longitude:27.56}}};
await request('sightings',{...sight,body:{...sight.body,location:{latitude:101,longitude:27}},status:400});
const record = await request('sightings',sight);
const item = await waitFor('RabbitMQ delivery and email',async () =>
  (await request('notifications',{token})).content.find(n => n.sighting.id === record.id && n.emailed));
assert.equal(await request('notifications/unread-count',{token}),1);
assert.equal(await request('notifications/unread-count',{token:observer.token}),0);
await request('notifications/'+item.id+'/read',{token:observer.token,method:'PATCH',status:404});
await request('notifications/'+item.id+'/read',{token,method:'PATCH',status:204});
assert.equal(await request('notifications/unread-count',{token}),0);
const messages = await (await fetch(mail+'api/v1/messages')).json();
assert.ok(messages.messages.some(m => m.To.some(t => t.Address === subscriber.email) && m.Subject.includes(bird.commonName)));
await request('subscriptions/'+sub.id,{token,method:'DELETE'});
assert.equal((await request('subscriptions',{token})).content.length,0);
// Single-account demonstration, using the same UTC minute and optional coordinates as the web form.
const own = await request('subscriptions',{...create,token:observer.token,status:201});
const current = new Date().toISOString().slice(0,16) + ':00';
const ownRecord = await request('sightings',{...sight,body:{...sight.body,location:null,sightedAt:current}});
await waitFor('self-subscription delivery',async () =>
  (await request('notifications',{token:observer.token})).content.some(n => n.sighting.id === ownRecord.id && n.emailed));
assert.equal((await request('notifications',{token})).content.length,1);
await request('subscriptions/'+own.id,{token:observer.token,method:'DELETE'});
await request('sightings/'+ownRecord.id,{token:observer.token,method:'DELETE'});
console.log('Single-account demo with current time and no coordinates OK');
await request('sightings/'+record.id,{token,method:'DELETE',status:403});
await request('sightings/'+record.id,{token:observer.token,method:'DELETE'});
console.log('Sighting, RabbitMQ, MongoDB, SMTP, private read receipts and unsubscribe OK');
