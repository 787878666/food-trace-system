import request from './request'

export function getBatchPage(params) {
  return request.get('/product-batch/page', { params })
}

export function getBatchDetail(id) {
  return request.get('/product-batch/detail/' + id)
}

export function getBatchesByEnterprise(enterpriseId) {
  return request.get('/product-batch/list-by-enterprise', { params: { enterpriseId } })
}

export function updateBatchDirect(data) {
  return request.post('/product-batch/direct-update', data)
}