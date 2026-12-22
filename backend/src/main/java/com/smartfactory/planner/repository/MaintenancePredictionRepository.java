package com.smartfactory.planner.repository;

import com.smartfactory.planner.entity.MaintenancePrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface MaintenancePredictionRepository extends JpaRepository<MaintenancePrediction, Long> {
    Optional<MaintenancePrediction> findTopByMachineIdOrderByPredictedAtDesc(Long machineId);

    @Query("SELECT mp FROM MaintenancePrediction mp WHERE mp.id IN (SELECT MAX(m.id) FROM MaintenancePrediction m GROUP BY m.machine.id) ORDER BY mp.priorityScore DESC")
    List<MaintenancePrediction> findLatestPredictionsPerMachine();
}
