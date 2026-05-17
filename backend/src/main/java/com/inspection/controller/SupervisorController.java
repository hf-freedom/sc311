package com.inspection.controller;

import com.inspection.entity.Supervisor;
import com.inspection.service.SupervisorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/supervisor")
@CrossOrigin(origins = "*")
public class SupervisorController {

    @Autowired
    private SupervisorService supervisorService;

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", supervisorService.getAllSupervisors());
        return result;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", supervisorService.getSupervisorById(id));
        return result;
    }

    @PostMapping("/create")
    public Map<String, Object> create(@RequestBody Supervisor supervisor) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", supervisorService.createSupervisor(supervisor));
        return result;
    }
}
