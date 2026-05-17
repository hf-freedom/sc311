package com.inspection.service;

import com.inspection.entity.Supervisor;
import com.inspection.storage.DataStorage;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SupervisorService {

    public List<Supervisor> getAllSupervisors() {
        return DataStorage.SUPERVISOR_MAP.values().stream().collect(Collectors.toList());
    }

    public Supervisor getSupervisorById(Long id) {
        return DataStorage.SUPERVISOR_MAP.get(id);
    }

    public Supervisor createSupervisor(Supervisor supervisor) {
        supervisor.setId(DataStorage.SUPERVISOR_ID_GENERATOR.getAndIncrement());
        DataStorage.SUPERVISOR_MAP.put(supervisor.getId(), supervisor);
        return supervisor;
    }

    public List<Supervisor> getSupervisorsByArea(String area) {
        return DataStorage.SUPERVISOR_MAP.values().stream()
                .filter(s -> s.getResponsibleAreas() != null && s.getResponsibleAreas().contains(area))
                .collect(Collectors.toList());
    }
}
