package com.smartfactory.planner.repository;

import com.smartfactory.planner.entity.WorkOrder;
import com.smartfactory.planner.entity.Enums.WorkOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {
    List<WorkOrder> findByAssignedTechnicianIdOrderByDueDateAsc(Long technicianId);
    List<WorkOrder> findByMachineId(Long machineId);
    List<WorkOrder> findByStatus(WorkOrderStatus status);
    List<WorkOrder> findAllByOrderByCreatedAtDesc();
    long countByMachineId(Long machineId);
    long countByStatus(WorkOrderStatus status);
}
