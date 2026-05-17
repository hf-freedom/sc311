package com.inspection.entity;

import java.time.LocalDateTime;
import java.util.List;

public class Supervisor {
    private Long id;
    private String name;
    private String phone;
    private List<String> responsibleAreas;
    private LocalDateTime createTime = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public List<String> getResponsibleAreas() { return responsibleAreas; }
    public void setResponsibleAreas(List<String> responsibleAreas) { this.responsibleAreas = responsibleAreas; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
