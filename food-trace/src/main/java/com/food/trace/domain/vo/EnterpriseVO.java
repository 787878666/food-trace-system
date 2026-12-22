package com.food.trace.domain.vo;

import com.food.trace.domain.entity.NodeEnterprise;

public class EnterpriseVO extends NodeEnterprise {
    private String enterpriseTypeName;

    public String getEnterpriseTypeName() { return enterpriseTypeName; }
    public void setEnterpriseTypeName(String enterpriseTypeName) { this.enterpriseTypeName = enterpriseTypeName; }
}
