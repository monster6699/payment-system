import http from './index'

export function createOrder(data) {
  return http.post('/order/create', data)
}

export function queryOrder(orderNo) {
  return http.get('/order/query', { params: { orderNo } })
}

export function listOrders(params) {
  return http.get('/order/list', { params })
}

export function cancelOrder(orderNo) {
  return http.post('/order/cancel', null, { params: { orderNo } })
}
