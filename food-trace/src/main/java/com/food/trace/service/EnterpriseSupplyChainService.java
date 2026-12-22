package com.food.trace.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.food.trace.domain.entity.EnterpriseSupplyChain;

import java.util.List;

public interface EnterpriseSupplyChainService extends IService<EnterpriseSupplyChain> {
    List<EnterpriseSupplyChain> getByUpstreamEnterprise(Integer enterpriseId);
    List<EnterpriseSupplyChain> getByDownstreamEnterprise(Integer enterpriseId);
    Page<EnterpriseSupplyChain> pageByEnterpriseType(Page<EnterpriseSupplyChain> page, String enterpriseType);
}