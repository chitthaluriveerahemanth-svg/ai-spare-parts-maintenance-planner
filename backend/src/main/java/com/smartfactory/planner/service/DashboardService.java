package com.smartfactory.planner.service;

import com.smartfactory.planner.dto.DashboardSummaryDto;
import com.smartfactory.planner.entity.*;
import com.smartfactory.planner.entity.Enums.*;
import com.smartfactory.planner.repository.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DashboardService {

    private final MachineRepository machineRepository;
    private final SparePartRepository sparePartRepository;
    private final WorkOrderRepository workOrderRepository;
    private final DemandHistoryRepository demandHistoryRepository;
    private final DemandPredictionRepository demandPredictionRepository;
    private final MaintenancePredictionRepository maintenancePredictionRepository;

    public DashboardService(
            MachineRepository machineRepository,
            SparePartRepository sparePartRepository,
            WorkOrderRepository workOrderRepository,
            DemandHistoryRepository demandHistoryRepository,
            DemandPredictionRepository demandPredictionRepository,
            MaintenancePredictionRepository maintenancePredictionRepository) {
        this.machineRepository = machineRepository;
        this.sparePartRepository = sparePartRepository;
        this.workOrderRepository = workOrderRepository;
        this.demandHistoryRepository = demandHistoryRepository;
        this.demandPredictionRepository = demandPredictionRepository;
        this.maintenancePredictionRepository = maintenancePredictionRepository;
    }

    public DashboardSummaryDto getSummary() {
        DashboardSummaryDto dto = new DashboardSummaryDto();

        List<Machine> machines = machineRepository.findAll();
        List<SparePart> parts = sparePartRepository.findAll();
        List<WorkOrder> workOrders = workOrderRepository.findAll();
        List<DemandPrediction> demandPreds = demandPredictionRepository.findLatestPredictionsPerPart();
        List<MaintenancePrediction> maintPreds = maintenancePredictionRepository.findLatestPredictionsPerMachine();

        long totalUnits = parts.stream().mapToLong(SparePart::getAvailableQuantity).sum();
        long lowStock = parts.stream().filter(p -> p.getAvailableQuantity() > 0 && p.getAvailableQuantity() <= p.getMinimumStockLevel()).count();
        long outOfStock = parts.stream().filter(p -> p.getAvailableQuantity() == 0).count();
        long criticalParts = parts.stream().filter(p -> p.getCriticalityLevel() == CriticalityLevel.HIGH).count();
        long pendingTasks = workOrders.stream().filter(w -> w.getStatus() != WorkOrderStatus.COMPLETED).count();
        long highRiskMachines = maintPreds.stream().filter(mp -> mp.getRiskLevel() == RiskLevel.HIGH_RISK).count();
        if (highRiskMachines == 0) {
            highRiskMachines = machines.stream().filter(m -> m.getOperatingStatus() == OperatingStatus.CRITICAL || m.getEquipmentHealthScore() < 55.0).count();
        }
        double predictedDemand = demandPreds.stream().mapToDouble(DemandPrediction::getPredictedNextMonth).sum();

        dto.setTotalMachines(machines.size());
        dto.setTotalSpareParts(parts.size());
        dto.setAvailableInventoryUnits(totalUnits);
        dto.setLowStockItems(lowStock + outOfStock);
        dto.setOutOfStockItems(outOfStock);
        dto.setCriticalSpareParts(criticalParts);
        dto.setPendingMaintenanceTasks(pendingTasks);
        dto.setHighRiskMachines(highRiskMachines);
        dto.setPredictedSparePartsDemand(Math.round(predictedDemand * 10.0) / 10.0);

        // 1. Monthly consumption chart (aggregated from demand_history)
        Map<String, Integer> monthlyTotals = new TreeMap<>();
        for (DemandHistory dh : demandHistoryRepository.findAllByOrderByRecordMonthAsc()) {
            monthlyTotals.merge(dh.getRecordMonth(), dh.getPreviousConsumption(), Integer::sum);
        }
        List<Map<String, Object>> monthlyChart = new ArrayList<>();
        monthlyTotals.forEach((month, total) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("month", month);
            item.put("consumption", total);
            monthlyChart.add(item);
        });
        dto.setMonthlyConsumptionChart(monthlyChart);

        // 2. Inventory status chart
        long sufficient = parts.size() - lowStock - outOfStock;
        dto.setInventoryStatusChart(List.of(
                Map.of("name", "Sufficient Stock", "value", sufficient, "color", "#10b981"),
                Map.of("name", "Low Stock", "value", lowStock, "color", "#f59e0b"),
                Map.of("name", "Out of Stock", "value", outOfStock, "color", "#ef4444")
        ));

        // 3. Demand forecasting chart (top 8 parts: current stock vs predicted next month vs 3-month)
        List<Map<String, Object>> forecastChart = new ArrayList<>();
        demandPreds.stream().limit(8).forEach(dp -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("part", dp.getSparePart().getPartCode());
            row.put("name", dp.getSparePart().getName());
            row.put("currentStock", dp.getCurrentStock());
            row.put("predicted1M", Math.round(dp.getPredictedNextMonth() * 10.0) / 10.0);
            row.put("predicted3M", Math.round(dp.getPredictedNextThreeMonths() * 10.0) / 10.0);
            forecastChart.add(row);
        });
        dto.setDemandForecastChart(forecastChart);

        // 4. Machine maintenance risk chart
        long high = maintPreds.stream().filter(m -> m.getRiskLevel() == RiskLevel.HIGH_RISK).count();
        long med = maintPreds.stream().filter(m -> m.getRiskLevel() == RiskLevel.MEDIUM_RISK).count();
        long low = maintPreds.stream().filter(m -> m.getRiskLevel() == RiskLevel.LOW_RISK).count();
        dto.setMachineRiskChart(List.of(
                Map.of("risk", "High Risk", "count", high, "color", "#ef4444"),
                Map.of("risk", "Medium Risk", "count", med, "color", "#f59e0b"),
                Map.of("risk", "Low Risk", "count", low, "color", "#10b981")
        ));

        // 5. Maintenance completion statistics
        long completed = workOrders.stream().filter(w -> w.getStatus() == WorkOrderStatus.COMPLETED).count();
        long inProgress = workOrders.stream().filter(w -> w.getStatus() == WorkOrderStatus.IN_PROGRESS).count();
        long pending = workOrders.stream().filter(w -> w.getStatus() == WorkOrderStatus.PENDING).count();
        dto.setMaintenanceCompletionChart(List.of(
                Map.of("status", "Completed", "count", completed, "color", "#10b981"),
                Map.of("status", "In Progress", "count", inProgress, "color", "#3b82f6"),
                Map.of("status", "Pending", "count", pending, "color", "#f59e0b")
        ));

        return dto;
    }
}
