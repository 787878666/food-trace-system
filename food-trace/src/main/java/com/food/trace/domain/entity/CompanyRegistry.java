package com.food.trace.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

@TableName("pro_company_registry")
public class CompanyRegistry {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer assigneeId;
    private String companyName;
    private Integer initiator;
    private Integer taskId;
    private Integer instanceId;
    private Integer state;
    private String jsonData;
    private String businessType;
    private Integer businessId;
    private String createTime;
    private String endTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getAssigneeId() { return assigneeId; }
    public void setAssigneeId(Integer assigneeId) { this.assigneeId = assigneeId; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public Integer getInitiator() { return initiator; }
    public void setInitiator(Integer initiator) { this.initiator = initiator; }
    public Integer getTaskId() { return taskId; }
    public void setTaskId(Integer taskId) { this.taskId = taskId; }
    public Integer getInstanceId() { return instanceId; }
    public void setInstanceId(Integer instanceId) { this.instanceId = instanceId; }
    public Integer getState() { return state; }
    public void setState(Integer state) { this.state = state; }
    public String getJsonData() { return jsonData; }
    public void setJsonData(String jsonData) { this.jsonData = jsonData; }
    public String getBusinessType() { return businessType; }
    public void setBusinessType(String businessType) { this.businessType = businessType; }
    public Integer getBusinessId() { return businessId; }
    public void setBusinessId(Integer businessId) { this.businessId = businessId; }
    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
}
