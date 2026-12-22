package com.smartfactory.planner.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class AiDtos {

    public static class FastApiDemandRequest {
        @JsonProperty("spare_part_id")
        private Long sparePartId;
        @JsonProperty("previous_consumption")
        private double previousConsumption;
        @JsonProperty("monthly_demand")
        private double monthlyDemand;
        @JsonProperty("historical_maintenance_frequency")
        private int historicalMaintenanceFrequency;
        @JsonProperty("machine_usage")
        private double machineUsage;
        @JsonProperty("production_schedule")
        private double productionSchedule;
        @JsonProperty("seasonal_demand_pattern")
        private double seasonalDemandPattern;
        @JsonProperty("supplier_lead_time")
        private int supplierLeadTime;
        @JsonProperty("current_stock")
        private int currentStock;
        @JsonProperty("minimum_stock_level")
        private int minimumStockLevel;

        public Long getSparePartId() { return sparePartId; }
        public void setSparePartId(Long sparePartId) { this.sparePartId = sparePartId; }
        public double getPreviousConsumption() { return previousConsumption; }
        public void setPreviousConsumption(double previousConsumption) { this.previousConsumption = previousConsumption; }
        public double getMonthlyDemand() { return monthlyDemand; }
        public void setMonthlyDemand(double monthlyDemand) { this.monthlyDemand = monthlyDemand; }
        public int getHistoricalMaintenanceFrequency() { return historicalMaintenanceFrequency; }
        public void setHistoricalMaintenanceFrequency(int historicalMaintenanceFrequency) { this.historicalMaintenanceFrequency = historicalMaintenanceFrequency; }
        public double getMachineUsage() { return machineUsage; }
        public void setMachineUsage(double machineUsage) { this.machineUsage = machineUsage; }
        public double getProductionSchedule() { return productionSchedule; }
        public void setProductionSchedule(double productionSchedule) { this.productionSchedule = productionSchedule; }
        public double getSeasonalDemandPattern() { return seasonalDemandPattern; }
        public void setSeasonalDemandPattern(double seasonalDemandPattern) { this.seasonalDemandPattern = seasonalDemandPattern; }
        public int getSupplierLeadTime() { return supplierLeadTime; }
        public void setSupplierLeadTime(int supplierLeadTime) { this.supplierLeadTime = supplierLeadTime; }
        public int getCurrentStock() { return currentStock; }
        public void setCurrentStock(int currentStock) { this.currentStock = currentStock; }
        public int getMinimumStockLevel() { return minimumStockLevel; }
        public void setMinimumStockLevel(int minimumStockLevel) { this.minimumStockLevel = minimumStockLevel; }
    }

    public static class FastApiDemandResponse {
        @JsonProperty("spare_part_id")
        private Long sparePartId;
        @JsonProperty("predicted_next_month")
        private double predictedNextMonth;
        @JsonProperty("predicted_next_three_months")
        private double predictedNextThreeMonths;
        @JsonProperty("expected_requirement")
        private int expectedRequirement;
        @JsonProperty("confidence_score")
        private double confidenceScore;
        @JsonProperty("model_r2_score")
        private double modelR2Score;
        @JsonProperty("model_mae")
        private double modelMae;
        private String explanation;

        public Long getSparePartId() { return sparePartId; }
        public void setSparePartId(Long sparePartId) { this.sparePartId = sparePartId; }
        public double getPredictedNextMonth() { return predictedNextMonth; }
        public void setPredictedNextMonth(double predictedNextMonth) { this.predictedNextMonth = predictedNextMonth; }
        public double getPredictedNextThreeMonths() { return predictedNextThreeMonths; }
        public void setPredictedNextThreeMonths(double predictedNextThreeMonths) { this.predictedNextThreeMonths = predictedNextThreeMonths; }
        public int getExpectedRequirement() { return expectedRequirement; }
        public void setExpectedRequirement(int expectedRequirement) { this.expectedRequirement = expectedRequirement; }
        public double getConfidenceScore() { return confidenceScore; }
        public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }
        public double getModelR2Score() { return modelR2Score; }
        public void setModelR2Score(double modelR2Score) { this.modelR2Score = modelR2Score; }
        public double getModelMae() { return modelMae; }
        public void setModelMae(double modelMae) { this.modelMae = modelMae; }
        public String getExplanation() { return explanation; }
        public void setExplanation(String explanation) { this.explanation = explanation; }
    }

    public static class FastApiMaintenanceRequest {
        @JsonProperty("machine_id")
        private Long machineId;
        @JsonProperty("operating_hours")
        private double operatingHours;
        @JsonProperty("previous_breakdowns")
        private int previousBreakdowns;
        @JsonProperty("maintenance_history_count")
        private int maintenanceHistoryCount;
        @JsonProperty("equipment_readings")
        private double equipmentReadings;
        @JsonProperty("work_order_history_count")
        private int workOrderHistoryCount;
        @JsonProperty("machine_criticality")
        private int machineCriticality;
        @JsonProperty("production_importance")
        private int productionImportance;

        public Long getMachineId() { return machineId; }
        public void setMachineId(Long machineId) { this.machineId = machineId; }
        public double getOperatingHours() { return operatingHours; }
        public void setOperatingHours(double operatingHours) { this.operatingHours = operatingHours; }
        public int getPreviousBreakdowns() { return previousBreakdowns; }
        public void setPreviousBreakdowns(int previousBreakdowns) { this.previousBreakdowns = previousBreakdowns; }
        public int getMaintenanceHistoryCount() { return maintenanceHistoryCount; }
        public void setMaintenanceHistoryCount(int maintenanceHistoryCount) { this.maintenanceHistoryCount = maintenanceHistoryCount; }
        public double getEquipmentReadings() { return equipmentReadings; }
        public void setEquipmentReadings(double equipmentReadings) { this.equipmentReadings = equipmentReadings; }
        public int getWorkOrderHistoryCount() { return workOrderHistoryCount; }
        public void setWorkOrderHistoryCount(int workOrderHistoryCount) { this.workOrderHistoryCount = workOrderHistoryCount; }
        public int getMachineCriticality() { return machineCriticality; }
        public void setMachineCriticality(int machineCriticality) { this.machineCriticality = machineCriticality; }
        public int getProductionImportance() { return productionImportance; }
        public void setProductionImportance(int productionImportance) { this.productionImportance = productionImportance; }
    }

    public static class FastApiMaintenanceResponse {
        @JsonProperty("machine_id")
        private Long machineId;
        @JsonProperty("risk_level")
        private String riskLevel;
        @JsonProperty("risk_probability")
        private double riskProbability;
        @JsonProperty("priority_score")
        private double priorityScore;
        @JsonProperty("recommended_action")
        private String recommendedAction;
        private List<String> reasons;
        private String explanation;

        public Long getMachineId() { return machineId; }
        public void setMachineId(Long machineId) { this.machineId = machineId; }
        public String getRiskLevel() { return riskLevel; }
        public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
        public double getRiskProbability() { return riskProbability; }
        public void setRiskProbability(double riskProbability) { this.riskProbability = riskProbability; }
        public double getPriorityScore() { return priorityScore; }
        public void setPriorityScore(double priorityScore) { this.priorityScore = priorityScore; }
        public String getRecommendedAction() { return recommendedAction; }
        public void setRecommendedAction(String recommendedAction) { this.recommendedAction = recommendedAction; }
        public List<String> getReasons() { return reasons; }
        public void setReasons(List<String> reasons) { this.reasons = reasons; }
        public String getExplanation() { return explanation; }
        public void setExplanation(String explanation) { this.explanation = explanation; }
    }

    public static class RecommendationDto {
        private String machineName;
        private String machineCode;
        private String sparePartName;
        private String sparePartCode;
        private int availableStock;
        private int predictedDemand;
        private int recommendedReorderQty;
        private int supplierLeadTimeDays;
        private String shortageRisk;
        private String reorderRecommendation;
        private String reorderReason;
        private String maintenancePriority;
        private double priorityScore;
        private String maintenanceReason;

        public String getMachineName() { return machineName; }
        public void setMachineName(String machineName) { this.machineName = machineName; }
        public String getMachineCode() { return machineCode; }
        public void setMachineCode(String machineCode) { this.machineCode = machineCode; }
        public String getSparePartName() { return sparePartName; }
        public void setSparePartName(String sparePartName) { this.sparePartName = sparePartName; }
        public String getSparePartCode() { return sparePartCode; }
        public void setSparePartCode(String sparePartCode) { this.sparePartCode = sparePartCode; }
        public int getAvailableStock() { return availableStock; }
        public void setAvailableStock(int availableStock) { this.availableStock = availableStock; }
        public int getPredictedDemand() { return predictedDemand; }
        public void setPredictedDemand(int predictedDemand) { this.predictedDemand = predictedDemand; }
        public int getRecommendedReorderQty() { return recommendedReorderQty; }
        public void setRecommendedReorderQty(int recommendedReorderQty) { this.recommendedReorderQty = recommendedReorderQty; }
        public int getSupplierLeadTimeDays() { return supplierLeadTimeDays; }
        public void setSupplierLeadTimeDays(int supplierLeadTimeDays) { this.supplierLeadTimeDays = supplierLeadTimeDays; }
        public String getShortageRisk() { return shortageRisk; }
        public void setShortageRisk(String shortageRisk) { this.shortageRisk = shortageRisk; }
        public String getReorderRecommendation() { return reorderRecommendation; }
        public void setReorderRecommendation(String reorderRecommendation) { this.reorderRecommendation = reorderRecommendation; }
        public String getReorderReason() { return reorderReason; }
        public void setReorderReason(String reorderReason) { this.reorderReason = reorderReason; }
        public String getMaintenancePriority() { return maintenancePriority; }
        public void setMaintenancePriority(String maintenancePriority) { this.maintenancePriority = maintenancePriority; }
        public double getPriorityScore() { return priorityScore; }
        public void setPriorityScore(double priorityScore) { this.priorityScore = priorityScore; }
        public String getMaintenanceReason() { return maintenanceReason; }
        public void setMaintenanceReason(String maintenanceReason) { this.maintenanceReason = maintenanceReason; }
    }
}
