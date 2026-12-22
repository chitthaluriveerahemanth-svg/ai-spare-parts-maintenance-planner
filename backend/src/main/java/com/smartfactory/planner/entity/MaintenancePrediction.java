package com.smartfactory.planner.entity;

import com.smartfactory.planner.entity.Enums.RiskLevel;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "maintenance_predictions")
public class MaintenancePrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "machine_id", nullable = false)
    private Machine machine;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 20)
    private RiskLevel riskLevel;

    @Column(name = "risk_probability", nullable = false)
    private Double riskProbability;

    @Column(name = "priority_score", nullable = false)
    private Double priorityScore;

    @Column(name = "operating_hours", nullable = false)
    private Double operatingHours;

    @Column(name = "previous_breakdowns", nullable = false)
    private Integer previousBreakdowns;

    @Column(name = "equipment_health_score", nullable = false)
    private Double equipmentHealthScore;

    @Column(name = "recommended_action", length = 255)
    private String recommendedAction;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "predicted_at")
    private LocalDateTime predictedAt = LocalDateTime.now();

    public MaintenancePrediction() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Machine getMachine() { return machine; }
    public void setMachine(Machine machine) { this.machine = machine; }

    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }

    public Double getRiskProbability() { return riskProbability; }
    public void setRiskProbability(Double riskProbability) { this.riskProbability = riskProbability; }

    public Double getPriorityScore() { return priorityScore; }
    public void setPriorityScore(Double priorityScore) { this.priorityScore = priorityScore; }

    public Double getOperatingHours() { return operatingHours; }
    public void setOperatingHours(Double operatingHours) { this.operatingHours = operatingHours; }

    public Integer getPreviousBreakdowns() { return previousBreakdowns; }
    public void setPreviousBreakdowns(Integer previousBreakdowns) { this.previousBreakdowns = previousBreakdowns; }

    public Double getEquipmentHealthScore() { return equipmentHealthScore; }
    public void setEquipmentHealthScore(Double equipmentHealthScore) { this.equipmentHealthScore = equipmentHealthScore; }

    public String getRecommendedAction() { return recommendedAction; }
    public void setRecommendedAction(String recommendedAction) { this.recommendedAction = recommendedAction; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public LocalDateTime getPredictedAt() { return predictedAt; }
    public void setPredictedAt(LocalDateTime predictedAt) { this.predictedAt = predictedAt; }
}
