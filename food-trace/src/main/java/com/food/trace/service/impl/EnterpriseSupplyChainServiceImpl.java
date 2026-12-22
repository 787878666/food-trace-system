package com.food.trace.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.food.trace.domain.entity.EnterpriseSupplyChain;
import com.food.trace.domain.entity.NodeEnterprise;
import com.food.trace.mapper.EnterpriseSupplyChainMapper;
import com.food.trace.service.EnterpriseSupplyChainService;
import com.food.trace.service.NodeEnterpriseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EnterpriseSupplyChainServiceImpl extends ServiceImpl<EnterpriseSupplyChainMapper, EnterpriseSupplyChain> implements EnterpriseSupplyChainService {

    @Autowired
    private NodeEnterpriseService nodeEnterpriseService;

    @Override
    public List<EnterpriseSupplyChain> getByUpstreamEnterprise(Integer enterpriseId) {
        LambdaQueryWrapper<EnterpriseSupplyChain> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EnterpriseSupplyChain::getUpstreamEnterpriseId, enterpriseId)
               .orderByDesc(EnterpriseSupplyChain::getId);
        return list(wrapper);
    }

    @Override
    public List<EnterpriseSupplyChain> getByDownstreamEnterprise(Integer enterpriseId) {
        LambdaQueryWrapper<EnterpriseSupplyChain> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EnterpriseSupplyChain::getDownstreamEnterpriseId, enterpriseId)
               .orderByDesc(EnterpriseSupplyChain::getId);
        return list(wrapper);
    }

    @Override
    public Page<EnterpriseSupplyChain> pageByEnterpriseType(Page<EnterpriseSupplyChain> page, String enterpriseType) {
        List<NodeEnterprise> enterprises = nodeEnterpriseService.lambdaQuery()
            .eq(NodeEnterprise::getEnterpriseType, enterpriseType)
            .list();
        List<Integer> eids = enterprises.stream().map(NodeEnterprise::getId).collect(Collectors.toList());
        if (eids.isEmpty()) {
            page.setRecords(java.util.Collections.emptyList());
            page.setTotal(0);
            return page;
        }
        LambdaQueryWrapper<EnterpriseSupplyChain> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.in(EnterpriseSupplyChain::getUpstreamEnterpriseId, eids)
                          .or().in(EnterpriseSupplyChain::getDownstreamEnterpriseId, eids))
               .orderByDesc(EnterpriseSupplyChain::getId);
        return page(page, wrapper);
    }
}