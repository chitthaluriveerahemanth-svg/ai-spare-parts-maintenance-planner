package com.smartfactory.planner.repository;

import com.smartfactory.planner.entity.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    List<InventoryTransaction> findBySparePartIdOrderByCreatedAtDesc(Long sparePartId);
    List<InventoryTransaction> findAllByOrderByCreatedAtDesc();
}
