package com.food.trace.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.food.trace.domain.entity.TraceCode;
import com.food.trace.mapper.TraceCodeMapper;
import com.food.trace.service.TraceCodeService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class TraceCodeServiceImpl extends ServiceImpl<TraceCodeMapper, TraceCode> implements TraceCodeService {

    @Override
    public String generateTraceCode(String productName) {
        return generateTraceCode(productName, "系统生成");
    }

    @Override
    public String generateTraceCode(String productName, String origin) {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String uuidPart = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String code = "TRC-" + datePart + "-" + uuidPart;

        TraceCode traceCode = new TraceCode();
        traceCode.setCode(code);
        traceCode.setProductName(productName);
        traceCode.setOrigin(origin);
        save(traceCode);

        return code;
    }
}
