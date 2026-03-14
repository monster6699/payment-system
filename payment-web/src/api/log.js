import http from './index'

export function listLogs(params) {
  return http.get('/log/list', { params })
}
