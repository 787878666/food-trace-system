package com.food.trace.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.food.trace.domain.entity.TraceRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

@Mapper
public interface TraceRecordMapper extends BaseMapper<TraceRecord> {
    @Select("SELECT r.*, e.name as enterprise_name, e.address, e.phone, e.legal_person, " +
            "pb.batch_no, pb.production_date, pb.expiry_date, pb.quality_report " +
            "FROM trace_record r " +
            "LEFT JOIN node_enterprise e ON r.enterprise_id = e.id " +
            "LEFT JOIN product_batch pb ON r.batch_id = pb.id " +
            "WHERE r.trace_code = #{traceCode} ORDER BY r.create_time ASC")
    List<Map<String, Object>> selectChainByTraceCode(String traceCode);
}