package com.food.trace.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.food.trace.domain.entity.TraceCode;
public interface TraceCodeService extends IService<TraceCode> {
    String generateTraceCode(String productName);
    String generateTraceCode(String productName, String origin);
}
