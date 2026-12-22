package com.smartfactory.planner.repository;

import com.smartfactory.planner.entity.DemandPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface DemandPredictionRepository extends JpaRepository<DemandPrediction, Long> {
    Optional<DemandPrediction> findTopBySparePartIdOrderByPredictedAtDesc(Long sparePartId);

    @Query("SELECT dp FROM DemandPrediction dp WHERE dp.id IN (SELECT MAX(d.id) FROM DemandPrediction d GROUP BY d.sparePart.id) ORDER BY dp.recommendedReorderQty DESC")
    List<DemandPrediction> findLatestPredictionsPerPart();
}
