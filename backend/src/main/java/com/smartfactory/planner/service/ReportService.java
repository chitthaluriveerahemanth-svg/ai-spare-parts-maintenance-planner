package com.smartfactory.planner.service;

import com.smartfactory.planner.entity.*;
import com.smartfactory.planner.entity.Enums.ShortageRisk;
import com.smartfactory.planner.repository.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ReportService {

    private final DemandHistoryRepository demandHistoryRepository;
    private final SparePartRepository sparePartRepository;
    private final DemandPredictionRepository demandPredictionRepository;
    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final MaintenancePredictionRepository maintenancePredictionRepository;

    public ReportService(
            DemandHistoryRepository demandHistoryRepository,
            SparePartRepository sparePartRepository,
            DemandPredictionRepository demandPredictionRepository,
            MaintenanceRecordRepository maintenanceRecordRepository,
            MaintenancePredictionRepository maintenancePredictionRepository) {
        this.demandHistoryRepository = demandHistoryRepository;
        this.sparePartRepository = sparePartRepository;
        this.demandPredictionRepository = demandPredictionRepository;
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.maintenancePredictionRepository = maintenancePredictionRepository;
    }

    public List<Map<String, Object>> getReportData(String type) {
        return switch (type.toLowerCase()) {
            case "consumption" -> getConsumptionReport();
            case "inventory" -> getInventoryReport();
            case "predicted-demand" -> getPredictedDemandReport();
            case "maintenance-history" -> getMaintenanceHistoryReport();
            case "maintenance-priority" -> getMaintenancePriorityReport();
            case "stock-shortage" -> getStockShortageReport();
            default -> throw new IllegalArgumentException("Unknown report type: " + type);
        };
    }

    public String exportCsv(String type) {
        List<Map<String, Object>> rows = getReportData(type);
        if (rows.isEmpty()) {
            return "No data available\n";
        }
        StringBuilder sb = new StringBuilder();
        List<String> headers = new ArrayList<>(rows.get(0).keySet());
        sb.append(String.join(",", headers)).append("\n");
        for (Map<String, Object> row : rows) {
            List<String> values = new ArrayList<>();
            for (String h : headers) {
                Object val = row.get(h);
                String str = val == null ? "" : val.toString().replace("\"", "\"\"");
                values.add("\"" + str + "\"");
            }
            sb.append(String.join(",", values)).append("\n");
        }
        return sb.toString();
    }

    private List<Map<String, Object>> getConsumptionReport() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (DemandHistory dh : demandHistoryRepository.findAllByOrderByRecordMonthAsc()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("partCode", dh.getSparePart().getPartCode());
            row.put("partName", dh.getSparePart().getName());
            row.put("month", dh.getRecordMonth());
            row.put("previousConsumption", dh.getPreviousConsumption());
            row.put("monthlyDemand", dh.getMonthlyDemand());
            row.put("machineUsageHours", dh.getMachineUsageHours());
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> getInventoryReport() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (SparePart sp : sparePartRepository.findAll()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("partCode", sp.getPartCode());
            row.put("partName", sp.getName());
            row.put("category", sp.getCategory());
            row.put("machine", sp.getMachine() != null ? sp.getMachine().getName() : "General");
            row.put("availableQty", sp.getAvailableQuantity());
            row.put("minStockLevel", sp.getMinimumStockLevel());
            row.put("unitPrice", sp.getUnitPrice());
            row.put("criticality", sp.getCriticalityLevel().name());
            row.put("status", sp.getAvailableQuantity() == 0 ? "OUT_OF_STOCK"
                    : sp.getAvailableQuantity() <= sp.getMinimumStockLevel() ? "LOW_STOCK" : "SUFFICIENT");
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> getPredictedDemandReport() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (DemandPrediction dp : demandPredictionRepository.findLatestPredictionsPerPart()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("partCode", dp.getSparePart().getPartCode());
            row.put("partName", dp.getSparePart().getName());
            row.put("currentStock", dp.getCurrentStock());
            row.put("predictedNextMonth", dp.getPredictedNextMonth());
            row.put("predictedNext3Months", dp.getPredictedNextThreeMonths());
            row.put("recommendedReorder", dp.getRecommendedReorderQty());
            row.put("shortageRisk", dp.getShortageRisk().name());
            row.put("confidence", dp.getConfidenceScore());
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> getMaintenanceHistoryReport() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (MaintenanceRecord mr : maintenanceRecordRepository.findAllByOrderByMaintenanceDateDesc()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("machineCode", mr.getMachine().getMachineCode());
            row.put("machineName", mr.getMachine().getName());
            row.put("type", mr.getMaintenanceType().name());
            row.put("date", mr.getMaintenanceDate().toString());
            row.put("downtimeHours", mr.getDowntimeHours());
            row.put("cost", mr.getCost());
            row.put("status", mr.getStatus().name());
            row.put("description", mr.getDescription());
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> getMaintenancePriorityReport() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (MaintenancePrediction mp : maintenancePredictionRepository.findLatestPredictionsPerMachine()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("machineCode", mp.getMachine().getMachineCode());
            row.put("machineName", mp.getMachine().getName());
            row.put("department", mp.getMachine().getDepartment());
            row.put("riskLevel", mp.getRiskLevel().name());
            row.put("priorityScore", mp.getPriorityScore());
            row.put("riskProbability", mp.getRiskProbability());
            row.put("operatingHours", mp.getOperatingHours());
            row.put("recommendedAction", mp.getRecommendedAction());
            list.add(row);
        }
        return list;
    }

    private List<Map<String, Object>> getStockShortageReport() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (DemandPrediction dp : demandPredictionRepository.findLatestPredictionsPerPart()) {
            if (dp.getShortageRisk() != ShortageRisk.SUFFICIENT_STOCK) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("partCode", dp.getSparePart().getPartCode());
                row.put("partName", dp.getSparePart().getName());
                row.put("currentStock", dp.getCurrentStock());
                row.put("expectedDemand", dp.getExpectedRequirement());
                row.put("availableAfterDemand", dp.getAvailableAfterDemand());
                row.put("recommendedReorder", dp.getRecommendedReorderQty());
                row.put("leadTimeDays", dp.getSparePart().getSupplierLeadTimeDays());
                row.put("shortageRisk", dp.getShortageRisk().name());
                list.add(row);
            }
        }
        return list;
    }
}
