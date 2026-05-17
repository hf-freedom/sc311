package com.inspection.service;

import com.inspection.entity.Store;
import com.inspection.storage.DataStorage;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StoreService {

    public List<Store> getAllStores() {
        return DataStorage.STORE_MAP.values().stream().collect(Collectors.toList());
    }

    public List<Store> getStoresByArea(String area) {
        return DataStorage.STORE_MAP.values().stream()
                .filter(store -> area.equals(store.getArea()))
                .collect(Collectors.toList());
    }

    public Store getStoreById(Long id) {
        return DataStorage.STORE_MAP.get(id);
    }

    public Store createStore(Store store) {
        store.setId(DataStorage.STORE_ID_GENERATOR.getAndIncrement());
        DataStorage.STORE_MAP.put(store.getId(), store);
        return store;
    }

    public void updateScore(Long storeId, int scoreDeduction) {
        Store store = DataStorage.STORE_MAP.get(storeId);
        if (store != null) {
            int newScore = Math.max(0, store.getScore() - scoreDeduction);
            store.setScore(newScore);
            if (newScore >= 90) {
                store.setInspectionFrequency(14);
            } else if (newScore >= 70) {
                store.setInspectionFrequency(7);
            } else if (newScore >= 50) {
                store.setInspectionFrequency(3);
            } else {
                store.setInspectionFrequency(1);
            }
        }
    }
}
