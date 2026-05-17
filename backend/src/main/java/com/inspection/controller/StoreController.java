package com.inspection.controller;

import com.inspection.entity.Store;
import com.inspection.service.StoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/store")
@CrossOrigin(origins = "*")
public class StoreController {

    @Autowired
    private StoreService storeService;

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", storeService.getAllStores());
        return result;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", storeService.getStoreById(id));
        return result;
    }

    @GetMapping("/area/{area}")
    public Map<String, Object> getByArea(@PathVariable String area) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", storeService.getStoresByArea(area));
        return result;
    }

    @PostMapping("/create")
    public Map<String, Object> create(@RequestBody Store store) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", storeService.createStore(store));
        return result;
    }
}
