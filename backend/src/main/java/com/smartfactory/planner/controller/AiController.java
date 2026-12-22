package com.smartfactory.planner.controller;

import com.smartfactory.planner.dto.AiDtos.RecommendationDto;
import com.smartfactory.planner.entity.DemandPrediction;
import com.smartfactory.planner.entity.MaintenancePrediction;
import com.smartfactory.planner.repository.DemandPredictionRepository;
import com.smartfactory.planner.repository.MaintenancePredictionRepository;
import com.smartfactory.planner.service.AiIntegrationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiIntegrationService aiIntegrationService;
    private final DemandPredictionRepository demandPredictionRepository;
    private final MaintenancePredictionRepository maintenancePredictionRepository;

    public AiController(
            AiIntegrationService aiIntegrationService,
            DemandPredictionRepository demandPredictionRepository,
            MaintenancePredictionRepository maintenancePredictionRepository) {
        this.aiIntegrationService = aiIntegrationService;
        this.demandPredictionRepository = demandPredictionRepository;
        this.maintenancePredictionRepository = maintenancePredictionRepository;
    }

    @GetMapping("/model-status")
    public Map<String, Object> getModelStatus() {
        return aiIntegrationService.getModelStatus();
    }

    @GetMapping("/demand-predictions")
    public List<DemandPrediction> getLatestDemandPredictions() {
        return demandPredictionRepository.findLatestPredictionsPerPart();
    }

    @GetMapping("/shortage-analysis")
    public List<DemandPrediction> getShortageAnalysis() {
        return demandPredictionRepository.findLatestPredictionsPerPart().stream()
                .filter(dp -> dp.getShortageRisk() != com.smartfactory.planner.entity.Enums.ShortageRisk.SUFFICIENT_STOCK)
                .toList();
    }

    @PostMapping("/predict-demand/{partId}")
    public DemandPrediction predictDemandForPart(@PathVariable Long partId) {
        return aiIntegrationService.predictDemandForPart(partId);
    }

    @PostMapping("/predict-demand/all")
    public List<DemandPrediction> predictDemandForAll() {
        return aiIntegrationService.predictDemandForAllParts();
    }

    @GetMapping("/maintenance-predictions")
    public List<MaintenancePrediction> getLatestMaintenancePredictions() {
        return maintenancePredictionRepository.findLatestPredictionsPerMachine();
    }

    @PostMapping("/predict-maintenance/{machineId}")
    public MaintenancePrediction predictMaintenanceForMachine(@PathVariable Long machineId) {
        return aiIntegrationService.predictMaintenanceForMachine(machineId);
    }

    @PostMapping("/predict-maintenance/all")
    public List<MaintenancePrediction> predictMaintenanceForAll() {
        return aiIntegrationService.predictMaintenanceForAllMachines();
    }

    @GetMapping("/recommendations")
    public List<RecommendationDto> getRecommendations() {
        return aiIntegrationService.getExplainableRecommendations();
    }
}
