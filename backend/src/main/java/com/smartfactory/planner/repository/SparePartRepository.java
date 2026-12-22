package com.smartfactory.planner.repository;

import com.smartfactory.planner.entity.SparePart;
import com.smartfactory.planner.entity.Enums.CriticalityLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface SparePartRepository extends JpaRepository<SparePart, Long> {
    List<SparePart> findByMachineId(Long machineId);
    List<SparePart> findBySupplierId(Long supplierId);
    List<SparePart> findByCriticalityLevel(CriticalityLevel level);
    List<SparePart> findByNameContainingIgnoreCaseOrPartCodeContainingIgnoreCaseOrCategoryContainingIgnoreCase(
        String name, String partCode, String category);

    @Query("SELECT sp FROM SparePart sp WHERE sp.availableQuantity <= sp.minimumStockLevel")
    List<SparePart> findLowStockParts();

    @Query("SELECT sp FROM SparePart sp WHERE sp.availableQuantity = 0")
    List<SparePart> findOutOfStockParts();
}
