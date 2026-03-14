import http from './index'

export function createPay(data) {
  return http.post('/pay/create', data)
}

export function getPayStatus(orderNo) {
  return http.get('/pay/status', { params: { orderNo } })
}

export function mockCallback(orderNo) {
  return http.post('/pay/mock-callback', null, { params: { orderNo } })
}
