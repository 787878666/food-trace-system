package com.food.trace.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.food.trace.domain.entity.ProductBatch;
import com.food.trace.mapper.ProductBatchMapper;
import com.food.trace.service.ProductBatchService;
import org.springframework.stereotype.Service;

@Service
public class ProductBatchServiceImpl extends ServiceImpl<ProductBatchMapper, ProductBatch> implements ProductBatchService {
}
