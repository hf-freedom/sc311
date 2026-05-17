package com.inspection.controller;

import com.inspection.entity.Rectification;
import com.inspection.service.RectificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/rectification")
@CrossOrigin(origins = "*")
public class RectificationController {

    @Autowired
    private RectificationService rectificationService;

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", rectificationService.getAllRectifications());
        return result;
    }

    @GetMapping("/store/{storeId}")
    public Map<String, Object> getByStore(@PathVariable Long storeId) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", rectificationService.getRectificationsByStore(storeId));
        return result;
    }

    @PostMapping("/create")
    public Map<String, Object> create(@RequestBody Rectification rectification) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", rectificationService.createRectification(rectification));
        return result;
    }

    @PostMapping("/submit/{id}")
    public Map<String, Object> submit(@PathVariable Long id, @RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        String desc = params.get("desc");
        String images = params.get("images");
        result.put("code", 200);
        result.put("data", rectificationService.submitRectification(id, desc, images));
        return result;
    }

    @PostMapping("/review/{id}")
    public Map<String, Object> review(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        boolean passed = (Boolean) params.get("passed");
        String remark = (String) params.get("remark");
        result.put("code", 200);
        result.put("data", rectificationService.reviewRectification(id, passed, remark));
        return result;
    }

    @GetMapping("/overdue")
    public Map<String, Object> getOverdue() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", rectificationService.getOverdueRectifications());
        return result;
    }

    @GetMapping("/unreviewed")
    public Map<String, Object> getUnreviewed() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", rectificationService.getUnreviewedRectifications());
        return result;
    }
}
