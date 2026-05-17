package com.inspection.task;

import com.inspection.entity.Rectification;
import com.inspection.enums.RectificationStatusEnum;
import com.inspection.service.RectificationService;
import com.inspection.service.StoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.logging.Logger;

@Component
public class ScheduledTasks {

    private static final Logger log = Logger.getLogger(ScheduledTasks.class.getName());

    @Autowired
    private RectificationService rectificationService;

    @Autowired
    private StoreService storeService;

    @Scheduled(cron = "0 0 * * * ?")
    public void scanOverdueRectifications() {
        log.info("开始扫描逾期整改项...");
        List<Rectification> overdueList = rectificationService.getOverdueRectifications();
        for (Rectification rectification : overdueList) {
            if (rectification.getStatus() == RectificationStatusEnum.PENDING) {
                rectification.setStatus(RectificationStatusEnum.OVERDUE);
                storeService.updateScore(rectification.getStoreId(), rectification.getSeverity().getScoreDeduction());
                log.info("门店 " + rectification.getStoreName() + " 整改项 " + rectification.getId() + " 已逾期，扣除评分");
            }
        }
        log.info("逾期整改项扫描完成，共处理 " + overdueList.size() + " 项");
    }

    @Scheduled(cron = "0 30 * * * ?")
    public void scanUnreviewedRectifications() {
        log.info("开始扫描未复核整改项...");
        List<Rectification> unreviewedList = rectificationService.getUnreviewedRectifications();
        log.info("发现 " + unreviewedList.size() + " 个未复核整改项");
    }

    @Scheduled(cron = "0 0 8 * * ?")
    public void scanRepeatProblemStores() {
        log.info("开始扫描重复问题门店...");
        log.info("重复问题门店扫描完成");
    }
}
