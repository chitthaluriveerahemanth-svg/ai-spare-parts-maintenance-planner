package com.smartfactory.planner.dto;

import com.smartfactory.planner.entity.Enums.MaintenanceType;
import com.smartfactory.planner.entity.Enums.WorkOrderPriority;
import com.smartfactory.planner.entity.Enums.WorkOrderStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class WorkOrderRequest {
    private String workOrderCode;

    @NotNull(message = "Machine ID is required")
    private Long machineId;

    @NotNull(message = "Maintenance type is required")
    private MaintenanceType maintenanceType;

    @NotBlank(message = "Problem description is required")
    private String problemDescription;

    private WorkOrderPriority priority = WorkOrderPriority.MEDIUM;
    private Long assignedTechnicianId;
    private Long sparePartId;
    private Integer sparePartsRequiredQty = 0;
    private LocalDate workOrderDate;
    private LocalDate dueDate;
    private WorkOrderStatus status = WorkOrderStatus.PENDING;
    private String notes;

    public String getWorkOrderCode() { return workOrderCode; }
    public void setWorkOrderCode(String workOrderCode) { this.workOrderCode = workOrderCode; }
    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }
    public MaintenanceType getMaintenanceType() { return maintenanceType; }
    public void setMaintenanceType(MaintenanceType maintenanceType) { this.maintenanceType = maintenanceType; }
    public String getProblemDescription() { return problemDescription; }
    public void setProblemDescription(String problemDescription) { this.problemDescription = problemDescription; }
    public WorkOrderPriority getPriority() { return priority; }
    public void setPriority(WorkOrderPriority priority) { this.priority = priority; }
    public Long getAssignedTechnicianId() { return assignedTechnicianId; }
    public void setAssignedTechnicianId(Long assignedTechnicianId) { this.assignedTechnicianId = assignedTechnicianId; }
    public Long getSparePartId() { return sparePartId; }
    public void setSparePartId(Long sparePartId) { this.sparePartId = sparePartId; }
    public Integer getSparePartsRequiredQty() { return sparePartsRequiredQty; }
    public void setSparePartsRequiredQty(Integer sparePartsRequiredQty) { this.sparePartsRequiredQty = sparePartsRequiredQty; }
    public LocalDate getWorkOrderDate() { return workOrderDate; }
    public void setWorkOrderDate(LocalDate workOrderDate) { this.workOrderDate = workOrderDate; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public WorkOrderStatus getStatus() { return status; }
    public void setStatus(WorkOrderStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
