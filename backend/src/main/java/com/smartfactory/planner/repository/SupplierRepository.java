package com.smartfactory.planner.repository;

import com.smartfactory.planner.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    List<Supplier> findByNameContainingIgnoreCaseOrSupplierCodeContainingIgnoreCase(String name, String code);
}
