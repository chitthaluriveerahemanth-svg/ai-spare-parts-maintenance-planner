package com.smartfactory.planner.entity;

import com.smartfactory.planner.entity.Enums.ShortageRisk;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "demand_predictions")
public class DemandPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "spare_part_id", nullable = false)
    private SparePart sparePart;

    @Column(name = "predicted_next_month", nullable = false)
    private Double predictedNextMonth;

    @Column(name = "predicted_next_three_months", nullable = false)
    private Double predictedNextThreeMonths;

    @Column(name = "expected_requirement", nullable = false)
    private Integer expectedRequirement;

    @Column(name = "current_stock", nullable = false)
    private Integer currentStock;

    @Column(name = "available_after_demand", nullable = false)
    private Integer availableAfterDemand;

    @Column(name = "recommended_reorder_qty", nullable = false)
    private Integer recommendedReorderQty;

    @Enumerated(EnumType.STRING)
    @Column(name = "shortage_risk", nullable = false, length = 30)
    private ShortageRisk shortageRisk;

    @Column(name = "confidence_score", nullable = false)
    private Double confidenceScore;

    @Column(name = "model_r2_score")
    private Double modelR2Score;

    @Column(name = "model_mae")
    private Double modelMae;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "predicted_at")
    private LocalDateTime predictedAt = LocalDateTime.now();

    public DemandPrediction() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public SparePart getSparePart() { return sparePart; }
    public void setSparePart(SparePart sparePart) { this.sparePart = sparePart; }

    public Double getPredictedNextMonth() { return predictedNextMonth; }
    public void setPredictedNextMonth(Double predictedNextMonth) { this.predictedNextMonth = predictedNextMonth; }

    public Double getPredictedNextThreeMonths() { return predictedNextThreeMonths; }
    public void setPredictedNextThreeMonths(Double predictedNextThreeMonths) { this.predictedNextThreeMonths = predictedNextThreeMonths; }

    public Integer getExpectedRequirement() { return expectedRequirement; }
    public void setExpectedRequirement(Integer expectedRequirement) { this.expectedRequirement = expectedRequirement; }

    public Integer getCurrentStock() { return currentStock; }
    public void setCurrentStock(Integer currentStock) { this.currentStock = currentStock; }

    public Integer getAvailableAfterDemand() { return availableAfterDemand; }
    public void setAvailableAfterDemand(Integer availableAfterDemand) { this.availableAfterDemand = availableAfterDemand; }

    public Integer getRecommendedReorderQty() { return recommendedReorderQty; }
    public void setRecommendedReorderQty(Integer recommendedReorderQty) { this.recommendedReorderQty = recommendedReorderQty; }

    public ShortageRisk getShortageRisk() { return shortageRisk; }
    public void setShortageRisk(ShortageRisk shortageRisk) { this.shortageRisk = shortageRisk; }

    public Double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(Double confidenceScore) { this.confidenceScore = confidenceScore; }

    public Double getModelR2Score() { return modelR2Score; }
    public void setModelR2Score(Double modelR2Score) { this.modelR2Score = modelR2Score; }

    public Double getModelMae() { return modelMae; }
    public void setModelMae(Double modelMae) { this.modelMae = modelMae; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public LocalDateTime getPredictedAt() { return predictedAt; }
    public void setPredictedAt(LocalDateTime predictedAt) { this.predictedAt = predictedAt; }
}
