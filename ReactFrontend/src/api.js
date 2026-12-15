const API_BASE = '/api'

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: {
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...options.headers,
    },
  })

  if (!response.ok) {
    let message = `Request failed (${response.status})`
    try {
      const body = await response.json()
      message = body.message || body.error || body.detail || message
    } catch {
      // The gateway or service may return an empty or non-JSON error body.
    }
    throw new Error(message)
  }

  if (response.status === 204) return null
  const text = await response.text()
  return text ? JSON.parse(text) : null
}

export const api = {
  sellers: {
    list: () => request('/sellers'),
    get: (id) => request(`/sellers/${id}`),
    create: (body) => request('/sellers', { method: 'POST', body: JSON.stringify(body) }),
    update: (id, body) => request(`/sellers/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
    delete: (id) => request(`/sellers/${id}`, { method: 'DELETE' }),
  },
  products: {
    list: () => request('/products'),
    get: (id) => request(`/products/${id}`),
    bySeller: (sellerId) => request(`/products/seller/${sellerId}`),
    create: (body) => request('/products', { method: 'POST', body: JSON.stringify(body) }),
    update: (id, body) => request(`/products/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
    delete: (id) => request(`/products/${id}`, { method: 'DELETE' }),
  },
  customers: {
    list: () => request('/customers'),
    get: (id) => request(`/customers/${id}`),
    create: (body) => request('/customers', { method: 'POST', body: JSON.stringify(body) }),
    update: (id, body) => request(`/customers/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
    delete: (id) => request(`/customers/${id}`, { method: 'DELETE' }),
  },
  orders: {
    list: () => request('/orders'),
    get: (id) => request(`/orders/${id}`),
    byCustomer: (customerId) => request(`/orders/customer/${customerId}`),
    create: (body) => request('/orders', { method: 'POST', body: JSON.stringify(body) }),
    updateStatus: (id, status) =>
      request(`/orders/${id}/status?status=${encodeURIComponent(status)}`, { method: 'PUT' }),
    cancel: (id) => request(`/orders/${id}/cancel`, { method: 'PUT' }),
    delete: (id) => request(`/orders/${id}`, { method: 'DELETE' }),
  },
}
