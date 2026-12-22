package com.food.trace.service;

import com.food.trace.domain.entity.CompanyRegistry;

import java.util.List;

public interface WorkflowService {
    CompanyRegistry submitApplication(String companyName, String jsonData, Integer initiatorId);
    CompanyRegistry submitBatchModify(Integer traceRecordId, String jsonData, Integer initiatorId);
    CompanyRegistry submitBatchModifyDirect(Integer batchId, String jsonData, Integer initiatorId);
    CompanyRegistry submitSupplyChainApply(Integer initiatorId, String jsonData);
    CompanyRegistry submitBatchCreate(Integer initiatorId, String jsonData);

    List<CompanyRegistry> getMyApplications(Integer initiatorId);
    List<CompanyRegistry> getPendingAudit();
    List<CompanyRegistry> getPendingSuperAudit();
    List<CompanyRegistry> getPendingAuditByType(String enterpriseType);
    List<CompanyRegistry> getPendingSuperAuditByType(String enterpriseType);

    List<CompanyRegistry> getPendingSupplyChainAuditByType(String enterpriseType);
    List<CompanyRegistry> getPendingSuperSupplyChainAuditByType(String enterpriseType);
    List<CompanyRegistry> getPendingBatchCreateAuditByType(String enterpriseType);
    List<CompanyRegistry> getPendingSuperBatchCreateAuditByType(String enterpriseType);

    CompanyRegistry getApplicationDetail(Integer id);
    void auditApprove(Integer id, Integer auditorId);
    void auditReject(Integer id, Integer auditorId);
    void superAuditApprove(Integer id, Integer superAuditorId);
    void superAuditReject(Integer id, Integer superAuditorId);
    void cancelApplication(Integer id, Integer initiatorId);

    List<CompanyRegistry> getPendingBatchAuditByType(String enterpriseType);
    List<CompanyRegistry> getPendingSuperBatchAuditByType(String enterpriseType);
    List<CompanyRegistry> getPendingCodeAuditByType(String enterpriseType);
    List<CompanyRegistry> getPendingSuperCodeAuditByType(String enterpriseType);
}