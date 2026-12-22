import request from './request'

export function getEnterprisePage(params) {
  return request.get('/enterprise/page', { params })
}

export function getEnterpriseById(id) {
  return request.get('/enterprise/' + id)
}

export function getEnterpriseAll() {
  return request.get('/enterprise/all')
}

export function addEnterprise(data) {
  return request.post('/enterprise/add', data)
}

export function updateEnterprise(data) {
  return request.post('/enterprise/update', data)
}

export function deleteEnterprise(id) {
  return request.post('/enterprise/delete', null, { params: { id } })
}

export function updateEnterpriseStatus(data) {
  return request.post('/enterprise/update-status', data)
 }

export function getEnterpriseList() {
  return request.get('/enterprise/list')
}

export function getEnterpriseListByType(enterpriseType) {
  return request.get('/enterprise/list-by-type', { params: { enterpriseType } })
}
export function uploadLicense(formData) {
  return request.post('/enterprise/upload-license', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
