package com.inspection.entity;

import java.time.LocalDateTime;

public class Store {
    private Long id;
    private String name;
    private String area;
    private String address;
    private String manager;
    private String phone;
    private Integer score = 100;
    private Integer inspectionFrequency = 7;
    private LocalDateTime lastInspectionTime;
    private LocalDateTime createTime = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getManager() { return manager; }
    public void setManager(String manager) { this.manager = manager; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public Integer getInspectionFrequency() { return inspectionFrequency; }
    public void setInspectionFrequency(Integer inspectionFrequency) { this.inspectionFrequency = inspectionFrequency; }
    public LocalDateTime getLastInspectionTime() { return lastInspectionTime; }
    public void setLastInspectionTime(LocalDateTime lastInspectionTime) { this.lastInspectionTime = lastInspectionTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
