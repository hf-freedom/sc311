package com.inspection.entity;

import com.inspection.enums.RectificationStatusEnum;
import com.inspection.enums.SeverityEnum;

import java.time.LocalDateTime;

public class Rectification {
    private Long id;
    private Long storeId;
    private String storeName;
    private Long planId;
    private Long supervisorId;
    private String supervisorName;
    private String problemDesc;
    private SeverityEnum severity;
    private RectificationStatusEnum status = RectificationStatusEnum.PENDING;
    private LocalDateTime deadline;
    private String rectificationDesc;
    private String rectificationImages;
    private LocalDateTime submitTime;
    private String reviewRemark;
    private LocalDateTime reviewTime;
    private Boolean escalated = false;
    private Integer retryCount = 0;
    private LocalDateTime createTime = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStoreId() { return storeId; }
    public void setStoreId(Long storeId) { this.storeId = storeId; }
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }
    public Long getSupervisorId() { return supervisorId; }
    public void setSupervisorId(Long supervisorId) { this.supervisorId = supervisorId; }
    public String getSupervisorName() { return supervisorName; }
    public void setSupervisorName(String supervisorName) { this.supervisorName = supervisorName; }
    public String getProblemDesc() { return problemDesc; }
    public void setProblemDesc(String problemDesc) { this.problemDesc = problemDesc; }
    public SeverityEnum getSeverity() { return severity; }
    public void setSeverity(SeverityEnum severity) { this.severity = severity; }
    public RectificationStatusEnum getStatus() { return status; }
    public void setStatus(RectificationStatusEnum status) { this.status = status; }
    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }
    public String getRectificationDesc() { return rectificationDesc; }
    public void setRectificationDesc(String rectificationDesc) { this.rectificationDesc = rectificationDesc; }
    public String getRectificationImages() { return rectificationImages; }
    public void setRectificationImages(String rectificationImages) { this.rectificationImages = rectificationImages; }
    public LocalDateTime getSubmitTime() { return submitTime; }
    public void setSubmitTime(LocalDateTime submitTime) { this.submitTime = submitTime; }
    public String getReviewRemark() { return reviewRemark; }
    public void setReviewRemark(String reviewRemark) { this.reviewRemark = reviewRemark; }
    public LocalDateTime getReviewTime() { return reviewTime; }
    public void setReviewTime(LocalDateTime reviewTime) { this.reviewTime = reviewTime; }
    public Boolean getEscalated() { return escalated; }
    public void setEscalated(Boolean escalated) { this.escalated = escalated; }
    public Integer getRetryCount() { return retryCount; }
    public void setRetryCount(Integer retryCount) { this.retryCount = retryCount; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
