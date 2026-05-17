package com.inspection.service;

import com.inspection.entity.Rectification;
import com.inspection.entity.Store;
import com.inspection.entity.Supervisor;
import com.inspection.enums.RectificationStatusEnum;
import com.inspection.enums.SeverityEnum;
import com.inspection.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RectificationService {

    @Autowired
    private StoreService storeService;

    @Autowired
    private SupervisorService supervisorService;

    public List<Rectification> getAllRectifications() {
        return DataStorage.RECTIFICATION_MAP.values().stream().collect(Collectors.toList());
    }

    public List<Rectification> getRectificationsByStore(Long storeId) {
        return DataStorage.RECTIFICATION_MAP.values().stream()
                .filter(r -> storeId.equals(r.getStoreId()))
                .collect(Collectors.toList());
    }

    public Rectification createRectification(Rectification rectification) {
        rectification.setId(DataStorage.RECTIFICATION_ID_GENERATOR.getAndIncrement());
        
        Store store = storeService.getStoreById(rectification.getStoreId());
        if (store != null) {
            rectification.setStoreName(store.getName());
        }
        
        Supervisor supervisor = supervisorService.getSupervisorById(rectification.getSupervisorId());
        if (supervisor != null) {
            rectification.setSupervisorName(supervisor.getName());
        }
        
        SeverityEnum severity = rectification.getSeverity();
        if (severity != null) {
            rectification.setDeadline(LocalDateTime.now().plusHours(severity.getDeadlineHours()));
        }
        
        rectification.setStatus(RectificationStatusEnum.PENDING);
        
        if (SeverityEnum.CRITICAL.equals(severity)) {
            rectification.setEscalated(true);
        }
        
        DataStorage.RECTIFICATION_MAP.put(rectification.getId(), rectification);
        return rectification;
    }

    public Rectification submitRectification(Long id, String desc, String images) {
        Rectification rectification = DataStorage.RECTIFICATION_MAP.get(id);
        if (rectification != null) {
            rectification.setRectificationDesc(desc);
            rectification.setRectificationImages(images);
            rectification.setSubmitTime(LocalDateTime.now());
            rectification.setStatus(RectificationStatusEnum.SUBMITTED);
        }
        return rectification;
    }

    public Rectification reviewRectification(Long id, boolean passed, String remark) {
        Rectification rectification = DataStorage.RECTIFICATION_MAP.get(id);
        if (rectification != null) {
            rectification.setReviewTime(LocalDateTime.now());
            rectification.setReviewRemark(remark);
            
            if (passed) {
                rectification.setStatus(RectificationStatusEnum.REVIEW_PASSED);
            } else {
                rectification.setStatus(RectificationStatusEnum.REVIEW_FAILED);
                rectification.setRetryCount(rectification.getRetryCount() + 1);
                
                SeverityEnum severity = rectification.getSeverity();
                if (severity != null) {
                    storeService.updateScore(rectification.getStoreId(), severity.getScoreDeduction());
                }
                
                rectification.setStatus(RectificationStatusEnum.PENDING);
                rectification.setDeadline(LocalDateTime.now().plusHours(24));
            }
        }
        return rectification;
    }

    public List<Rectification> getOverdueRectifications() {
        LocalDateTime now = LocalDateTime.now();
        return DataStorage.RECTIFICATION_MAP.values().stream()
                .filter(r -> RectificationStatusEnum.PENDING.equals(r.getStatus()) 
                        && r.getDeadline() != null 
                        && r.getDeadline().isBefore(now))
                .collect(Collectors.toList());
    }

    public List<Rectification> getUnreviewedRectifications() {
        return DataStorage.RECTIFICATION_MAP.values().stream()
                .filter(r -> RectificationStatusEnum.SUBMITTED.equals(r.getStatus()))
                .collect(Collectors.toList());
    }
}
