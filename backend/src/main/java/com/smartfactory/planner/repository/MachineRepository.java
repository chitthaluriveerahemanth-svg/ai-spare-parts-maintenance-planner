package com.smartfactory.planner.repository;

import com.smartfactory.planner.entity.Machine;
import com.smartfactory.planner.entity.Enums.CriticalityLevel;
import com.smartfactory.planner.entity.Enums.OperatingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MachineRepository extends JpaRepository<Machine, Long> {
    List<Machine> findByAssignedStaffId(Long staffId);
    List<Machine> findByOperatingStatus(OperatingStatus status);
    List<Machine> findByCriticalityLevel(CriticalityLevel level);
    List<Machine> findByNameContainingIgnoreCaseOrMachineCodeContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
        String name, String code, String department);
}
