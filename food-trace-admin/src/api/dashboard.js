import request from './request'

export function getStats() {
  return request.get('/dashboard/stats')
}

export function getEnterpriseTypeChart() {
  return request.get('/dashboard/enterprise-type-chart')
}

export function getTraceTrend() {
  return request.get('/dashboard/trace-trend')
}
