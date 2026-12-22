package com.smartfactory.planner.repository;

import com.smartfactory.planner.entity.MaintenanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MaintenanceRecordRepository extends JpaRepository<MaintenanceRecord, Long> {
    List<MaintenanceRecord> findByMachineIdOrderByMaintenanceDateDesc(Long machineId);
    List<MaintenanceRecord> findAllByOrderByMaintenanceDateDesc();
    long countByMachineId(Long machineId);
}
