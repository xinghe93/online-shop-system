import request from './request'

// ===== Product =====
export function fetchProducts(params) {
  return request.get('/products', { params })
}

export function fetchProductDetail(id) {
  return request.get('/products/detail', { params: { id } })
}

// ===== Auth =====
export function login(data) {
  return request.post('/user/login', data)
}

export function register(data) {
  return request.post('/user/register', data)
}

export function logout() {
  return request.post('/user/logout')
}

export function fetchCurrentUser() {
  return request.get('/user/me')
}

// ===== Cart =====
export function fetchCart(params) {
  return request.get('/cart/list', { params })
}

export async function fetchCartCount() {
  const res = await request.get('/cart/list', { params: { page: 1, pageSize: 1 } })
  return {
    ...res,
    data: res.data?.page?.total || 0
  }
}

export function addToCart(data) {
  return request.post('/cart/add', data)
}

export function updateCart(data) {
  return request.post('/cart/update', data)
}

export function deleteCartItem(cartItemId) {
  return request.post('/cart/delete', { cartItemId })
}

// ===== Order =====
export function submitOrder(data) {
  return request.post('/order/submit', data)
}

export function fetchOrders(params) {
  return request.get('/order/list', { params })
}
