package com.inspection.service;

import com.inspection.entity.InspectionPlan;
import com.inspection.entity.Supervisor;
import com.inspection.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class InspectionPlanService {

    @Autowired
    private SupervisorService supervisorService;

    public List<InspectionPlan> getAllPlans() {
        return DataStorage.PLAN_MAP.values().stream().collect(Collectors.toList());
    }

    public List<InspectionPlan> getPlansBySupervisor(Long supervisorId) {
        return DataStorage.PLAN_MAP.values().stream()
                .filter(p -> supervisorId.equals(p.getSupervisorId()))
                .collect(Collectors.toList());
    }

    public InspectionPlan createPlan(InspectionPlan plan) {
        plan.setId(DataStorage.PLAN_ID_GENERATOR.getAndIncrement());
        plan.setStatus("CREATED");
        
        Supervisor supervisor = supervisorService.getSupervisorById(plan.getSupervisorId());
        if (supervisor != null) {
            plan.setSupervisorName(supervisor.getName());
        }
        
        DataStorage.PLAN_MAP.put(plan.getId(), plan);
        return plan;
    }

    public InspectionPlan updatePlanStatus(Long id, String status) {
        InspectionPlan plan = DataStorage.PLAN_MAP.get(id);
        if (plan != null) {
            plan.setStatus(status);
        }
        return plan;
    }
}
