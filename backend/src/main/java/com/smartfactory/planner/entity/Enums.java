package com.smartfactory.planner.entity;

public class Enums {

    public enum Role {
        ADMIN,
        MAINTENANCE_STAFF
    }

    public enum OperatingStatus {
        OPERATIONAL,
        UNDER_MAINTENANCE,
        IDLE,
        CRITICAL
    }

    public enum CriticalityLevel {
        HIGH,
        MEDIUM,
        LOW
    }

    public enum TransactionType {
        RESTOCK,
        CONSUMPTION,
        ADJUSTMENT
    }

    public enum MaintenanceType {
        PREVENTIVE,
        CORRECTIVE,
        PREDICTIVE,
        EMERGENCY
    }

    public enum RecordStatus {
        COMPLETED,
        IN_PROGRESS,
        SCHEDULED
    }

    public enum WorkOrderPriority {
        CRITICAL,
        HIGH,
        MEDIUM,
        LOW
    }

    public enum WorkOrderStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED
    }

    public enum ShortageRisk {
        CRITICAL_SHORTAGE,
        LOW_STOCK,
        SUFFICIENT_STOCK
    }

    public enum RiskLevel {
        HIGH_RISK,
        MEDIUM_RISK,
        LOW_RISK
    }

    public enum NotificationType {
        CRITICAL_SHORTAGE,
        LOW_INVENTORY,
        HIGH_RISK_MACHINE,
        UPCOMING_MAINTENANCE,
        DELAYED_MAINTENANCE,
        REORDER_RECOMMENDATION
    }

    public enum NotificationSeverity {
        CRITICAL,
        WARNING,
        INFO
    }

    public enum TargetRole {
        ALL,
        ADMIN,
        MAINTENANCE_STAFF
    }
}
