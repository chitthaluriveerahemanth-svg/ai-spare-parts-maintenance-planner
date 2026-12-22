package com.smartfactory.planner.controller;

import com.smartfactory.planner.dto.MachineRequest;
import com.smartfactory.planner.entity.Enums.Role;
import com.smartfactory.planner.entity.Machine;
import com.smartfactory.planner.entity.User;
import com.smartfactory.planner.exception.ResourceNotFoundException;
import com.smartfactory.planner.repository.MachineRepository;
import com.smartfactory.planner.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/machines")
public class MachineController {

    private final MachineRepository machineRepository;
    private final UserRepository userRepository;

    public MachineController(MachineRepository machineRepository, UserRepository userRepository) {
        this.machineRepository = machineRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<Machine> list(@RequestParam(required = false) String search, Authentication auth) {
        if (search != null && !search.isBlank()) {
            return machineRepository.findByNameContainingIgnoreCaseOrMachineCodeContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
                    search, search, search);
        }
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        if (user != null && user.getRole() == Role.MAINTENANCE_STAFF) {
            return machineRepository.findByAssignedStaffId(user.getId());
        }
        return machineRepository.findAll();
    }

    @GetMapping("/{id}")
    public Machine getById(@PathVariable Long id) {
        return machineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Machine not found: " + id));
    }

    @PostMapping
    public Machine create(@Valid @RequestBody MachineRequest req) {
        Machine m = new Machine();
        mapRequestToEntity(req, m);
        return machineRepository.save(m);
    }

    @PutMapping("/{id}")
    public Machine update(@PathVariable Long id, @Valid @RequestBody MachineRequest req) {
        Machine m = machineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Machine not found: " + id));
        mapRequestToEntity(req, m);
        return machineRepository.save(m);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!machineRepository.existsById(id)) {
            throw new ResourceNotFoundException("Machine not found: " + id);
        }
        machineRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void mapRequestToEntity(MachineRequest req, Machine m) {
        m.setMachineCode(req.getMachineCode());
        m.setName(req.getName());
        m.setMachineType(req.getMachineType());
        m.setDepartment(req.getDepartment());
        m.setInstallationDate(req.getInstallationDate());
        m.setOperatingStatus(req.getOperatingStatus());
        m.setCriticalityLevel(req.getCriticalityLevel());
        m.setOperatingHours(req.getOperatingHours());
        m.setPreviousBreakdowns(req.getPreviousBreakdowns());
        m.setEquipmentHealthScore(req.getEquipmentHealthScore());
        m.setProductionImportance(req.getProductionImportance());
        m.setLastMaintenanceDate(req.getLastMaintenanceDate());
        m.setNextMaintenanceDate(req.getNextMaintenanceDate());
        if (req.getAssignedStaffId() != null) {
            User staff = userRepository.findById(req.getAssignedStaffId())
                    .orElseThrow(() -> new ResourceNotFoundException("Staff user not found: " + req.getAssignedStaffId()));
            m.setAssignedStaff(staff);
        } else {
            m.setAssignedStaff(null);
        }
    }
}
