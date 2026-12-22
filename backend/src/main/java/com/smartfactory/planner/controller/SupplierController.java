package com.smartfactory.planner.controller;

import com.smartfactory.planner.entity.Supplier;
import com.smartfactory.planner.exception.ResourceNotFoundException;
import com.smartfactory.planner.repository.SupplierRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierRepository supplierRepository;

    public SupplierController(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    @GetMapping
    public List<Supplier> list(@RequestParam(required = false) String search) {
        if (search != null && !search.isBlank()) {
            return supplierRepository.findByNameContainingIgnoreCaseOrSupplierCodeContainingIgnoreCase(search, search);
        }
        return supplierRepository.findAll();
    }

    @PostMapping
    public Supplier create(@Valid @RequestBody Supplier supplier) {
        return supplierRepository.save(supplier);
    }

    @PutMapping("/{id}")
    public Supplier update(@PathVariable Long id, @Valid @RequestBody Supplier req) {
        Supplier s = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + id));
        s.setSupplierCode(req.getSupplierCode());
        s.setName(req.getName());
        s.setContactPerson(req.getContactPerson());
        s.setPhone(req.getPhone());
        s.setEmail(req.getEmail());
        s.setAddress(req.getAddress());
        s.setAverageDeliveryDays(req.getAverageDeliveryDays());
        s.setPerformanceRating(req.getPerformanceRating());
        s.setActive(req.getActive());
        return supplierRepository.save(s);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!supplierRepository.existsById(id)) {
            throw new ResourceNotFoundException("Supplier not found: " + id);
        }
        supplierRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
