package com.inspection.controller;

import com.inspection.entity.InspectionPlan;
import com.inspection.service.InspectionPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/plan")
@CrossOrigin(origins = "*")
public class InspectionPlanController {

    @Autowired
    private InspectionPlanService inspectionPlanService;

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", inspectionPlanService.getAllPlans());
        return result;
    }

    @GetMapping("/supervisor/{supervisorId}")
    public Map<String, Object> getBySupervisor(@PathVariable Long supervisorId) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", inspectionPlanService.getPlansBySupervisor(supervisorId));
        return result;
    }

    @PostMapping("/create")
    public Map<String, Object> create(@RequestBody InspectionPlan plan) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", inspectionPlanService.createPlan(plan));
        return result;
    }

    @PostMapping("/status/{id}")
    public Map<String, Object> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        String status = params.get("status");
        result.put("code", 200);
        result.put("data", inspectionPlanService.updatePlanStatus(id, status));
        return result;
    }
}
