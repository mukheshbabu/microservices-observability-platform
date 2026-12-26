// Thin wrapper around the gateway API. Every path is relative ("/api/..."),
// so it works both in dev (Vite proxy) and in prod (nginx proxy) without
// knowing the gateway's real address.

const BASE = '/api';

/**
 * Raised for any non-2xx response. Carries the HTTP status plus the best
 * human-readable message we can extract from the backend's JSON error body
 * (order-service returns e.g. {"error":"user not found"} on 400 and
 * {"error":"dependency unavailable","service":"..."} on 502).
 */
export class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
  }
}

async function request(path, options = {}) {
  let res;
  try {
    res = await fetch(BASE + path, {
      headers: { 'Content-Type': 'application/json' },
      ...options,
    });
  } catch (networkErr) {
    // fetch itself failed (server unreachable, DNS, CORS, etc.)
    throw new ApiError(0, 'Cannot reach the server. Is the stack running?');
  }

  // 204 or empty body -> nothing to parse
  const text = await res.text();
  const data = text ? safeJson(text) : null;

  if (!res.ok) {
    throw new ApiError(res.status, messageFor(res.status, data));
  }
  return data;
}

function safeJson(text) {
  try {
    return JSON.parse(text);
  } catch {
    return { raw: text };
  }
}

function messageFor(status, data) {
  const backendMsg = data && (data.error || data.message);
  if (status === 400) {
    return backendMsg ? capitalize(backendMsg) : 'Invalid request.';
  }
  if (status === 402) {
    return backendMsg ? capitalize(backendMsg) : 'Payment declined.';
  }
  if (status === 502) {
    const svc = data && data.service ? ` (${data.service})` : '';
    return `A dependency is currently unavailable${svc}. Please try again.`;
  }
  if (status === 404) {
    return backendMsg ? capitalize(backendMsg) : 'Not found.';
  }
  return backendMsg ? capitalize(backendMsg) : `Request failed (HTTP ${status}).`;
}

function capitalize(s) {
  return s.charAt(0).toUpperCase() + s.slice(1);
}

export const api = {
  getProducts: () => request('/products'),
  getUsers: () => request('/users'),
  getOrders: () => request('/orders'),
  createOrder: (userId, productId, quantity) =>
    request('/orders', {
      method: 'POST',
      body: JSON.stringify({ userId, productId, quantity }),
    }),
};
