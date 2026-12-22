package com.smartfactory.planner.dto;

import com.smartfactory.planner.entity.Enums.CriticalityLevel;
import com.smartfactory.planner.entity.Enums.OperatingStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class MachineRequest {
    @NotBlank(message = "Machine code is required")
    private String machineCode;

    @NotBlank(message = "Machine name is required")
    private String name;

    @NotBlank(message = "Machine type is required")
    private String machineType;

    @NotBlank(message = "Department is required")
    private String department;

    @NotNull(message = "Installation date is required")
    private LocalDate installationDate;

    private OperatingStatus operatingStatus = OperatingStatus.OPERATIONAL;
    private CriticalityLevel criticalityLevel = CriticalityLevel.MEDIUM;
    private Double operatingHours = 0.0;
    private Integer previousBreakdowns = 0;
    private Double equipmentHealthScore = 85.0;
    private Integer productionImportance = 5;
    private LocalDate lastMaintenanceDate;
    private LocalDate nextMaintenanceDate;
    private Long assignedStaffId;

    public String getMachineCode() { return machineCode; }
    public void setMachineCode(String machineCode) { this.machineCode = machineCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMachineType() { return machineType; }
    public void setMachineType(String machineType) { this.machineType = machineType; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public LocalDate getInstallationDate() { return installationDate; }
    public void setInstallationDate(LocalDate installationDate) { this.installationDate = installationDate; }
    public OperatingStatus getOperatingStatus() { return operatingStatus; }
    public void setOperatingStatus(OperatingStatus operatingStatus) { this.operatingStatus = operatingStatus; }
    public CriticalityLevel getCriticalityLevel() { return criticalityLevel; }
    public void setCriticalityLevel(CriticalityLevel criticalityLevel) { this.criticalityLevel = criticalityLevel; }
    public Double getOperatingHours() { return operatingHours; }
    public void setOperatingHours(Double operatingHours) { this.operatingHours = operatingHours; }
    public Integer getPreviousBreakdowns() { return previousBreakdowns; }
    public void setPreviousBreakdowns(Integer previousBreakdowns) { this.previousBreakdowns = previousBreakdowns; }
    public Double getEquipmentHealthScore() { return equipmentHealthScore; }
    public void setEquipmentHealthScore(Double equipmentHealthScore) { this.equipmentHealthScore = equipmentHealthScore; }
    public Integer getProductionImportance() { return productionImportance; }
    public void setProductionImportance(Integer productionImportance) { this.productionImportance = productionImportance; }
    public LocalDate getLastMaintenanceDate() { return lastMaintenanceDate; }
    public void setLastMaintenanceDate(LocalDate lastMaintenanceDate) { this.lastMaintenanceDate = lastMaintenanceDate; }
    public LocalDate getNextMaintenanceDate() { return nextMaintenanceDate; }
    public void setNextMaintenanceDate(LocalDate nextMaintenanceDate) { this.nextMaintenanceDate = nextMaintenanceDate; }
    public Long getAssignedStaffId() { return assignedStaffId; }
    public void setAssignedStaffId(Long assignedStaffId) { this.assignedStaffId = assignedStaffId; }
}
