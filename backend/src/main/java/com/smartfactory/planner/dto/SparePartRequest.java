package com.smartfactory.planner.dto;

import com.smartfactory.planner.entity.Enums.CriticalityLevel;
import com.smartfactory.planner.entity.Enums.TransactionType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class SparePartRequest {
    @NotBlank(message = "Part code is required")
    private String partCode;

    @NotBlank(message = "Part name is required")
    private String name;

    @NotBlank(message = "Category is required")
    private String category;

    private Long machineId;

    @NotNull
    @Min(0)
    private Integer availableQuantity = 0;

    @NotNull
    @Min(0)
    private Integer minimumStockLevel = 5;

    @NotNull
    private BigDecimal unitPrice = BigDecimal.ZERO;

    private Long supplierId;
    private Integer supplierLeadTimeDays = 7;
    private CriticalityLevel criticalityLevel = CriticalityLevel.MEDIUM;

    public String getPartCode() { return partCode; }
    public void setPartCode(String partCode) { this.partCode = partCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Long getMachineId() { return machineId; }
    public void setMachineId(Long machineId) { this.machineId = machineId; }
    public Integer getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; }
    public Integer getMinimumStockLevel() { return minimumStockLevel; }
    public void setMinimumStockLevel(Integer minimumStockLevel) { this.minimumStockLevel = minimumStockLevel; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }
    public Integer getSupplierLeadTimeDays() { return supplierLeadTimeDays; }
    public void setSupplierLeadTimeDays(Integer supplierLeadTimeDays) { this.supplierLeadTimeDays = supplierLeadTimeDays; }
    public CriticalityLevel getCriticalityLevel() { return criticalityLevel; }
    public void setCriticalityLevel(CriticalityLevel criticalityLevel) { this.criticalityLevel = criticalityLevel; }

    public static class StockUpdateRequest {
        @NotNull
        private TransactionType transactionType;
        @NotNull
        private Integer quantity;
        private String note;

        public TransactionType getTransactionType() { return transactionType; }
        public void setTransactionType(TransactionType transactionType) { this.transactionType = transactionType; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public String getNote() { return note; }
        public void setNote(String note) { this.note = note; }
    }
}
