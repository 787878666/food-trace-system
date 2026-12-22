import request from './request'

export function createTraceRecord(data) {
  return request.post('/trace/record/create', data)
}

export function getRecordPage(params) {
  return request.get('/trace/record/page', { params })
}

export function getRecordById(id) {
  return request.get('/trace/record/' + id)
}

export function getTraceChain(traceCode) {
  return request.get('/trace/record/chain/' + traceCode)
}

export function generateTraceCode(productName) {
  return request.post('/trace/code/generate', null, { params: { productName } })
}

export function queryByTraceCode(code) {
  return request.get('/trace/code/query/' + code)
}

export function updateRecord(data) {
  return request.post('/trace/record/update', data)
}

export function deleteRecord(id) {
  return request.post('/trace/record/delete', null, { params: { id } })
}

export function getCodePage(params) {
  return request.get('/trace/code/page', { params })
}

export function directUpdateRecord(data) {
  return request.post('/trace/record/direct-update', data)
}