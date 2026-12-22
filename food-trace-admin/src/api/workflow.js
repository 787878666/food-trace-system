import request from './request'

export function submitApplication(params) {
  return request.post('/workflow/apply', null, { params })
}

export function submitBatchModify(data) {
  return request.post('/workflow/batch-apply', null, { params: data })
}

export function getBatchDetail(id) {
  return request.get('/product-batch/detail/' + id)
}

export function getMyApplications() {
  return request.get('/workflow/my-applications')
}

export function getPendingAudit() {
  return request.get('/workflow/pending-audit')
}

export function getPendingSuperAudit() {
  return request.get('/workflow/pending-super-audit')
}

export function getPendingAuditByType(enterpriseType) {
  return request.get('/workflow/pending-audit-by-type', { params: { enterpriseType } })
}

export function getPendingSuperAuditByType(enterpriseType) {
  return request.get('/workflow/pending-super-audit-by-type', { params: { enterpriseType } })
}

export function getApplicationDetail(id) {
  return request.get('/workflow/detail/' + id)
}

export function auditApprove(id) {
  return request.post('/workflow/audit-approve', null, { params: { id } })
}

export function auditReject(id) {
  return request.post('/workflow/audit-reject', null, { params: { id } })
}

export function superAuditApprove(id) {
  return request.post('/workflow/super-audit-approve', null, { params: { id } })
}

export function superAuditReject(id) {
  return request.post('/workflow/super-audit-reject', null, { params: { id } })
}

export function cancelApplication(id) {
  return request.post('/workflow/cancel', null, { params: { id } })
}

export function submitBatchModifyDirect(params) {
  return request.post('/workflow/batch-modify-direct', null, { params: params })
}
export function getPendingBatchAuditByType(enterpriseType) {
  return request.get('/workflow/pending-batch-audit-by-type', { params: { enterpriseType } })
}
export function getPendingSuperBatchAuditByType(enterpriseType) {
  return request.get('/workflow/pending-super-batch-audit-by-type', { params: { enterpriseType } })
}
export function getPendingCodeAuditByType(enterpriseType) {
  return request.get('/workflow/pending-code-audit-by-type', { params: { enterpriseType } })
}
export function getPendingSuperCodeAuditByType(enterpriseType) {
  return request.get('/workflow/pending-super-code-audit-by-type', { params: { enterpriseType } })
}
export function submitSupplyChainApply(params) {
  return request.post('/workflow/supply-chain-apply', null, { params })
}
export function getPendingSupplyChainAuditByType(enterpriseType) {
  return request.get('/workflow/pending-supply-chain-audit-by-type', { params: { enterpriseType } })
}
export function getPendingSuperSupplyChainAuditByType(enterpriseType) {
  return request.get('/workflow/pending-super-supply-chain-audit-by-type', { params: { enterpriseType } })
}
export function submitBatchCreate(params) {
  return request.post('/workflow/batch-create', null, { params })
}
export function getPendingBatchCreateAuditByType(enterpriseType) {
  return request.get('/workflow/pending-batch-create-audit-by-type', { params: { enterpriseType } })
}
export function getPendingSuperBatchCreateAuditByType(enterpriseType) {
  return request.get('/workflow/pending-super-batch-create-audit-by-type', { params: { enterpriseType } })
}