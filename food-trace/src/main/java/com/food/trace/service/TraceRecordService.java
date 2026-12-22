package com.food.trace.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.food.trace.domain.entity.TraceRecord;
import com.food.trace.domain.dto.TraceRecordDTO;
import com.food.trace.domain.vo.TraceChainVO;
import java.util.List;

public interface TraceRecordService extends IService<TraceRecord> {
    TraceRecord createRecord(TraceRecordDTO dto);
    List<TraceChainVO> getChainByTraceCode(String traceCode);
}
