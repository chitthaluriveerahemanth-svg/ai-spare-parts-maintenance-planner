package com.smartfactory.planner.repository;

import com.smartfactory.planner.entity.DemandHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DemandHistoryRepository extends JpaRepository<DemandHistory, Long> {
    List<DemandHistory> findBySparePartIdOrderByRecordMonthAsc(Long sparePartId);
    List<DemandHistory> findAllByOrderByRecordMonthAsc();
}
