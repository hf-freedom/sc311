package com.inspection.storage;

import com.inspection.entity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class DataStorage {
    public static final Map<Long, Store> STORE_MAP = new ConcurrentHashMap<>();
    public static final Map<Long, Supervisor> SUPERVISOR_MAP = new ConcurrentHashMap<>();
    public static final Map<Long, InspectionPlan> PLAN_MAP = new ConcurrentHashMap<>();
    public static final Map<Long, Rectification> RECTIFICATION_MAP = new ConcurrentHashMap<>();

    public static final AtomicLong STORE_ID_GENERATOR = new AtomicLong(1);
    public static final AtomicLong SUPERVISOR_ID_GENERATOR = new AtomicLong(1);
    public static final AtomicLong PLAN_ID_GENERATOR = new AtomicLong(1);
    public static final AtomicLong RECTIFICATION_ID_GENERATOR = new AtomicLong(1);

    static {
        initMockData();
    }

    private static void initMockData() {
        Store store1 = new Store();
        store1.setId(STORE_ID_GENERATOR.getAndIncrement());
        store1.setName("北京朝阳门店");
        store1.setArea("北京区");
        store1.setAddress("北京市朝阳区建国路88号");
        store1.setManager("张三");
        store1.setPhone("13800138001");
        STORE_MAP.put(store1.getId(), store1);

        Store store2 = new Store();
        store2.setId(STORE_ID_GENERATOR.getAndIncrement());
        store2.setName("北京海淀门店");
        store2.setArea("北京区");
        store2.setAddress("北京市海淀区中关村大街1号");
        store2.setManager("李四");
        store2.setPhone("13800138002");
        STORE_MAP.put(store2.getId(), store2);

        Store store3 = new Store();
        store3.setId(STORE_ID_GENERATOR.getAndIncrement());
        store3.setName("上海浦东门店");
        store3.setArea("上海区");
        store3.setAddress("上海市浦东新区陆家嘴环路1000号");
        store3.setManager("王五");
        store3.setPhone("13800138003");
        STORE_MAP.put(store3.getId(), store3);

        Supervisor supervisor1 = new Supervisor();
        supervisor1.setId(SUPERVISOR_ID_GENERATOR.getAndIncrement());
        supervisor1.setName("王督导");
        supervisor1.setPhone("13900139001");
        List<String> areas1 = new ArrayList<>();
        areas1.add("北京区");
        areas1.add("天津区");
        supervisor1.setResponsibleAreas(areas1);
        SUPERVISOR_MAP.put(supervisor1.getId(), supervisor1);

        Supervisor supervisor2 = new Supervisor();
        supervisor2.setId(SUPERVISOR_ID_GENERATOR.getAndIncrement());
        supervisor2.setName("李督导");
        supervisor2.setPhone("13900139002");
        List<String> areas2 = new ArrayList<>();
        areas2.add("上海区");
        areas2.add("浙江区");
        supervisor2.setResponsibleAreas(areas2);
        SUPERVISOR_MAP.put(supervisor2.getId(), supervisor2);
    }
}
