import request from './request'

export function getSupplyChainPage(params) {
  return request.get('/supply-chain/page', { params })
}

export function getSupplyChainById(id) {
  return request.get('/supply-chain/' + id)
}

export function getUpstream(params) {
  return request.get('/supply-chain/upstream', { params })
}

export function getDownstream(params) {
  return request.get('/supply-chain/downstream', { params })
}

export function addSupplyChain(data) {
  return request.post('/supply-chain/add', data)
}

export function updateSupplyChain(data) {
  return request.post('/supply-chain/update', data)
}

export function deleteSupplyChain(id) {
  return request.post('/supply-chain/delete', null, { params: { id } })
}