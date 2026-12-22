package com.food.trace.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.food.trace.domain.entity.TraceRecord;
import com.food.trace.domain.entity.NodeEnterprise;
import com.food.trace.domain.dto.TraceRecordDTO;
import com.food.trace.domain.vo.TraceChainVO;
import com.food.trace.mapper.TraceRecordMapper;
import com.food.trace.service.TraceRecordService;
import com.food.trace.service.TraceCodeService;
import com.food.trace.service.NodeEnterpriseService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TraceRecordServiceImpl extends ServiceImpl<TraceRecordMapper, TraceRecord> implements TraceRecordService {

    @Autowired
    private TraceCodeService traceCodeService;

    @Autowired
    private TraceRecordMapper traceRecordMapper;

    @Autowired
    private NodeEnterpriseService nodeEnterpriseService;

    @Override
    public TraceRecord createRecord(TraceRecordDTO dto) {
        String origin = "系统生成";
        if (dto.getEnterpriseId() != null) {
            NodeEnterprise ent = nodeEnterpriseService.getById(dto.getEnterpriseId());
            if (ent != null && ent.getName() != null) {
                origin = ent.getName();
            }
        }
        String traceCode = traceCodeService.generateTraceCode(dto.getProductName(), origin);
        TraceRecord record = new TraceRecord();
        BeanUtils.copyProperties(dto, record);
        record.setTraceCode(traceCode);
        record.setBatchId(dto.getBatchId());
        save(record);
        return record;
    }

    @Override
    public List<TraceChainVO> getChainByTraceCode(String traceCode) {
        List<Map<String, Object>> rows = traceRecordMapper.selectChainByTraceCode(traceCode);
        List<TraceChainVO> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            TraceChainVO vo = new TraceChainVO();
            if (row.get("id") != null) vo.setId(((Number) row.get("id")).intValue());
            if (row.get("trace_code") != null) vo.setTraceCode((String) row.get("trace_code"));
            if (row.get("enterprise_id") != null) vo.setEnterpriseId(((Number) row.get("enterprise_id")).intValue());
            if (row.get("enterprise_name") != null) vo.setEnterpriseName((String) row.get("enterprise_name"));
            if (row.get("enterprise_type") != null) vo.setEnterpriseType((String) row.get("enterprise_type"));
            if (row.get("product_name") != null) vo.setProductName((String) row.get("product_name"));
            if (row.get("product_type") != null) vo.setProductType((String) row.get("product_type"));
            if (row.get("quantity") != null) vo.setQuantity(((Number) row.get("quantity")).intValue());
            if (row.get("source") != null) vo.setSource((String) row.get("source"));
            if (row.get("operator") != null) vo.setOperator((String) row.get("operator"));
            if (row.get("remark") != null) vo.setRemark((String) row.get("remark"));
            if (row.get("create_time") != null) vo.setCreateTime((LocalDateTime) row.get("create_time"));
            if (row.get("batch_no") != null) vo.setBatchNo((String) row.get("batch_no"));
            if (row.get("production_date") != null) vo.setProductionDate(((java.sql.Date) row.get("production_date")).toLocalDate());
            if (row.get("expiry_date") != null) vo.setExpiryDate(((java.sql.Date) row.get("expiry_date")).toLocalDate());
            if (row.get("quality_report") != null) vo.setQualityReport((String) row.get("quality_report"));
            if (row.get("address") != null) vo.setAddress((String) row.get("address"));
            if (row.get("phone") != null) vo.setPhone((String) row.get("phone"));
            if (row.get("legal_person") != null) vo.setLegalPerson((String) row.get("legal_person"));
            result.add(vo);
        }
        return result;
    }
}