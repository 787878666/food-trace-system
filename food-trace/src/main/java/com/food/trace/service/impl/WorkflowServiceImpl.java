package com.food.trace.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.food.trace.domain.entity.CompanyRegistry;
import com.food.trace.domain.entity.NodeEnterprise;
import com.food.trace.domain.entity.EnterpriseSupplyChain;
import com.food.trace.service.EnterpriseSupplyChainService;
import com.food.trace.mapper.CompanyRegistryMapper;
import com.food.trace.service.NodeEnterpriseService;
import com.food.trace.service.SysUserService;
import com.food.trace.service.WorkflowService;
import com.food.trace.domain.entity.ProductBatch;
import com.food.trace.domain.entity.TraceRecord;
import com.food.trace.mapper.TraceRecordMapper;
import com.food.trace.service.ProductBatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import com.food.trace.domain.entity.SysUser;

@Service
public class WorkflowServiceImpl implements WorkflowService {

    @Autowired
    private CompanyRegistryMapper registryMapper;

    @Autowired
    private NodeEnterpriseService enterpriseService;

    @Autowired
    private ProductBatchService productBatchService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private TraceRecordMapper traceRecordMapper;

    @Autowired
    private EnterpriseSupplyChainService supplyChainService;

    @Override
    @Transactional
    public CompanyRegistry submitApplication(String companyName, String jsonData, Integer initiatorId) {
        SysUser applicant = sysUserService.getById(initiatorId);
        if (applicant != null && applicant.getEnterpriseId() != null) {
            throw new RuntimeException("您已有一家公司，不可重复申请");
        }
        LambdaQueryWrapper<CompanyRegistry> companyCheck = new LambdaQueryWrapper<>();
        companyCheck.eq(CompanyRegistry::getInitiator, initiatorId)
                    .eq(CompanyRegistry::getState, 3)
                    .and(w -> w.ne(CompanyRegistry::getBusinessType, "batch_modify").or().isNull(CompanyRegistry::getBusinessType));
        if (registryMapper.selectCount(companyCheck) > 0) {
            throw new RuntimeException("您已有一家公司，不可重复申请");
        }

        CompanyRegistry cr = new CompanyRegistry();
        cr.setCompanyName(companyName);
        cr.setInitiator(initiatorId);
        cr.setState(1);
        cr.setJsonData(jsonData);
        registryMapper.insert(cr);
        return cr;
    }

    @Override
    @Transactional
    public CompanyRegistry submitBatchModify(Integer traceRecordId, String jsonData, Integer initiatorId) {
        ProductBatch batch = new ProductBatch();
        batch.setTraceRecordId(traceRecordId);
        batch.setBatchNo("BATCH-" + System.currentTimeMillis());
        batch.setStatus(0);
        TraceRecord originRecord = traceRecordMapper.selectById(traceRecordId);
        if (originRecord != null) { batch.setTraceCode(originRecord.getTraceCode()); }
        productBatchService.save(batch);
        CompanyRegistry cr = new CompanyRegistry();
        cr.setCompanyName(originRecord != null ? originRecord.getProductName() : "批次修改");
        cr.setInitiator(initiatorId);
        cr.setState(1);
        cr.setJsonData(jsonData);
        cr.setBusinessType("batch_modify");
        cr.setBusinessId(batch.getId());
        registryMapper.insert(cr);
        return cr;
    }

    @Override
    @Transactional
    public CompanyRegistry submitBatchModifyDirect(Integer batchId, String jsonData, Integer initiatorId) {
        ProductBatch batch = productBatchService.getById(batchId);
        if (batch == null) throw new RuntimeException("批次不存在");
        CompanyRegistry cr = new CompanyRegistry();
        cr.setCompanyName(batch.getProductName() + "批次修改");
        cr.setInitiator(initiatorId);
        cr.setState(1);
        cr.setJsonData(jsonData);
        cr.setBusinessType("batch_modify_direct");
        cr.setBusinessId(batchId);
        registryMapper.insert(cr);
        return cr;
    }

    @Override
    @Transactional
    public CompanyRegistry submitSupplyChainApply(Integer initiatorId, String jsonData) {
        CompanyRegistry cr = new CompanyRegistry();
        cr.setCompanyName("上下游关系申请");
        com.alibaba.fastjson.JSONObject scJson = com.alibaba.fastjson.JSON.parseObject(jsonData);
        Integer upId = scJson.getInteger("upstreamEnterpriseId");
        Integer downId = scJson.getInteger("downstreamEnterpriseId");
        if (upId != null && upId.equals(downId)) {
            throw new RuntimeException("上下游不能是同一家企业");
        }
        cr.setInitiator(initiatorId);
        cr.setState(1);
        try {
            com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSON.parseObject(jsonData);
            SysUser user = sysUserService.getById(initiatorId);
            if (user != null && user.getEnterpriseId() != null) {
                NodeEnterprise ent = enterpriseService.getById(user.getEnterpriseId());
                if (ent != null) json.put("enterpriseType", ent.getEnterpriseType());
            }
            cr.setJsonData(json.toJSONString());
        } catch (Exception e) { cr.setJsonData(jsonData); }
        cr.setBusinessType("supply_chain_apply");
        registryMapper.insert(cr);
        return cr;
    }

    @Override
    @Transactional
    public CompanyRegistry submitBatchCreate(Integer initiatorId, String jsonData) {
        CompanyRegistry cr = new CompanyRegistry();
        cr.setCompanyName("产品批次创建");
        cr.setInitiator(initiatorId);
        cr.setState(1);
        try {
            com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSON.parseObject(jsonData);
            SysUser user = sysUserService.getById(initiatorId);
            if (user != null && user.getEnterpriseId() != null) {
                NodeEnterprise ent = enterpriseService.getById(user.getEnterpriseId());
                if (ent != null) json.put("enterpriseType", ent.getEnterpriseType());
            }
            cr.setJsonData(json.toJSONString());
        } catch (Exception e) { cr.setJsonData(jsonData); }
        cr.setBusinessType("batch_create");
        registryMapper.insert(cr);
        return cr;
    }

    @Override
    public List<CompanyRegistry> getPendingSupplyChainAuditByType(String enterpriseType) {
        LambdaQueryWrapper<CompanyRegistry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyRegistry::getState, 1)
               .eq(CompanyRegistry::getBusinessType, "supply_chain_apply");
        List<CompanyRegistry> all = registryMapper.selectList(wrapper);
        return all.stream().filter(cr -> {
            try {
                com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSON.parseObject(cr.getJsonData());
                return enterpriseType.equals(json.getString("enterpriseType"));
            } catch (Exception e) { return false; }
        }).collect(Collectors.toList());
    }

    @Override
    public List<CompanyRegistry> getPendingSuperSupplyChainAuditByType(String enterpriseType) {
        LambdaQueryWrapper<CompanyRegistry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyRegistry::getState, 2)
               .eq(CompanyRegistry::getBusinessType, "supply_chain_apply");
        List<CompanyRegistry> all = registryMapper.selectList(wrapper);
        return all.stream().filter(cr -> {
            try {
                com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSON.parseObject(cr.getJsonData());
                return enterpriseType.equals(json.getString("enterpriseType"));
            } catch (Exception e) { return false; }
        }).collect(Collectors.toList());
    }

    @Override
    public List<CompanyRegistry> getPendingBatchCreateAuditByType(String enterpriseType) {
        LambdaQueryWrapper<CompanyRegistry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyRegistry::getState, 1)
               .eq(CompanyRegistry::getBusinessType, "batch_create");
        List<CompanyRegistry> all = registryMapper.selectList(wrapper);
        return all.stream().filter(cr -> {
            try {
                com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSON.parseObject(cr.getJsonData());
                return enterpriseType.equals(json.getString("enterpriseType"));
            } catch (Exception e) { return false; }
        }).collect(Collectors.toList());
    }

    @Override
    public List<CompanyRegistry> getPendingSuperBatchCreateAuditByType(String enterpriseType) {
        LambdaQueryWrapper<CompanyRegistry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyRegistry::getState, 2)
               .eq(CompanyRegistry::getBusinessType, "batch_create");
        List<CompanyRegistry> all = registryMapper.selectList(wrapper);
        return all.stream().filter(cr -> {
            try {
                com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSON.parseObject(cr.getJsonData());
                return enterpriseType.equals(json.getString("enterpriseType"));
            } catch (Exception e) { return false; }
        }).collect(Collectors.toList());
    }


    @Override
    public List<CompanyRegistry> getMyApplications(Integer initiatorId) {
        LambdaQueryWrapper<CompanyRegistry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyRegistry::getInitiator, initiatorId);
        wrapper.orderByDesc(CompanyRegistry::getId);
        return registryMapper.selectList(wrapper);
    }

    @Override
    public List<CompanyRegistry> getPendingAudit() {
        LambdaQueryWrapper<CompanyRegistry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyRegistry::getState, 1);
        wrapper.orderByDesc(CompanyRegistry::getId);
        return registryMapper.selectList(wrapper);
    }

    @Override
    public List<CompanyRegistry> getPendingSuperAudit() {
        LambdaQueryWrapper<CompanyRegistry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyRegistry::getState, 2);
        wrapper.orderByDesc(CompanyRegistry::getId);
        return registryMapper.selectList(wrapper);
    }

    @Override
    public List<CompanyRegistry> getPendingAuditByType(String enterpriseType) {
        List<CompanyRegistry> all = getPendingAudit();
        return filterByEnterpriseType(all, enterpriseType);
    }

    @Override
    public List<CompanyRegistry> getPendingSuperAuditByType(String enterpriseType) {
        List<CompanyRegistry> all = getPendingSuperAudit();
        return filterByEnterpriseType(all, enterpriseType);
    }

    private List<CompanyRegistry> filterByEnterpriseType(List<CompanyRegistry> list, String enterpriseType) {
        return list.stream()
            .filter(cr -> cr.getJsonData() != null && !"batch_modify".equals(cr.getBusinessType()) && !"batch_modify_direct".equals(cr.getBusinessType()) && !"supply_chain_apply".equals(cr.getBusinessType()) && !"batch_create".equals(cr.getBusinessType()))
            .filter(cr -> {
                try {
                    com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSON.parseObject(cr.getJsonData());
                    String type = json.getString("enterpriseType");
                    return enterpriseType.equals(type);
                } catch (Exception e) {
                    return false;
                }
            })
            .collect(Collectors.toList());
    }

    @Override
    public CompanyRegistry getApplicationDetail(Integer id) {
        return registryMapper.selectById(id);
    }

    @Override
    @Transactional
    public void auditApprove(Integer id, Integer auditorId) {
        CompanyRegistry cr = registryMapper.selectById(id);
        if (cr != null && cr.getState() == 1) {
            cr.setState(2);
            cr.setAssigneeId(auditorId);
            registryMapper.updateById(cr);
        }
    }

    @Override
    @Transactional
    public void auditReject(Integer id, Integer auditorId) {
        CompanyRegistry cr = registryMapper.selectById(id);
        if (cr != null && cr.getState() == 1) {
            cr.setState(4);
            cr.setAssigneeId(auditorId);
            registryMapper.updateById(cr);
            if ("batch_modify".equals(cr.getBusinessType()) && cr.getBusinessId() != null) {
                ProductBatch batch = productBatchService.getById(cr.getBusinessId());
                if (batch != null) { batch.setStatus(2); productBatchService.updateById(batch); }
            }
        }
    }

    @Override
    @Transactional
    public void superAuditApprove(Integer id, Integer superAuditorId) {
        CompanyRegistry cr = registryMapper.selectById(id);
        if (cr != null && cr.getState() == 2) {
            cr.setState(3);
            cr.setAssigneeId(superAuditorId);
            registryMapper.updateById(cr);

            if (!"batch_modify".equals(cr.getBusinessType()) && !"batch_modify_direct".equals(cr.getBusinessType()) && !"supply_chain_apply".equals(cr.getBusinessType()) && !"batch_create".equals(cr.getBusinessType()) && cr.getJsonData() != null) {
                try {
                    com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSON.parseObject(cr.getJsonData());
                    NodeEnterprise ent = new NodeEnterprise();
                    ent.setName(cr.getCompanyName());
                    ent.setEnterpriseType(json.getString("enterpriseType"));
                    ent.setAddress(json.getString("address"));
                    ent.setLicenseNo(json.getString("licenseNo"));
                    ent.setLegalPerson(json.getString("legalPerson"));
                    ent.setPhone(json.getString("phone"));
                    ent.setStatus(1);
                    enterpriseService.save(ent);
                    if (cr.getInitiator() != null) {
                        SysUser user = sysUserService.getById(cr.getInitiator());
                        if (user != null) {
                            if ("user".equals(user.getRole())) {
                                user.setRole("enterprise");
                            }
                            user.setEnterpriseId(ent.getId());
                            sysUserService.updateById(user);
                        }
                    }
                } catch (Exception e) {
                    throw new RuntimeException("创建企业失败: " + e.getMessage());
                }
            }

            if ("supply_chain_apply".equals(cr.getBusinessType()) && cr.getJsonData() != null) {
                try {
                    com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSON.parseObject(cr.getJsonData());
                    EnterpriseSupplyChain sc = new EnterpriseSupplyChain();
                    sc.setUpstreamEnterpriseId(json.getInteger("upstreamEnterpriseId"));
                    sc.setDownstreamEnterpriseId(json.getInteger("downstreamEnterpriseId"));
                    if (json.containsKey("batchId")) sc.setBatchId(json.getInteger("batchId"));
                    sc.setContactPerson(json.getString("contactPerson"));
                    sc.setPhone(json.getString("phone"));
                    sc.setAddress(json.getString("address"));
                    sc.setStatus(1);
                    supplyChainService.save(sc);
                } catch (Exception e) {
                    throw new RuntimeException("创建上下游关系失败: " + e.getMessage());
                }
            }

            if ("batch_create".equals(cr.getBusinessType()) && cr.getJsonData() != null) {
                try {
                    com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSON.parseObject(cr.getJsonData());
                    ProductBatch batch = new ProductBatch();
                    batch.setEnterpriseId(cr.getInitiator() != null ? sysUserService.getById(cr.getInitiator()).getEnterpriseId() : null);
                    if (batch.getEnterpriseId() == null && cr.getInitiator() != null) {
                        batch.setEnterpriseId(cr.getInitiator());
                    }
                    batch.setBatchNo("BATCH-" + System.currentTimeMillis());
                    if (json.containsKey("productName")) batch.setProductName(json.getString("productName"));
                    if (json.containsKey("productType")) batch.setProductType(json.getString("productType"));
                    if (json.containsKey("quantity")) batch.setQuantity(json.getInteger("quantity"));
                    if (json.containsKey("productionDate") && !json.getString("productionDate").isEmpty()) batch.setProductionDate(LocalDate.parse(json.getString("productionDate")));
                    if (json.containsKey("expiryDate") && !json.getString("expiryDate").isEmpty()) batch.setExpiryDate(LocalDate.parse(json.getString("expiryDate")));
                    if (json.containsKey("origin")) batch.setOrigin(json.getString("origin"));
                    if (json.containsKey("description")) batch.setDescription(json.getString("description"));
                    batch.setStatus(1);
                    productBatchService.save(batch);
                    cr.setBusinessId(batch.getId());
                    registryMapper.updateById(cr);
                } catch (Exception e) {
                    throw new RuntimeException("创建批次失败: " + e.getMessage());
                }
            }

            if ("batch_modify_direct".equals(cr.getBusinessType()) && cr.getBusinessId() != null && cr.getJsonData() != null) {
                try {
                    com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSON.parseObject(cr.getJsonData());
                    ProductBatch batch = productBatchService.getById(cr.getBusinessId());
                    if (batch != null) {
                        if (json.containsKey("productName")) batch.setProductName(json.getString("productName"));
                        if (json.containsKey("productType")) batch.setProductType(json.getString("productType"));
                        if (json.containsKey("quantity")) batch.setQuantity(json.getInteger("quantity"));
                        if (json.containsKey("productionDate")) batch.setProductionDate(java.time.LocalDate.parse(json.getString("productionDate")));
                        if (json.containsKey("origin")) batch.setOrigin(json.getString("origin"));
                        if (json.containsKey("description")) batch.setDescription(json.getString("description"));
                        if (json.containsKey("qualityReport")) batch.setQualityReport(json.getString("qualityReport"));
                        productBatchService.updateById(batch);
                    }
                } catch (Exception e) {
                    throw new RuntimeException("批次修改失败: " + e.getMessage());
                }
            }

            if ("batch_modify".equals(cr.getBusinessType()) && cr.getBusinessId() != null && cr.getJsonData() != null) {
                try {
                    com.alibaba.fastjson.JSONObject json = com.alibaba.fastjson.JSON.parseObject(cr.getJsonData());
                    ProductBatch batch = productBatchService.getById(cr.getBusinessId());
                    if (batch != null) {
                        batch.setStatus(1);
                        if (json.containsKey("productName")) batch.setProductName(json.getString("productName"));
                        if (json.containsKey("productType")) batch.setProductType(json.getString("productType"));
                        if (json.containsKey("quantity")) batch.setQuantity(json.getInteger("quantity"));
                        productBatchService.updateById(batch);
                        TraceRecord record = traceRecordMapper.selectById(batch.getTraceRecordId());
                        if (record != null) {
                            if (json.containsKey("productName")) record.setProductName(json.getString("productName"));
                            if (json.containsKey("productType")) record.setProductType(json.getString("productType"));
                            if (json.containsKey("quantity")) record.setQuantity(json.getInteger("quantity"));
                            if (json.containsKey("source")) record.setSource(json.getString("source"));
                            if (json.containsKey("operator")) record.setOperator(json.getString("operator"));
                            if (json.containsKey("remark")) record.setRemark(json.getString("remark"));
                            traceRecordMapper.updateById(record);
                        }
                    }
                } catch (Exception e) {
                    throw new RuntimeException("批次修改失败: " + e.getMessage());
                }
            }
        }
    }

    @Override
    @Transactional
    public void superAuditReject(Integer id, Integer superAuditorId) {
        CompanyRegistry cr = registryMapper.selectById(id);
        if (cr != null && cr.getState() == 2) {
            cr.setState(4);
            cr.setAssigneeId(superAuditorId);
            registryMapper.updateById(cr);
            if ("batch_modify".equals(cr.getBusinessType()) && cr.getBusinessId() != null) {
                ProductBatch batch = productBatchService.getById(cr.getBusinessId());
                if (batch != null) { batch.setStatus(2); productBatchService.updateById(batch); }
            }
        }
    }

    @Override
    @Transactional
    public void cancelApplication(Integer id, Integer initiatorId) {
        LambdaQueryWrapper<CompanyRegistry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyRegistry::getId, id)
               .eq(CompanyRegistry::getInitiator, initiatorId)
               .in(CompanyRegistry::getState, 1, 2);
        CompanyRegistry cr = registryMapper.selectOne(wrapper);
        if (cr != null) {
            cr.setState(5);
            registryMapper.updateById(cr);
        }
    }

    @Override
    public List<CompanyRegistry> getPendingBatchAuditByType(String enterpriseType) {
        LambdaQueryWrapper<CompanyRegistry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyRegistry::getState, 1)
               .and(w -> w.eq(CompanyRegistry::getBusinessType, "batch_modify")
                          .or().eq(CompanyRegistry::getBusinessType, "batch_modify_direct"))
               .isNotNull(CompanyRegistry::getBusinessId);
        List<CompanyRegistry> all = registryMapper.selectList(wrapper);
        return filterBatchByEnterpriseType(all, enterpriseType);
    }

    @Override
    public List<CompanyRegistry> getPendingSuperBatchAuditByType(String enterpriseType) {
        LambdaQueryWrapper<CompanyRegistry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyRegistry::getState, 2)
               .and(w -> w.eq(CompanyRegistry::getBusinessType, "batch_modify")
                          .or().eq(CompanyRegistry::getBusinessType, "batch_modify_direct"))
               .isNotNull(CompanyRegistry::getBusinessId);
        List<CompanyRegistry> all = registryMapper.selectList(wrapper);
        return filterBatchByEnterpriseType(all, enterpriseType);
    }

    @Override
    public List<CompanyRegistry> getPendingCodeAuditByType(String enterpriseType) {
        LambdaQueryWrapper<CompanyRegistry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyRegistry::getState, 1)
               .eq(CompanyRegistry::getBusinessType, "batch_modify")
               .isNotNull(CompanyRegistry::getBusinessId);
        List<CompanyRegistry> all = registryMapper.selectList(wrapper);
        return filterBatchByEnterpriseType(all, enterpriseType);
    }

    @Override
    public List<CompanyRegistry> getPendingSuperCodeAuditByType(String enterpriseType) {
        LambdaQueryWrapper<CompanyRegistry> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyRegistry::getState, 2)
               .eq(CompanyRegistry::getBusinessType, "batch_modify")
               .isNotNull(CompanyRegistry::getBusinessId);
        List<CompanyRegistry> all = registryMapper.selectList(wrapper);
        return filterBatchByEnterpriseType(all, enterpriseType);
    }

    private List<CompanyRegistry> filterBatchByEnterpriseType(List<CompanyRegistry> list, String enterpriseType) {
        return list.stream()
            .filter(cr -> cr.getBusinessId() != null)
            .filter(cr -> {
                try {
                    ProductBatch batch = productBatchService.getById(cr.getBusinessId());
                    if (batch != null && batch.getEnterpriseId() != null) {
                        NodeEnterprise enterprise = enterpriseService.getById(batch.getEnterpriseId());
                        return enterprise != null && enterpriseType.equals(enterprise.getEnterpriseType());
                    }
                } catch (Exception e) {}
                return false;
            })
            .collect(Collectors.toList());
    }

}