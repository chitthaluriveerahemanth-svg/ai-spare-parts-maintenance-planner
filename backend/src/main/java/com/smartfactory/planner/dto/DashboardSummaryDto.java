package com.smartfactory.planner.dto;

import java.util.List;
import java.util.Map;

public class DashboardSummaryDto {
    private long totalMachines;
    private long totalSpareParts;
    private long availableInventoryUnits;
    private long lowStockItems;
    private long outOfStockItems;
    private long criticalSpareParts;
    private long pendingMaintenanceTasks;
    private long highRiskMachines;
    private double predictedSparePartsDemand;

    private List<Map<String, Object>> monthlyConsumptionChart;
    private List<Map<String, Object>> inventoryStatusChart;
    private List<Map<String, Object>> demandForecastChart;
    private List<Map<String, Object>> machineRiskChart;
    private List<Map<String, Object>> maintenanceCompletionChart;

    public long getTotalMachines() { return totalMachines; }
    public void setTotalMachines(long totalMachines) { this.totalMachines = totalMachines; }
    public long getTotalSpareParts() { return totalSpareParts; }
    public void setTotalSpareParts(long totalSpareParts) { this.totalSpareParts = totalSpareParts; }
    public long getAvailableInventoryUnits() { return availableInventoryUnits; }
    public void setAvailableInventoryUnits(long availableInventoryUnits) { this.availableInventoryUnits = availableInventoryUnits; }
    public long getLowStockItems() { return lowStockItems; }
    public void setLowStockItems(long lowStockItems) { this.lowStockItems = lowStockItems; }
    public long getOutOfStockItems() { return outOfStockItems; }
    public void setOutOfStockItems(long outOfStockItems) { this.outOfStockItems = outOfStockItems; }
    public long getCriticalSpareParts() { return criticalSpareParts; }
    public void setCriticalSpareParts(long criticalSpareParts) { this.criticalSpareParts = criticalSpareParts; }
    public long getPendingMaintenanceTasks() { return pendingMaintenanceTasks; }
    public void setPendingMaintenanceTasks(long pendingMaintenanceTasks) { this.pendingMaintenanceTasks = pendingMaintenanceTasks; }
    public long getHighRiskMachines() { return highRiskMachines; }
    public void setHighRiskMachines(long highRiskMachines) { this.highRiskMachines = highRiskMachines; }
    public double getPredictedSparePartsDemand() { return predictedSparePartsDemand; }
    public void setPredictedSparePartsDemand(double predictedSparePartsDemand) { this.predictedSparePartsDemand = predictedSparePartsDemand; }

    public List<Map<String, Object>> getMonthlyConsumptionChart() { return monthlyConsumptionChart; }
    public void setMonthlyConsumptionChart(List<Map<String, Object>> monthlyConsumptionChart) { this.monthlyConsumptionChart = monthlyConsumptionChart; }
    public List<Map<String, Object>> getInventoryStatusChart() { return inventoryStatusChart; }
    public void setInventoryStatusChart(List<Map<String, Object>> inventoryStatusChart) { this.inventoryStatusChart = inventoryStatusChart; }
    public List<Map<String, Object>> getDemandForecastChart() { return demandForecastChart; }
    public void setDemandForecastChart(List<Map<String, Object>> demandForecastChart) { this.demandForecastChart = demandForecastChart; }
    public List<Map<String, Object>> getMachineRiskChart() { return machineRiskChart; }
    public void setMachineRiskChart(List<Map<String, Object>> machineRiskChart) { this.machineRiskChart = machineRiskChart; }
    public List<Map<String, Object>> getMaintenanceCompletionChart() { return maintenanceCompletionChart; }
    public void setMaintenanceCompletionChart(List<Map<String, Object>> maintenanceCompletionChart) { this.maintenanceCompletionChart = maintenanceCompletionChart; }
}
