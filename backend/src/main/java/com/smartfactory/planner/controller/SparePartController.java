package com.smartfactory.planner.controller;

import com.smartfactory.planner.dto.SparePartRequest;
import com.smartfactory.planner.dto.SparePartRequest.StockUpdateRequest;
import com.smartfactory.planner.entity.*;
import com.smartfactory.planner.entity.Enums.*;
import com.smartfactory.planner.exception.ResourceNotFoundException;
import com.smartfactory.planner.repository.*;
import com.smartfactory.planner.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/spare-parts")
public class SparePartController {

    private final SparePartRepository sparePartRepository;
    private final MachineRepository machineRepository;
    private final SupplierRepository supplierRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public SparePartController(
            SparePartRepository sparePartRepository,
            MachineRepository machineRepository,
            SupplierRepository supplierRepository,
            InventoryTransactionRepository transactionRepository,
            UserRepository userRepository,
            NotificationService notificationService) {
        this.sparePartRepository = sparePartRepository;
        this.machineRepository = machineRepository;
        this.supplierRepository = supplierRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<SparePart> list(@RequestParam(required = false) String search) {
        if (search != null && !search.isBlank()) {
            return sparePartRepository.findByNameContainingIgnoreCaseOrPartCodeContainingIgnoreCaseOrCategoryContainingIgnoreCase(
                    search, search, search);
        }
        return sparePartRepository.findAll();
    }

    @GetMapping("/low-stock")
    public List<SparePart> lowStock() {
        return sparePartRepository.findLowStockParts();
    }

    @GetMapping("/out-of-stock")
    public List<SparePart> outOfStock() {
        return sparePartRepository.findOutOfStockParts();
    }

    @GetMapping("/transactions")
    public List<InventoryTransaction> transactions() {
        return transactionRepository.findAllByOrderByCreatedAtDesc();
    }

    @PostMapping
    public SparePart create(@Valid @RequestBody SparePartRequest req) {
        SparePart part = new SparePart();
        mapRequestToEntity(req, part);
        return sparePartRepository.save(part);
    }

    @PutMapping("/{id}")
    public SparePart update(@PathVariable Long id, @Valid @RequestBody SparePartRequest req) {
        SparePart part = sparePartRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Spare part not found: " + id));
        mapRequestToEntity(req, part);
        return sparePartRepository.save(part);
    }

    @PostMapping("/{id}/stock")
    public SparePart updateStock(@PathVariable Long id, @Valid @RequestBody StockUpdateRequest req, Authentication auth) {
        SparePart part = sparePartRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Spare part not found: " + id));

        int prev = part.getAvailableQuantity();
        int change = switch (req.getTransactionType()) {
            case RESTOCK -> Math.abs(req.getQuantity());
            case CONSUMPTION -> -Math.abs(req.getQuantity());
            case ADJUSTMENT -> req.getQuantity() - prev;
        };
        int next = Math.max(0, prev + change);
        part.setAvailableQuantity(next);
        SparePart saved = sparePartRepository.save(part);

        User user = auth != null ? userRepository.findByUsername(auth.getName()).orElse(null) : null;
        InventoryTransaction tx = new InventoryTransaction();
        tx.setSparePart(saved);
        tx.setTransactionType(req.getTransactionType());
        tx.setQuantityChange(change);
        tx.setPreviousQuantity(prev);
        tx.setNewQuantity(next);
        tx.setReferenceNote(req.getNote());
        tx.setPerformedBy(user);
        transactionRepository.save(tx);

        if (next == 0) {
            notificationService.create(
                    "Out of Stock: " + saved.getName(),
                    "Available quantity reached 0 units. Immediate procurement required.",
                    NotificationType.CRITICAL_SHORTAGE,
                    NotificationSeverity.CRITICAL,
                    TargetRole.ADMIN,
                    "SPARE_PART",
                    saved.getId()
            );
        } else if (next <= saved.getMinimumStockLevel()) {
            notificationService.create(
                    "Low Inventory: " + saved.getName(),
                    String.format("Stock (%d) is at or below minimum threshold (%d).", next, saved.getMinimumStockLevel()),
                    NotificationType.LOW_INVENTORY,
                    NotificationSeverity.WARNING,
                    TargetRole.ADMIN,
                    "SPARE_PART",
                    saved.getId()
            );
        }

        return saved;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!sparePartRepository.existsById(id)) {
            throw new ResourceNotFoundException("Spare part not found: " + id);
        }
        sparePartRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void mapRequestToEntity(SparePartRequest req, SparePart part) {
        part.setPartCode(req.getPartCode());
        part.setName(req.getName());
        part.setCategory(req.getCategory());
        part.setAvailableQuantity(req.getAvailableQuantity());
        part.setMinimumStockLevel(req.getMinimumStockLevel());
        part.setUnitPrice(req.getUnitPrice());
        part.setSupplierLeadTimeDays(req.getSupplierLeadTimeDays());
        part.setCriticalityLevel(req.getCriticalityLevel());

        if (req.getMachineId() != null) {
            Machine m = machineRepository.findById(req.getMachineId())
                    .orElseThrow(() -> new ResourceNotFoundException("Machine not found: " + req.getMachineId()));
            part.setMachine(m);
        } else {
            part.setMachine(null);
        }

        if (req.getSupplierId() != null) {
            Supplier s = supplierRepository.findById(req.getSupplierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + req.getSupplierId()));
            part.setSupplier(s);
            if (req.getSupplierLeadTimeDays() == null) {
                part.setSupplierLeadTimeDays(s.getAverageDeliveryDays());
            }
        } else {
            part.setSupplier(null);
        }
    }
}
