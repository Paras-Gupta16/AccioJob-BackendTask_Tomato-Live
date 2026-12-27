import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { api, apiBase } from './api';
import './styles.css';

function Field({ label, ...props }) {
  return <label>{label}<input {...props} /></label>;
}

function App() {
  const [token, setToken] = useState(localStorage.getItem('tomato-token') || '');
  const [tab, setTab] = useState('auth');
  const [notice, setNotice] = useState('');
  const [error, setError] = useState('');
  useEffect(() => token ? localStorage.setItem('tomato-token', token) : localStorage.removeItem('tomato-token'), [token]);
  const run = async action => {
    setNotice(''); setError('');
    try { setNotice(await action()); } catch (e) { setError(e.message); }
  };
  return <div className="app">
    <header><h1>Tomato Live</h1><button onClick={() => setToken('')}>Logout</button></header>
    <nav>{['auth', 'orders', 'rider', 'tracking', 'support', 'payment'].map(t =>
      <button className={tab === t ? 'active' : ''} key={t} onClick={() => setTab(t)}>{t}</button>)}</nav>
    {notice && <pre className="success">{typeof notice === 'string' ? notice : JSON.stringify(notice, null, 2)}</pre>}
    {error && <div className="error">{error}</div>}
    {tab === 'auth' && <Auth token={token} setToken={setToken} run={run} />}
    {tab === 'orders' && <Orders token={token} run={run} />}
    {tab === 'rider' && <Rider token={token} run={run} />}
    {tab === 'tracking' && <Tracking token={token} run={run} />}
    {tab === 'support' && <Support token={token} run={run} />}
    {tab === 'payment' && <Payment run={run} />}
  </div>;
}

function Auth({ token, setToken, run }) {
  const [role, setRole] = useState('customer');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [phoneNo, setPhoneNo] = useState('');
  const [password, setPassword] = useState('');
  const [bootstrapToken, setBootstrapToken] = useState('');
  const register = () => run(() => role === 'admin'
    ? api('/app/admin/bootstrap', { method: 'POST', body: { name, email, phoneNo, password },
        headers: { 'X-Admin-Bootstrap-Token': bootstrapToken } })
    : api(`/app/${role}/register`, { method: 'POST', body: { name, email, phoneNo, password } }));
  const login = () => run(async () => {
    const data = await api('/app/api/login', { method: 'POST', body: { username: email, password } });
    setToken(data.JwtToken);
    return 'Logged in';
  });
  const profile = () => run(() => api(`/app/${role}/profile`, { token }));
  return <section><h2>Authentication</h2>
    <label>Role<select value={role} onChange={e => setRole(e.target.value)}>{['customer','restaurant','rider','admin'].map(r => <option key={r}>{r}</option>)}</select></label>
    <Field label="Name" value={name} onChange={e => setName(e.target.value)} />
    <Field label="Email" value={email} onChange={e => setEmail(e.target.value)} />
    <Field label="Phone" value={phoneNo} onChange={e => setPhoneNo(e.target.value)} />
    <Field label="Password" type="password" value={password} onChange={e => setPassword(e.target.value)} />
    {role === 'admin' && <Field label="Admin bootstrap token" type="password" value={bootstrapToken} onChange={e => setBootstrapToken(e.target.value)} />}
    <div className="buttons"><button onClick={register}>Register</button><button onClick={login}>Login</button><button onClick={profile}>Profile</button></div>
  </section>;
}

function Orders({ token, run }) {
  const [restaurantId, setRestaurantId] = useState('restaurant-1');
  const [items, setItems] = useState('Pizza');
  const [totalAmount, setTotalAmount] = useState('499');
  const [orderId, setOrderId] = useState('');
  const [status, setStatus] = useState('ACCEPTED');
  const create = () => run(() => api('/api/orders', { method: 'POST', token,
    body: { restaurantId, items: items.split(',').map(x => x.trim()).filter(Boolean), totalAmount: Number(totalAmount) },
    headers: { 'Idempotency-Key': crypto.randomUUID() } }));
  const change = () => run(() => api(`/api/orders/${orderId}/status`, { method: 'PATCH', token, body: { status } }));
  return <section><h2>Orders</h2>
    <Field label="Restaurant ID" value={restaurantId} onChange={e => setRestaurantId(e.target.value)} />
    <Field label="Items (comma separated)" value={items} onChange={e => setItems(e.target.value)} />
    <Field label="Total" type="number" value={totalAmount} onChange={e => setTotalAmount(e.target.value)} />
    <button onClick={create}>Create order</button>
    <Field label="Order ID" value={orderId} onChange={e => setOrderId(e.target.value)} />
    <label>Status<select value={status} onChange={e => setStatus(e.target.value)}>{['ACCEPTED','READY','PICKED_UP','DELIVERED','CANCELLED'].map(s => <option key={s}>{s}</option>)}</select></label>
    <button onClick={change}>Change status</button>
  </section>;
}

function Rider({ token, run }) {
  const [longitude, setLongitude] = useState('77.5946');
  const [latitude, setLatitude] = useState('12.9716');
  const [orderId, setOrderId] = useState('');
  const ping = () => run(() => api('/api/riders/location', { method: 'POST', token, body: { longitude: Number(longitude), latitude: Number(latitude) } }));
  const accept = () => run(() => api(`/api/dispatch/orders/${orderId}/accept`, { method: 'POST', token }));
  const locate = () => navigator.geolocation?.getCurrentPosition(p => {
    setLatitude(String(p.coords.latitude)); setLongitude(String(p.coords.longitude));
  });
  return <section><h2>Rider</h2>
    <Field label="Longitude" value={longitude} onChange={e => setLongitude(e.target.value)} />
    <Field label="Latitude" value={latitude} onChange={e => setLatitude(e.target.value)} />
    <div className="buttons"><button onClick={locate}>Use my location</button><button onClick={ping}>Send ping</button></div>
    <Field label="Order ID" value={orderId} onChange={e => setOrderId(e.target.value)} />
    <button onClick={accept}>Accept dispatch offer</button>
  </section>;
}

function Tracking({ token, run }) {
  const [orderId, setOrderId] = useState('');
  const [streamText, setStreamText] = useState('');
  const [controller, setController] = useState(null);
  const snapshot = () => run(() => api(`/api/tracking/${orderId}`, { token }));
  const stop = () => controller?.abort();
  const stream = async () => {
    stop();
    const next = new AbortController();
    setController(next);
    setStreamText('');
    try {
      const response = await fetch(apiBase + `/api/tracking/${orderId}/stream`, {
        headers: { Authorization: `Bearer ${token}` }, signal: next.signal,
      });
      if (!response.ok) throw new Error(`HTTP ${response.status}`);
      const reader = response.body.getReader();
      const decoder = new TextDecoder();
      while (true) {
        const { done, value } = await reader.read();
        if (done) break;
        setStreamText(t => t + decoder.decode(value));
      }
    } catch (e) { if (e.name !== 'AbortError') setStreamText(e.message); }
  };
  return <section><h2>Tracking</h2>
    <Field label="Order ID" value={orderId} onChange={e => setOrderId(e.target.value)} />
    <div className="buttons"><button onClick={snapshot}>Snapshot</button><button onClick={stream}>Start stream</button><button onClick={stop}>Stop</button></div>
    {streamText && <pre>{streamText}</pre>}
  </section>;
}

function Support({ token, run }) {
  const [orderId, setOrderId] = useState('');
  const [question, setQuestion] = useState('Where is my order?');
  const ask = () => run(() => api('/api/support/ask', { method: 'POST', token, body: { orderId, question } }));
  return <section><h2>Support</h2>
    <Field label="Order ID" value={orderId} onChange={e => setOrderId(e.target.value)} />
    <Field label="Question" value={question} onChange={e => setQuestion(e.target.value)} />
    <button onClick={ask}>Ask</button>
  </section>;
}

async function hmacSha256(secret, payload) {
  const key = await crypto.subtle.importKey('raw', new TextEncoder().encode(secret), { name: 'HMAC', hash: 'SHA-256' }, false, ['sign']);
  const signature = await crypto.subtle.sign('HMAC', key, new TextEncoder().encode(payload));
  let binary = '';
  new Uint8Array(signature).forEach(b => binary += String.fromCharCode(b));
  return btoa(binary);
}

function Payment({ run }) {
  const [eventId, setEventId] = useState('');
  const [orderId, setOrderId] = useState('');
  const [status, setStatus] = useState('succeeded');
  const send = () => run(async () => {
    const secret = import.meta.env.VITE_PAYMENT_WEBHOOK_SECRET;
    if (!secret) throw new Error('VITE_PAYMENT_WEBHOOK_SECRET is not configured');
    const payload = `${eventId}:${orderId}:${status}`;
    const signature = await hmacSha256(secret, payload);
    await api('/api/payments/webhook', { method: 'POST', body: { eventId, orderId, status },
      headers: { 'X-Payment-Signature': signature } });
    return 'Webhook accepted';
  });
  return <section><h2>Demo payment webhook</h2>
    <div className="warning">Demo secret is browser-visible. Never use a production webhook secret here.</div>
    <Field label="Event ID" value={eventId} onChange={e => setEventId(e.target.value)} />
    <Field label="Order ID" value={orderId} onChange={e => setOrderId(e.target.value)} />
    <label>Status<select value={status} onChange={e => setStatus(e.target.value)}><option>succeeded</option><option>failed</option></select></label>
    <button onClick={send}>Send signed webhook</button>
  </section>;
}

createRoot(document.getElementById('root')).render(<App />);
