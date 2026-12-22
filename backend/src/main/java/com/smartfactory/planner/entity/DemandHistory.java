package com.smartfactory.planner.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "demand_history")
public class DemandHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "spare_part_id", nullable = false)
    private SparePart sparePart;

    @Column(name = "record_month", nullable = false, length = 7)
    private String recordMonth;

    @Column(name = "previous_consumption", nullable = false)
    private Integer previousConsumption;

    @Column(name = "monthly_demand", nullable = false)
    private Integer monthlyDemand;

    @Column(name = "maintenance_frequency", nullable = false)
    private Integer maintenanceFrequency;

    @Column(name = "machine_usage_hours", nullable = false)
    private Double machineUsageHours;

    @Column(name = "production_schedule_level", nullable = false)
    private Double productionScheduleLevel;

    @Column(name = "seasonal_index", nullable = false)
    private Double seasonalIndex = 1.0;

    @Column(name = "supplier_lead_time_days", nullable = false)
    private Integer supplierLeadTimeDays;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public DemandHistory() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public SparePart getSparePart() { return sparePart; }
    public void setSparePart(SparePart sparePart) { this.sparePart = sparePart; }

    public String getRecordMonth() { return recordMonth; }
    public void setRecordMonth(String recordMonth) { this.recordMonth = recordMonth; }

    public Integer getPreviousConsumption() { return previousConsumption; }
    public void setPreviousConsumption(Integer previousConsumption) { this.previousConsumption = previousConsumption; }

    public Integer getMonthlyDemand() { return monthlyDemand; }
    public void setMonthlyDemand(Integer monthlyDemand) { this.monthlyDemand = monthlyDemand; }

    public Integer getMaintenanceFrequency() { return maintenanceFrequency; }
    public void setMaintenanceFrequency(Integer maintenanceFrequency) { this.maintenanceFrequency = maintenanceFrequency; }

    public Double getMachineUsageHours() { return machineUsageHours; }
    public void setMachineUsageHours(Double machineUsageHours) { this.machineUsageHours = machineUsageHours; }

    public Double getProductionScheduleLevel() { return productionScheduleLevel; }
    public void setProductionScheduleLevel(Double productionScheduleLevel) { this.productionScheduleLevel = productionScheduleLevel; }

    public Double getSeasonalIndex() { return seasonalIndex; }
    public void setSeasonalIndex(Double seasonalIndex) { this.seasonalIndex = seasonalIndex; }

    public Integer getSupplierLeadTimeDays() { return supplierLeadTimeDays; }
    public void setSupplierLeadTimeDays(Integer supplierLeadTimeDays) { this.supplierLeadTimeDays = supplierLeadTimeDays; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
