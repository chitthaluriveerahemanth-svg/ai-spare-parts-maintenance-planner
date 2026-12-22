package com.smartfactory.planner.controller;

import com.smartfactory.planner.entity.Machine;
import com.smartfactory.planner.entity.MaintenanceRecord;
import com.smartfactory.planner.entity.User;
import com.smartfactory.planner.exception.ResourceNotFoundException;
import com.smartfactory.planner.repository.MachineRepository;
import com.smartfactory.planner.repository.MaintenanceRecordRepository;
import com.smartfactory.planner.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance-records")
public class MaintenanceRecordController {

    private final MaintenanceRecordRepository recordRepository;
    private final MachineRepository machineRepository;
    private final UserRepository userRepository;

    public MaintenanceRecordController(
            MaintenanceRecordRepository recordRepository,
            MachineRepository machineRepository,
            UserRepository userRepository) {
        this.recordRepository = recordRepository;
        this.machineRepository = machineRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<MaintenanceRecord> list(@RequestParam(required = false) Long machineId) {
        if (machineId != null) {
            return recordRepository.findByMachineIdOrderByMaintenanceDateDesc(machineId);
        }
        return recordRepository.findAllByOrderByMaintenanceDateDesc();
    }

    @PostMapping
    public MaintenanceRecord create(@RequestBody MaintenanceRecord record, @RequestParam Long machineId, Authentication auth) {
        Machine m = machineRepository.findById(machineId)
                .orElseThrow(() -> new ResourceNotFoundException("Machine not found: " + machineId));
        User user = auth != null ? userRepository.findByUsername(auth.getName()).orElse(null) : null;
        record.setMachine(m);
        if (record.getPerformedBy() == null) {
            record.setPerformedBy(user);
        }
        return recordRepository.save(record);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public MaintenanceRecord update(@PathVariable Long id, @RequestBody MaintenanceRecord req) {
        MaintenanceRecord existing = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance record not found: " + id));
        existing.setMaintenanceType(req.getMaintenanceType());
        existing.setDescription(req.getDescription());
        existing.setMaintenanceDate(req.getMaintenanceDate());
        existing.setDowntimeHours(req.getDowntimeHours());
        existing.setCost(req.getCost());
        existing.setPartsUsedSummary(req.getPartsUsedSummary());
        existing.setStatus(req.getStatus());
        return recordRepository.save(existing);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!recordRepository.existsById(id)) {
            throw new ResourceNotFoundException("Maintenance record not found: " + id);
        }
        recordRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
