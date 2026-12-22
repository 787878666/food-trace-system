package com.food.trace.controller;

import com.food.trace.common.R;
import com.food.trace.common.UserContext;
import com.food.trace.domain.entity.CompanyRegistry;
import com.food.trace.service.WorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workflow")
public class WorkflowController {

    @Autowired
    private WorkflowService workflowService;

    @PostMapping("/apply")
    public R apply(@RequestParam String companyName,
                   @RequestParam(required = false) String address,
                   @RequestParam(required = false) String licenseNo,
                   @RequestParam(required = false) String legalPerson,
                   @RequestParam(required = false) String phone,
                   @RequestParam(required = false) String enterpriseType) {
        if (!UserContext.isEnterprise() && !UserContext.isUser()) return R.error("无权限");
        java.util.Map<String, String> jsonMap = new java.util.HashMap<>();
        jsonMap.put("enterpriseType", enterpriseType != null ? enterpriseType : "");
        jsonMap.put("address", address != null ? address : "");
        jsonMap.put("licenseNo", licenseNo != null ? licenseNo : "");
        jsonMap.put("legalPerson", legalPerson != null ? legalPerson : "");
        jsonMap.put("phone", phone != null ? phone : "");
        String jsonData = com.alibaba.fastjson.JSON.toJSONString(jsonMap);
        Integer userId = UserContext.getCurrentUser().getId();
        CompanyRegistry cr = workflowService.submitApplication(companyName, jsonData, userId);
        return R.ok("申请已提交").put("data", cr);
    }

    @PostMapping("/batch-apply")
    public R batchApply(@RequestParam Integer traceRecordId,
                       @RequestParam String jsonData) {
        if (!UserContext.isEnterprise()) return R.error("无权限");
        Integer userId = UserContext.getCurrentUser().getId();
        CompanyRegistry cr = workflowService.submitBatchModify(traceRecordId, jsonData, userId);
        return R.ok("批次修改申请已提交").put("data", cr);
    }

    @GetMapping("/my-applications")
    public R myApplications() {
        if (!UserContext.isEnterprise() && !UserContext.isUser()) return R.error("无权限");
        Integer userId = UserContext.getCurrentUser().getId();
        List<CompanyRegistry> list = workflowService.getMyApplications(userId);
        return R.ok().put("data", list);
    }

    @GetMapping("/pending-audit")
    public R pendingAudit() {
        if (!UserContext.isAuditor()) return R.error("无权限");
        return R.ok().put("data", workflowService.getPendingAudit());
    }

    @GetMapping("/pending-audit-by-type")
    public R pendingAuditByType(@RequestParam String enterpriseType) {
        if (!UserContext.isAuditor() && !UserContext.isSuperAuditor()) return R.error("无权限");
        return R.ok().put("data", workflowService.getPendingAuditByType(enterpriseType));
    }

    @GetMapping("/pending-super-audit")
    public R pendingSuperAudit() {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        return R.ok().put("data", workflowService.getPendingSuperAudit());
    }

    @GetMapping("/pending-super-audit-by-type")
    public R pendingSuperAuditByType(@RequestParam String enterpriseType) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        return R.ok().put("data", workflowService.getPendingSuperAuditByType(enterpriseType));
    }

    @GetMapping("/detail/{id}")
    public R detail(@PathVariable Integer id) {
        CompanyRegistry cr = workflowService.getApplicationDetail(id);
        if (cr != null) return R.ok().put("data", cr);
        return R.error("申请不存在");
    }

    @PostMapping("/audit-approve")
    public R auditApprove(@RequestParam Integer id) {
        if (!UserContext.isAuditor()) return R.error("无权限");
        workflowService.auditApprove(id, UserContext.getCurrentUser().getId());
        return R.ok("初审通过");
    }

    @PostMapping("/audit-reject")
    public R auditReject(@RequestParam Integer id) {
        if (!UserContext.isAuditor()) return R.error("无权限");
        workflowService.auditReject(id, UserContext.getCurrentUser().getId());
        return R.ok("初审驳回");
    }

    @PostMapping("/super-audit-approve")
    public R superAuditApprove(@RequestParam Integer id) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        workflowService.superAuditApprove(id, UserContext.getCurrentUser().getId());
        return R.ok("终审通过，上下游关系已创建");
    }

    @PostMapping("/super-audit-reject")
    public R superAuditReject(@RequestParam Integer id) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        workflowService.superAuditReject(id, UserContext.getCurrentUser().getId());
        return R.ok("终审驳回");
    }

    @PostMapping("/cancel")
    public R cancel(@RequestParam Integer id) {
        if (!UserContext.isEnterprise() && !UserContext.isUser()) return R.error("无权限");
        workflowService.cancelApplication(id, UserContext.getCurrentUser().getId());
        return R.ok("已取消");
    }

    @PostMapping("/batch-modify-direct")
    public R batchModifyDirect(@RequestParam Integer batchId,
                              @RequestParam String jsonData) {
        if (!UserContext.isEnterprise() && !UserContext.isUser()) return R.error("无权限");
        Integer userId = UserContext.getCurrentUser().getId();
        CompanyRegistry cr = workflowService.submitBatchModifyDirect(batchId, jsonData, userId);
        return R.ok("批次修改申请已提交").put("data", cr);
    }

    @GetMapping("/pending-batch-audit-by-type")
    public R pendingBatchAuditByType(@RequestParam String enterpriseType) {
        if (!UserContext.isAuditor() && !UserContext.isSuperAuditor()) return R.error("无权限");
        return R.ok().put("data", workflowService.getPendingBatchAuditByType(enterpriseType));
    }

    @GetMapping("/pending-super-batch-audit-by-type")
    public R pendingSuperBatchAuditByType(@RequestParam String enterpriseType) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        return R.ok().put("data", workflowService.getPendingSuperBatchAuditByType(enterpriseType));
    }

    @GetMapping("/pending-code-audit-by-type")
    public R pendingCodeAuditByType(@RequestParam String enterpriseType) {
        if (!UserContext.isAuditor() && !UserContext.isSuperAuditor()) return R.error("无权限");
        return R.ok().put("data", workflowService.getPendingCodeAuditByType(enterpriseType));
    }

    @GetMapping("/pending-super-code-audit-by-type")
    public R pendingSuperCodeAuditByType(@RequestParam String enterpriseType) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        return R.ok().put("data", workflowService.getPendingSuperCodeAuditByType(enterpriseType));
    }

    @PostMapping("/supply-chain-apply")
    public R supplyChainApply(@RequestParam String jsonData) {
        if (!UserContext.isEnterprise() && !UserContext.isUser()) return R.error("无权限");
        Integer userId = UserContext.getCurrentUser().getId();
        CompanyRegistry cr = workflowService.submitSupplyChainApply(userId, jsonData);
        return R.ok("上下游关系申请已提交").put("data", cr);
    }

    @GetMapping("/pending-supply-chain-audit-by-type")
    public R pendingSupplyChainAuditByType(@RequestParam String enterpriseType) {
        if (!UserContext.isAuditor() && !UserContext.isSuperAuditor()) return R.error("无权限");
        return R.ok().put("data", workflowService.getPendingSupplyChainAuditByType(enterpriseType));
    }

    @GetMapping("/pending-super-supply-chain-audit-by-type")
    public R pendingSuperSupplyChainAuditByType(@RequestParam String enterpriseType) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        return R.ok().put("data", workflowService.getPendingSuperSupplyChainAuditByType(enterpriseType));
    }

    @PostMapping("/batch-create")
    public R batchCreate(@RequestParam String jsonData) {
        if (!UserContext.isEnterprise() && !UserContext.isUser()) return R.error("无权限");
        Integer userId = UserContext.getCurrentUser().getId();
        CompanyRegistry cr = workflowService.submitBatchCreate(userId, jsonData);
        return R.ok("批次创建申请已提交").put("data", cr);
    }

    @GetMapping("/pending-batch-create-audit-by-type")
    public R pendingBatchCreateAuditByType(@RequestParam String enterpriseType) {
        if (!UserContext.isAuditor() && !UserContext.isSuperAuditor()) return R.error("无权限");
        return R.ok().put("data", workflowService.getPendingBatchCreateAuditByType(enterpriseType));
    }

    @GetMapping("/pending-super-batch-create-audit-by-type")
    public R pendingSuperBatchCreateAuditByType(@RequestParam String enterpriseType) {
        if (!UserContext.isSuperAuditor()) return R.error("无权限");
        return R.ok().put("data", workflowService.getPendingSuperBatchCreateAuditByType(enterpriseType));
    }
}