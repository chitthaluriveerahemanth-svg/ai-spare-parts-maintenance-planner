package com.smartfactory.planner.controller;

import com.smartfactory.planner.dto.WorkOrderRequest;
import com.smartfactory.planner.entity.*;
import com.smartfactory.planner.entity.Enums.*;
import com.smartfactory.planner.exception.ResourceNotFoundException;
import com.smartfactory.planner.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/work-orders")
public class WorkOrderController {

    private final WorkOrderRepository workOrderRepository;
    private final MachineRepository machineRepository;
    private final UserRepository userRepository;
    private final SparePartRepository sparePartRepository;

    public WorkOrderController(
            WorkOrderRepository workOrderRepository,
            MachineRepository machineRepository,
            UserRepository userRepository,
            SparePartRepository sparePartRepository) {
        this.workOrderRepository = workOrderRepository;
        this.machineRepository = machineRepository;
        this.userRepository = userRepository;
        this.sparePartRepository = sparePartRepository;
    }

    @GetMapping
    public List<WorkOrder> list(Authentication auth) {
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        if (user != null && user.getRole() == Role.MAINTENANCE_STAFF) {
            return workOrderRepository.findByAssignedTechnicianIdOrderByDueDateAsc(user.getId());
        }
        return workOrderRepository.findAllByOrderByCreatedAtDesc();
    }

    @PostMapping
    public WorkOrder create(@Valid @RequestBody WorkOrderRequest req) {
        WorkOrder wo = new WorkOrder();
        String code = (req.getWorkOrderCode() != null && !req.getWorkOrderCode().isBlank())
                ? req.getWorkOrderCode()
                : "WO-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        wo.setWorkOrderCode(code);
        mapRequestToEntity(req, wo);
        return workOrderRepository.save(wo);
    }

    @PutMapping("/{id}")
    public WorkOrder update(@PathVariable Long id, @Valid @RequestBody WorkOrderRequest req) {
        WorkOrder wo = workOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Work order not found: " + id));
        mapRequestToEntity(req, wo);
        return workOrderRepository.save(wo);
    }

    @PatchMapping("/{id}/status")
    public WorkOrder updateStatus(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        WorkOrder wo = workOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Work order not found: " + id));
        WorkOrderStatus newStatus = WorkOrderStatus.valueOf(payload.get("status"));
        wo.setStatus(newStatus);
        if (newStatus == WorkOrderStatus.COMPLETED) {
            wo.setCompletedAt(LocalDateTime.now());
        }
        if (payload.containsKey("notes")) {
            wo.setNotes(payload.get("notes"));
        }
        return workOrderRepository.save(wo);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!workOrderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Work order not found: " + id);
        }
        workOrderRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void mapRequestToEntity(WorkOrderRequest req, WorkOrder wo) {
        Machine m = machineRepository.findById(req.getMachineId())
                .orElseThrow(() -> new ResourceNotFoundException("Machine not found: " + req.getMachineId()));
        wo.setMachine(m);
        wo.setMaintenanceType(req.getMaintenanceType());
        wo.setProblemDescription(req.getProblemDescription());
        wo.setPriority(req.getPriority());
        wo.setSparePartsRequiredQty(req.getSparePartsRequiredQty() != null ? req.getSparePartsRequiredQty() : 0);
        wo.setWorkOrderDate(req.getWorkOrderDate() != null ? req.getWorkOrderDate() : LocalDate.now());
        wo.setDueDate(req.getDueDate() != null ? req.getDueDate() : LocalDate.now().plusDays(5));
        wo.setStatus(req.getStatus() != null ? req.getStatus() : WorkOrderStatus.PENDING);
        wo.setNotes(req.getNotes());

        if (req.getAssignedTechnicianId() != null) {
            User tech = userRepository.findById(req.getAssignedTechnicianId())
                    .orElseThrow(() -> new ResourceNotFoundException("Technician not found: " + req.getAssignedTechnicianId()));
            wo.setAssignedTechnician(tech);
        } else {
            wo.setAssignedTechnician(m.getAssignedStaff());
        }

        if (req.getSparePartId() != null) {
            SparePart sp = sparePartRepository.findById(req.getSparePartId())
                    .orElseThrow(() -> new ResourceNotFoundException("Spare part not found: " + req.getSparePartId()));
            wo.setSparePart(sp);
        } else {
            wo.setSparePart(null);
        }
    }
}
