package com.food.trace.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

@TableName("enterprise_supply_chain")
public class EnterpriseSupplyChain {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer upstreamEnterpriseId;
    private Integer downstreamEnterpriseId;
    private Integer batchId;
    private String contactPerson;
    private String phone;
    private String address;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUpstreamEnterpriseId() { return upstreamEnterpriseId; }
    public void setUpstreamEnterpriseId(Integer upstreamEnterpriseId) { this.upstreamEnterpriseId = upstreamEnterpriseId; }
    public Integer getDownstreamEnterpriseId() { return downstreamEnterpriseId; }
    public void setDownstreamEnterpriseId(Integer downstreamEnterpriseId) { this.downstreamEnterpriseId = downstreamEnterpriseId; }
    public Integer getBatchId() { return batchId; }
    public void setBatchId(Integer batchId) { this.batchId = batchId; }
    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}