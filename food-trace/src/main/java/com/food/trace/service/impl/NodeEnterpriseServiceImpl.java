package com.food.trace.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.food.trace.domain.entity.NodeEnterprise;
import com.food.trace.mapper.NodeEnterpriseMapper;
import com.food.trace.service.NodeEnterpriseService;
import org.springframework.stereotype.Service;

@Service
public class NodeEnterpriseServiceImpl extends ServiceImpl<NodeEnterpriseMapper, NodeEnterprise> implements NodeEnterpriseService {
}
