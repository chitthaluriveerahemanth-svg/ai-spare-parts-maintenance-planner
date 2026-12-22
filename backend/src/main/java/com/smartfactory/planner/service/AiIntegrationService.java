package com.smartfactory.planner.service;

import com.smartfactory.planner.dto.AiDtos.*;
import com.smartfactory.planner.entity.*;
import com.smartfactory.planner.entity.Enums.*;
import com.smartfactory.planner.exception.ResourceNotFoundException;
import com.smartfactory.planner.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class AiIntegrationService {

    @Value("${app.ai-service.url}")
    private String aiServiceUrl;

    private final RestTemplate restTemplate;
    private final SparePartRepository sparePartRepository;
    private final MachineRepository machineRepository;
    private final DemandHistoryRepository demandHistoryRepository;
    private final DemandPredictionRepository demandPredictionRepository;
    private final MaintenancePredictionRepository maintenancePredictionRepository;
    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final WorkOrderRepository workOrderRepository;
    private final NotificationService notificationService;

    public AiIntegrationService(
            RestTemplate restTemplate,
            SparePartRepository sparePartRepository,
            MachineRepository machineRepository,
            DemandHistoryRepository demandHistoryRepository,
            DemandPredictionRepository demandPredictionRepository,
            MaintenancePredictionRepository maintenancePredictionRepository,
            MaintenanceRecordRepository maintenanceRecordRepository,
            WorkOrderRepository workOrderRepository,
            NotificationService notificationService) {
        this.restTemplate = restTemplate;
        this.sparePartRepository = sparePartRepository;
        this.machineRepository = machineRepository;
        this.demandHistoryRepository = demandHistoryRepository;
        this.demandPredictionRepository = demandPredictionRepository;
        this.maintenancePredictionRepository = maintenancePredictionRepository;
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.workOrderRepository = workOrderRepository;
        this.notificationService = notificationService;
    }

    private String getBaseAiUrl() {
        String base = aiServiceUrl == null ? "http://localhost:8000" : aiServiceUrl.trim();
        if (!base.startsWith("http://") && !base.startsWith("https://")) {
            base = "http://" + base;
        }
        return base.replaceAll("/+$", "");
    }

    public Map<String, Object> getModelStatus() {
        try {
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    getBaseAiUrl() + "/model-status",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {});
            return response.getBody();
        } catch (Exception ex) {
            Map<String, Object> fallback = new LinkedHashMap<>();
            fallback.put("status", "UNAVAILABLE");
            fallback.put("error", "AI Service unreachable at " + getBaseAiUrl() + ": " + ex.getMessage());
            return fallback;
        }
    }

    public DemandPrediction predictDemandForPart(Long partId) {
        SparePart part = sparePartRepository.findById(partId)
                .orElseThrow(() -> new ResourceNotFoundException("Spare part not found: " + partId));

        List<DemandHistory> history = demandHistoryRepository.findBySparePartIdOrderByRecordMonthAsc(partId);
        DemandHistory latest = history.isEmpty() ? null : history.get(history.size() - 1);

        FastApiDemandRequest req = new FastApiDemandRequest();
        req.setSparePartId(part.getId());
        req.setPreviousConsumption(latest != null ? latest.getPreviousConsumption() : Math.max(2, part.getMinimumStockLevel()));
        req.setMonthlyDemand(latest != null ? latest.getMonthlyDemand() : Math.max(3, part.getMinimumStockLevel() * 0.9));
        req.setHistoricalMaintenanceFrequency(latest != null ? latest.getMaintenanceFrequency() : 3);
        req.setMachineUsage(latest != null ? latest.getMachineUsageHours() : (part.getMachine() != null ? 420.0 : 300.0));
        req.setProductionSchedule(latest != null ? latest.getProductionScheduleLevel() : 1.05);
        req.setSeasonalDemandPattern(latest != null ? latest.getSeasonalIndex() : 1.02);
        req.setSupplierLeadTime(part.getSupplierLeadTimeDays() != null ? part.getSupplierLeadTimeDays() : 7);
        req.setCurrentStock(part.getAvailableQuantity());
        req.setMinimumStockLevel(part.getMinimumStockLevel());

        FastApiDemandResponse aiResp = restTemplate.postForObject(
                getBaseAiUrl() + "/predict-demand", req, FastApiDemandResponse.class);

        if (aiResp == null) {
            throw new IllegalStateException("Empty response from AI demand prediction service");
        }

        int currentStock = part.getAvailableQuantity();
        int expectedReq = aiResp.getExpectedRequirement();
        int availableAfter = currentStock - expectedReq;
        int safetyBuffer = Math.max(part.getMinimumStockLevel(), (int) Math.ceil(expectedReq * (part.getSupplierLeadTimeDays() / 30.0)));
        int reorderQty = Math.max(0, (expectedReq + safetyBuffer) - currentStock);

        ShortageRisk shortageRisk;
        if (availableAfter < 0 || currentStock == 0) {
            shortageRisk = ShortageRisk.CRITICAL_SHORTAGE;
        } else if (availableAfter < part.getMinimumStockLevel()) {
            shortageRisk = ShortageRisk.LOW_STOCK;
        } else {
            shortageRisk = ShortageRisk.SUFFICIENT_STOCK;
        }

        DemandPrediction prediction = new DemandPrediction();
        prediction.setSparePart(part);
        prediction.setPredictedNextMonth(aiResp.getPredictedNextMonth());
        prediction.setPredictedNextThreeMonths(aiResp.getPredictedNextThreeMonths());
        prediction.setExpectedRequirement(expectedReq);
        prediction.setCurrentStock(currentStock);
        prediction.setAvailableAfterDemand(availableAfter);
        prediction.setRecommendedReorderQty(reorderQty);
        prediction.setShortageRisk(shortageRisk);
        prediction.setConfidenceScore(aiResp.getConfidenceScore());
        prediction.setModelR2Score(aiResp.getModelR2Score());
        prediction.setModelMae(aiResp.getModelMae());
        prediction.setExplanation(aiResp.getExplanation());
        prediction.setPredictedAt(LocalDateTime.now());

        DemandPrediction saved = demandPredictionRepository.save(prediction);

        if (shortageRisk == ShortageRisk.CRITICAL_SHORTAGE) {
            notificationService.create(
                    "Critical Shortage: " + part.getName(),
                    String.format("Predicted demand (%d units) exceeds available stock (%d units). Recommended reorder: %d units (Lead time: %d days).",
                            expectedReq, currentStock, reorderQty, part.getSupplierLeadTimeDays()),
                    NotificationType.CRITICAL_SHORTAGE,
                    NotificationSeverity.CRITICAL,
                    TargetRole.ADMIN,
                    "SPARE_PART",
                    part.getId()
            );
        } else if (shortageRisk == ShortageRisk.LOW_STOCK) {
            notificationService.create(
                    "Reorder Recommended: " + part.getName(),
                    String.format("Post-demand stock (%d) drops below minimum (%d). Suggested reorder: %d units.",
                            availableAfter, part.getMinimumStockLevel(), reorderQty),
                    NotificationType.REORDER_RECOMMENDATION,
                    NotificationSeverity.WARNING,
                    TargetRole.ADMIN,
                    "SPARE_PART",
                    part.getId()
            );
        }

        return saved;
    }

    public List<DemandPrediction> predictDemandForAllParts() {
        List<SparePart> parts = sparePartRepository.findAll();
        List<DemandPrediction> results = new ArrayList<>();
        for (SparePart part : parts) {
            results.add(predictDemandForPart(part.getId()));
        }
        return results;
    }

    public MaintenancePrediction predictMaintenanceForMachine(Long machineId) {
        Machine machine = machineRepository.findById(machineId)
                .orElseThrow(() -> new ResourceNotFoundException("Machine not found: " + machineId));

        long maintCount = maintenanceRecordRepository.countByMachineId(machineId);
        long woCount = workOrderRepository.countByMachineId(machineId);
        int critVal = switch (machine.getCriticalityLevel()) {
            case HIGH -> 3;
            case MEDIUM -> 2;
            case LOW -> 1;
        };

        FastApiMaintenanceRequest req = new FastApiMaintenanceRequest();
        req.setMachineId(machine.getId());
        req.setOperatingHours(machine.getOperatingHours());
        req.setPreviousBreakdowns(machine.getPreviousBreakdowns());
        req.setMaintenanceHistoryCount((int) Math.max(1, maintCount));
        req.setEquipmentReadings(machine.getEquipmentHealthScore());
        req.setWorkOrderHistoryCount((int) woCount);
        req.setMachineCriticality(critVal);
        req.setProductionImportance(machine.getProductionImportance());

        FastApiMaintenanceResponse aiResp = restTemplate.postForObject(
                getBaseAiUrl() + "/predict-maintenance-risk", req, FastApiMaintenanceResponse.class);

        if (aiResp == null) {
            throw new IllegalStateException("Empty response from AI maintenance risk service");
        }

        RiskLevel riskLevel = RiskLevel.valueOf(aiResp.getRiskLevel());
        MaintenancePrediction prediction = new MaintenancePrediction();
        prediction.setMachine(machine);
        prediction.setRiskLevel(riskLevel);
        prediction.setRiskProbability(aiResp.getRiskProbability());
        prediction.setPriorityScore(aiResp.getPriorityScore());
        prediction.setOperatingHours(machine.getOperatingHours());
        prediction.setPreviousBreakdowns(machine.getPreviousBreakdowns());
        prediction.setEquipmentHealthScore(machine.getEquipmentHealthScore());
        prediction.setRecommendedAction(aiResp.getRecommendedAction());
        prediction.setExplanation(aiResp.getExplanation());
        prediction.setPredictedAt(LocalDateTime.now());

        MaintenancePrediction saved = maintenancePredictionRepository.save(prediction);

        if (riskLevel == RiskLevel.HIGH_RISK) {
            notificationService.create(
                    "High Maintenance Risk: " + machine.getName(),
                    String.format("Priority Score: %.1f/100. %s", aiResp.getPriorityScore(), aiResp.getExplanation()),
                    NotificationType.HIGH_RISK_MACHINE,
                    NotificationSeverity.CRITICAL,
                    TargetRole.ALL,
                    "MACHINE",
                    machine.getId()
            );
        }

        return saved;
    }

    public List<MaintenancePrediction> predictMaintenanceForAllMachines() {
        List<Machine> machines = machineRepository.findAll();
        List<MaintenancePrediction> results = new ArrayList<>();
        for (Machine m : machines) {
            results.add(predictMaintenanceForMachine(m.getId()));
        }
        return results;
    }

    public List<RecommendationDto> getExplainableRecommendations() {
        List<DemandPrediction> demandPreds = demandPredictionRepository.findLatestPredictionsPerPart();
        List<MaintenancePrediction> maintPreds = maintenancePredictionRepository.findLatestPredictionsPerMachine();

        Map<Long, MaintenancePrediction> maintByMachine = new HashMap<>();
        for (MaintenancePrediction mp : maintPreds) {
            maintByMachine.put(mp.getMachine().getId(), mp);
        }

        List<RecommendationDto> recommendations = new ArrayList<>();
        for (DemandPrediction dp : demandPreds) {
            SparePart part = dp.getSparePart();
            Machine machine = part.getMachine();
            MaintenancePrediction mp = machine != null ? maintByMachine.get(machine.getId()) : null;

            RecommendationDto rec = new RecommendationDto();
            rec.setMachineName(machine != null ? machine.getName() : "Plant General");
            rec.setMachineCode(machine != null ? machine.getMachineCode() : "N/A");
            rec.setSparePartName(part.getName());
            rec.setSparePartCode(part.getPartCode());
            rec.setAvailableStock(dp.getCurrentStock());
            rec.setPredictedDemand(dp.getExpectedRequirement());
            rec.setRecommendedReorderQty(dp.getRecommendedReorderQty());
            rec.setSupplierLeadTimeDays(part.getSupplierLeadTimeDays());
            rec.setShortageRisk(dp.getShortageRisk().name());

            if (dp.getRecommendedReorderQty() > 0) {
                rec.setReorderRecommendation(String.format(
                        "Reorder %d units, subject to %d-day supplier lead time and safety stock.",
                        dp.getRecommendedReorderQty(), part.getSupplierLeadTimeDays()));
                rec.setReorderReason(dp.getCurrentStock() < dp.getExpectedRequirement()
                        ? "Predicted demand exceeds available inventory."
                        : "Post-demand stock falls below minimum safety stock level.");
            } else {
                rec.setReorderRecommendation("No immediate reorder needed.");
                rec.setReorderReason("Available inventory covers predicted demand and safety buffer.");
            }

            if (mp != null) {
                String priorityLabel = switch (mp.getRiskLevel()) {
                    case HIGH_RISK -> "HIGH";
                    case MEDIUM_RISK -> "MEDIUM";
                    case LOW_RISK -> "LOW";
                };
                rec.setMaintenancePriority(priorityLabel);
                rec.setPriorityScore(mp.getPriorityScore());
                rec.setMaintenanceReason(mp.getExplanation());
            } else {
                rec.setMaintenancePriority(machine != null ? machine.getCriticalityLevel().name() : "LOW");
                rec.setPriorityScore(0.0);
                rec.setMaintenanceReason("Run AI maintenance prediction to evaluate machine risk.");
            }
            recommendations.add(rec);
        }

        recommendations.sort(Comparator.comparingDouble(RecommendationDto::getPriorityScore).reversed());
        return recommendations;
    }
}
