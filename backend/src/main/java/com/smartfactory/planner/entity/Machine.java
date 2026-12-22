package com.smartfactory.planner.entity;

import com.smartfactory.planner.entity.Enums.CriticalityLevel;
import com.smartfactory.planner.entity.Enums.OperatingStatus;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "machines")
public class Machine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "machine_code", nullable = false, unique = true, length = 30)
    private String machineCode;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "machine_type", nullable = false, length = 80)
    private String machineType;

    @Column(nullable = false, length = 80)
    private String department;

    @Column(name = "installation_date", nullable = false)
    private LocalDate installationDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "operating_status", nullable = false, length = 30)
    private OperatingStatus operatingStatus = OperatingStatus.OPERATIONAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "criticality_level", nullable = false, length = 20)
    private CriticalityLevel criticalityLevel = CriticalityLevel.MEDIUM;

    @Column(name = "operating_hours", nullable = false)
    private Double operatingHours = 0.0;

    @Column(name = "previous_breakdowns", nullable = false)
    private Integer previousBreakdowns = 0;

    @Column(name = "equipment_health_score", nullable = false)
    private Double equipmentHealthScore = 85.0;

    @Column(name = "production_importance", nullable = false)
    private Integer productionImportance = 5;

    @Column(name = "last_maintenance_date")
    private LocalDate lastMaintenanceDate;

    @Column(name = "next_maintenance_date")
    private LocalDate nextMaintenanceDate;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_staff_id")
    private User assignedStaff;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Machine() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public User getAssignedStaff() { return assignedStaff; }
    public void setAssignedStaff(User assignedStaff) { this.assignedStaff = assignedStaff; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
