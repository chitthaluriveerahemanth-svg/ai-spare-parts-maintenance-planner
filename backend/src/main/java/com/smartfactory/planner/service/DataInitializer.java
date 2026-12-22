package com.smartfactory.planner.service;

import com.smartfactory.planner.entity.*;
import com.smartfactory.planner.entity.Enums.*;
import com.smartfactory.planner.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SupplierRepository supplierRepository;
    private final MachineRepository machineRepository;
    private final SparePartRepository sparePartRepository;
    private final MaintenanceRecordRepository maintenanceRecordRepository;
    private final WorkOrderRepository workOrderRepository;
    private final DemandHistoryRepository demandHistoryRepository;
    private final DemandPredictionRepository demandPredictionRepository;
    private final MaintenancePredictionRepository maintenancePredictionRepository;
    private final NotificationRepository notificationRepository;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            SupplierRepository supplierRepository,
            MachineRepository machineRepository,
            SparePartRepository sparePartRepository,
            MaintenanceRecordRepository maintenanceRecordRepository,
            WorkOrderRepository workOrderRepository,
            DemandHistoryRepository demandHistoryRepository,
            DemandPredictionRepository demandPredictionRepository,
            MaintenancePredictionRepository maintenancePredictionRepository,
            NotificationRepository notificationRepository,
            InventoryTransactionRepository inventoryTransactionRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.supplierRepository = supplierRepository;
        this.machineRepository = machineRepository;
        this.sparePartRepository = sparePartRepository;
        this.maintenanceRecordRepository = maintenanceRecordRepository;
        this.workOrderRepository = workOrderRepository;
        this.demandHistoryRepository = demandHistoryRepository;
        this.demandPredictionRepository = demandPredictionRepository;
        this.maintenancePredictionRepository = maintenancePredictionRepository;
        this.notificationRepository = notificationRepository;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        // 1. Users
        User admin = createUser("admin", "admin123", "Vikram Rao", "admin@smartfactory.io", Role.ADMIN, "Plant Operations");
        User staff1 = createUser("staff1", "staff123", "Arjun Mehta", "arjun.mehta@smartfactory.io", Role.MAINTENANCE_STAFF, "CNC & Machining");
        User staff2 = createUser("staff2", "staff123", "Priya Nair", "priya.nair@smartfactory.io", Role.MAINTENANCE_STAFF, "Assembly & Robotics");

        // 2. Suppliers
        Supplier sup1 = createSupplier("SUP-001", "Apex Precision Bearings Ltd", "Rajesh Kumar", "+91-98450-11223", "orders@apexbearings.com", "Peenya Industrial Area, Bengaluru", 5, 4.80);
        Supplier sup2 = createSupplier("SUP-002", "HydraTech Fluid Systems", "Sneha Patel", "+91-98201-44556", "supply@hydratech.in", "MIDC Chakan, Pune", 8, 4.50);
        Supplier sup3 = createSupplier("SUP-003", "Siemens Industrial Spares", "Karan Malhotra", "+91-98110-77889", "spares@siemens-ind.in", "DLF Cyber City, Gurugram", 10, 4.90);
        Supplier sup4 = createSupplier("SUP-004", "Kuka Robotics Components", "Ananya Iyer", "+91-97909-33445", "parts@kuka-components.in", "Sriperumbudur, Chennai", 12, 4.65);
        Supplier sup5 = createSupplier("SUP-005", "Bharat Pneumatic & Seals", "Suresh Reddy", "+91-98490-55667", "sales@bharatpneumatics.com", "Balanagar, Hyderabad", 4, 4.30);

        // 3. Machines
        Machine m1 = createMachine("MCH-001", "CNC Milling Center 01", "5-Axis CNC Mill", "CNC & Machining", LocalDate.of(2021, 3, 15), OperatingStatus.CRITICAL, CriticalityLevel.HIGH, 14850, 6, 42.5, 10, LocalDate.of(2026, 9, 10), LocalDate.of(2026, 12, 10), staff1);
        Machine m2 = createMachine("MCH-002", "Hydraulic Press 200T", "Hydraulic Press", "Forming & Stamping", LocalDate.of(2020, 7, 22), OperatingStatus.OPERATIONAL, CriticalityLevel.HIGH, 12400, 4, 61.0, 9, LocalDate.of(2026, 10, 18), LocalDate.of(2026, 12, 20), staff1);
        Machine m3 = createMachine("MCH-003", "Robotic Welder Arm A1", "6-Axis Welding Robot", "Assembly & Robotics", LocalDate.of(2022, 1, 10), OperatingStatus.OPERATIONAL, CriticalityLevel.HIGH, 9600, 2, 78.5, 9, LocalDate.of(2026, 11, 5), LocalDate.of(2027, 1, 5), staff2);
        Machine m4 = createMachine("MCH-004", "CNC Lathe Turning 02", "CNC Lathe", "CNC & Machining", LocalDate.of(2021, 11, 2), OperatingStatus.UNDER_MAINTENANCE, CriticalityLevel.MEDIUM, 11200, 3, 58.0, 7, LocalDate.of(2026, 11, 28), LocalDate.of(2026, 12, 18), staff1);
        Machine m5 = createMachine("MCH-005", "Automated Conveyor Line B", "Belt Conveyor System", "Packaging & Logistics", LocalDate.of(2023, 4, 18), OperatingStatus.OPERATIONAL, CriticalityLevel.MEDIUM, 6800, 1, 88.0, 6, LocalDate.of(2026, 11, 20), LocalDate.of(2027, 1, 20), staff2);
        Machine m6 = createMachine("MCH-006", "Industrial Air Compressor 01", "Rotary Screw Compressor", "Utilities", LocalDate.of(2019, 8, 12), OperatingStatus.OPERATIONAL, CriticalityLevel.HIGH, 18900, 5, 53.0, 8, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 12, 15), staff1);
        Machine m7 = createMachine("MCH-007", "Injection Molding Unit 03", "Injection Molder", "Molding", LocalDate.of(2022, 9, 5), OperatingStatus.OPERATIONAL, CriticalityLevel.LOW, 5400, 0, 93.0, 5, LocalDate.of(2026, 11, 25), LocalDate.of(2027, 2, 15), staff2);
        Machine m8 = createMachine("MCH-008", "Laser Cutting System L1", "Fiber Laser Cutter", "Sheet Metal", LocalDate.of(2021, 6, 30), OperatingStatus.IDLE, CriticalityLevel.MEDIUM, 8750, 2, 74.0, 7, LocalDate.of(2026, 10, 25), LocalDate.of(2026, 12, 28), staff2);

        // 4. Spare Parts
        SparePart p1 = createPart("PRT-101", "Spindle Angular Contact Bearing", "Bearings", m1, 2, 8, 145.00, sup1, 5, CriticalityLevel.HIGH);
        SparePart p2 = createPart("PRT-102", "High-Pressure Hydraulic Seal Kit", "Seals & Gaskets", m2, 4, 10, 68.50, sup2, 8, CriticalityLevel.HIGH);
        SparePart p3 = createPart("PRT-103", "AC Servo Motor 2.5kW", "Motors & Drives", m3, 3, 4, 620.00, sup3, 10, CriticalityLevel.HIGH);
        SparePart p4 = createPart("PRT-104", "Ball Screw Assembly 40mm", "Linear Motion", m4, 1, 3, 480.00, sup1, 5, CriticalityLevel.HIGH);
        SparePart p5 = createPart("PRT-105", "Proximity Inductive Sensor M12", "Sensors", m5, 18, 10, 32.00, sup3, 10, CriticalityLevel.MEDIUM);
        SparePart p6 = createPart("PRT-106", "Compressor Intake Air Filter", "Filters", m6, 6, 12, 45.00, sup5, 4, CriticalityLevel.MEDIUM);
        SparePart p7 = createPart("PRT-107", "Welding Torch Nozzle Copper", "Consumables", m3, 25, 15, 18.50, sup4, 12, CriticalityLevel.LOW);
        SparePart p8 = createPart("PRT-108", "Hydraulic Proportional Valve", "Valves", m2, 0, 4, 340.00, sup2, 8, CriticalityLevel.HIGH);
        SparePart p9 = createPart("PRT-109", "Heater Band 240V 1500W", "Thermal", m7, 11, 6, 55.00, sup5, 4, CriticalityLevel.LOW);
        SparePart p10 = createPart("PRT-110", "Laser Focusing Lens 150mm", "Optics", m8, 3, 5, 290.00, sup3, 10, CriticalityLevel.MEDIUM);

        // 5. Inventory Transactions
        createInvTx(p1, TransactionType.CONSUMPTION, -4, 6, 2, "Emergency spindle bearing replacement on MCH-001", staff1);
        createInvTx(p2, TransactionType.CONSUMPTION, -5, 9, 4, "Hydraulic cylinder seal overhaul", staff1);
        createInvTx(p5, TransactionType.RESTOCK, 10, 8, 18, "Monthly sensor replenishment", admin);
        createInvTx(p8, TransactionType.CONSUMPTION, -2, 2, 0, "Replaced faulty proportional valve on Press 200T", staff1);

        // 6. Maintenance Records
        createMaintRec(m1, MaintenanceType.CORRECTIVE, "Replaced worn spindle bearings and realigned Z-axis", staff1, LocalDate.of(2026, 9, 10), 9.5, 1250.00, "2x Spindle Bearing PRT-101");
        createMaintRec(m2, MaintenanceType.PREVENTIVE, "Full hydraulic fluid flush and seal inspection", staff1, LocalDate.of(2026, 10, 18), 5.0, 680.00, "2x Seal Kit PRT-102");
        createMaintRec(m3, MaintenanceType.PREDICTIVE, "Servo motor vibration diagnostics and calibration", staff2, LocalDate.of(2026, 11, 5), 2.5, 320.00, "None");
        createMaintRec(m4, MaintenanceType.CORRECTIVE, "Ball screw backlash adjustment and lubrication", staff1, LocalDate.of(2026, 11, 28), 6.0, 890.00, "1x Ball Screw PRT-104");
        createMaintRec(m6, MaintenanceType.PREVENTIVE, "Intake filter replacement and oil separator check", staff1, LocalDate.of(2026, 10, 1), 3.0, 290.00, "2x Air Filter PRT-106");

        // 7. Work Orders
        createWorkOrder("WO-2026-001", m1, MaintenanceType.CORRECTIVE, "High spindle vibration detected (>4.8 mm/s); bearing replacement required", WorkOrderPriority.CRITICAL, staff1, p1, 4, LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 13), WorkOrderStatus.PENDING, "Urgent: line bottleneck");
        createWorkOrder("WO-2026-002", m2, MaintenanceType.PREVENTIVE, "Replace hydraulic proportional valve and pressure test relief circuit", WorkOrderPriority.HIGH, staff1, p8, 2, LocalDate.of(2026, 12, 9), LocalDate.of(2026, 12, 16), WorkOrderStatus.IN_PROGRESS, "Awaiting valve delivery");
        createWorkOrder("WO-2026-003", m4, MaintenanceType.CORRECTIVE, "Complete CNC Lathe chuck alignment and ball screw wear check", WorkOrderPriority.MEDIUM, staff1, p4, 1, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 18), WorkOrderStatus.IN_PROGRESS, "Technician assigned");
        createWorkOrder("WO-2026-004", m6, MaintenanceType.PREVENTIVE, "Scheduled 19,000-hr rotary compressor filter & belt service", WorkOrderPriority.HIGH, staff1, p6, 4, LocalDate.of(2026, 12, 11), LocalDate.of(2026, 12, 15), WorkOrderStatus.PENDING, "Due this week");
        createWorkOrder("WO-2026-005", m3, MaintenanceType.PREDICTIVE, "Inspect welding arm axis-3 servo encoder & replace torch nozzles", WorkOrderPriority.LOW, staff2, p7, 5, LocalDate.of(2026, 11, 25), LocalDate.of(2026, 12, 5), WorkOrderStatus.COMPLETED, "Completed ahead of schedule");

        // 8. Demand History (6 months for charts & baseline)
        String[] months = {"2026-07", "2026-08", "2026-09", "2026-10", "2026-11", "2026-12"};
        List<SparePart> allParts = List.of(p1, p2, p3, p4, p5, p6, p7, p8, p9, p10);
        int[] baseCons = {7, 8, 3, 2, 10, 9, 14, 4, 5, 4};
        for (int idx = 0; idx < allParts.size(); idx++) {
            SparePart sp = allParts.get(idx);
            for (int m = 0; m < months.length; m++) {
                DemandHistory dh = new DemandHistory();
                dh.setSparePart(sp);
                dh.setRecordMonth(months[m]);
                int val = Math.max(1, baseCons[idx] + ((m % 3) - 1));
                dh.setPreviousConsumption(val);
                dh.setMonthlyDemand(val + (m == 5 ? 1 : 0));
                dh.setMaintenanceFrequency(2 + (idx % 3));
                dh.setMachineUsageHours(380.0 + (idx * 25));
                dh.setProductionScheduleLevel(1.0 + (m * 0.03));
                dh.setSeasonalIndex(m >= 4 ? 1.12 : 0.98);
                dh.setSupplierLeadTimeDays(sp.getSupplierLeadTimeDays());
                demandHistoryRepository.save(dh);
            }
        }

        // 9. Initial Demand Predictions (so dashboard has immediate rich data before user clicks Run AI)
        createDemandPred(p1, 8.2, 24.8, 9, 2, -7, 15, ShortageRisk.CRITICAL_SHORTAGE, 0.89, "High spindle usage and 6 prior breakdowns drive elevated bearing demand.");
        createDemandPred(p2, 9.4, 27.5, 10, 4, -6, 16, ShortageRisk.CRITICAL_SHORTAGE, 0.87, "Press 200T operating at 1.15x schedule; seal kit consumption trending upward.");
        createDemandPred(p3, 3.1, 9.5, 4, 3, -1, 5, ShortageRisk.CRITICAL_SHORTAGE, 0.84, "Predicted demand exceeds stock by 1 unit; 10-day supplier lead time.");
        createDemandPred(p4, 2.8, 8.2, 3, 1, -2, 5, ShortageRisk.CRITICAL_SHORTAGE, 0.86, "Current stock (1) insufficient for predicted requirement (3).");
        createDemandPred(p5, 10.2, 30.1, 11, 18, 7, 3, ShortageRisk.LOW_STOCK, 0.91, "Post-demand stock (7) falls below minimum safety level (10).");
        createDemandPred(p6, 10.5, 31.2, 11, 6, -5, 17, ShortageRisk.CRITICAL_SHORTAGE, 0.88, "Compressor 18,900 hrs requires frequent filter changes.");
        createDemandPred(p7, 14.0, 41.5, 14, 25, 11, 4, ShortageRisk.LOW_STOCK, 0.92, "High consumable turnover; reorder 4 units to maintain 15-unit buffer.");
        createDemandPred(p8, 4.3, 12.8, 5, 0, -5, 9, ShortageRisk.CRITICAL_SHORTAGE, 0.85, "Out of stock (0 units) with 5 units expected next month.");
        createDemandPred(p9, 4.1, 12.0, 5, 11, 6, 0, ShortageRisk.SUFFICIENT_STOCK, 0.90, "Available inventory covers predicted demand and safety buffer.");
        createDemandPred(p10, 4.2, 12.4, 5, 3, -2, 7, ShortageRisk.CRITICAL_SHORTAGE, 0.86, "Laser optics demand exceeds available stock of 3 units.");

        // 10. Initial Maintenance Predictions
        createMaintPred(m1, RiskLevel.HIGH_RISK, 0.92, 88.5, 14850, 6, 42.5, "Schedule immediate preventive/corrective maintenance and reserve critical spare parts.", "Machine criticality is HIGH; 6 previous breakdowns indicate elevated failure risk; Equipment health reading is degraded (42.5/100).");
        createMaintPred(m6, RiskLevel.HIGH_RISK, 0.85, 79.0, 18900, 5, 53.0, "Schedule immediate preventive/corrective maintenance and reserve critical spare parts.", "High cumulative operating hours (18,900 hrs); 5 previous breakdowns; Criticality is HIGH.");
        createMaintPred(m2, RiskLevel.HIGH_RISK, 0.78, 74.5, 12400, 4, 61.0, "Schedule immediate preventive/corrective maintenance and reserve critical spare parts.", "Machine criticality is HIGH; 4 previous breakdowns; High production importance (9/10).");
        createMaintPred(m4, RiskLevel.MEDIUM_RISK, 0.71, 60.5, 11200, 3, 58.0, "Plan maintenance inspection within 7 days and verify spare part stock availability.", "Equipment health reading is degraded (58.0/100); 3 previous breakdowns recorded.");
        createMaintPred(m3, RiskLevel.MEDIUM_RISK, 0.65, 52.0, 9600, 2, 78.5, "Plan maintenance inspection within 7 days and verify spare part stock availability.", "Machine criticality is HIGH; High production importance (9/10).");
        createMaintPred(m8, RiskLevel.MEDIUM_RISK, 0.62, 46.5, 8750, 2, 74.0, "Plan maintenance inspection within 7 days and verify spare part stock availability.", "Moderate wear (74.0/100) and 2 prior breakdowns.");
        createMaintPred(m5, RiskLevel.LOW_RISK, 0.88, 28.0, 6800, 1, 88.0, "Continue standard preventive maintenance schedule and routine sensor monitoring.", "Equipment health reading is healthy (88.0/100); 1 prior breakdown.");
        createMaintPred(m7, RiskLevel.LOW_RISK, 0.94, 18.5, 5400, 0, 93.0, "Continue standard preventive maintenance schedule and routine sensor monitoring.", "Equipment health reading is healthy (93.0/100); 0 prior breakdowns.");

        // 11. Notifications
        createNotif("Critical Shortage: Hydraulic Proportional Valve", "Stock is 0 units while predicted demand is 5 units. Reorder 9 units immediately.", NotificationType.CRITICAL_SHORTAGE, NotificationSeverity.CRITICAL, TargetRole.ADMIN, "SPARE_PART", p8.getId());
        createNotif("Critical Shortage: Spindle Angular Contact Bearing", "Available stock (2) is below predicted demand (9) for CNC Milling Center 01.", NotificationType.CRITICAL_SHORTAGE, NotificationSeverity.CRITICAL, TargetRole.ADMIN, "SPARE_PART", p1.getId());
        createNotif("High Maintenance Risk: CNC Milling Center 01", "Priority Score 88.5/100. Health score dropped to 42.5/100 after 6 breakdowns.", NotificationType.HIGH_RISK_MACHINE, NotificationSeverity.CRITICAL, TargetRole.ALL, "MACHINE", m1.getId());
        createNotif("Delayed Maintenance: CNC Milling Center 01", "Scheduled maintenance date (2026-12-10) is overdue. Assign technician immediately.", NotificationType.DELAYED_MAINTENANCE, NotificationSeverity.WARNING, TargetRole.MAINTENANCE_STAFF, "MACHINE", m1.getId());
        createNotif("Upcoming Maintenance: Industrial Air Compressor 01", "19,000-hour preventive service due on 2026-12-15.", NotificationType.UPCOMING_MAINTENANCE, NotificationSeverity.INFO, TargetRole.MAINTENANCE_STAFF, "MACHINE", m6.getId());
    }

    private User createUser(String username, String rawPass, String fullName, String email, Role role, String dept) {
        User u = new User();
        u.setUsername(username);
        u.setPasswordHash(passwordEncoder.encode(rawPass));
        u.setFullName(fullName);
        u.setEmail(email);
        u.setRole(role);
        u.setDepartment(dept);
        u.setActive(true);
        return userRepository.save(u);
    }

    private Supplier createSupplier(String code, String name, String contact, String phone, String email, String addr, int days, double rating) {
        Supplier s = new Supplier();
        s.setSupplierCode(code);
        s.setName(name);
        s.setContactPerson(contact);
        s.setPhone(phone);
        s.setEmail(email);
        s.setAddress(addr);
        s.setAverageDeliveryDays(days);
        s.setPerformanceRating(BigDecimal.valueOf(rating));
        s.setActive(true);
        return supplierRepository.save(s);
    }

    private Machine createMachine(String code, String name, String type, String dept, LocalDate inst, OperatingStatus status,
                                  CriticalityLevel crit, double hrs, int breaks, double health, int imp, LocalDate lastM, LocalDate nextM, User staff) {
        Machine m = new Machine();
        m.setMachineCode(code);
        m.setName(name);
        m.setMachineType(type);
        m.setDepartment(dept);
        m.setInstallationDate(inst);
        m.setOperatingStatus(status);
        m.setCriticalityLevel(crit);
        m.setOperatingHours(hrs);
        m.setPreviousBreakdowns(breaks);
        m.setEquipmentHealthScore(health);
        m.setProductionImportance(imp);
        m.setLastMaintenanceDate(lastM);
        m.setNextMaintenanceDate(nextM);
        m.setAssignedStaff(staff);
        return machineRepository.save(m);
    }

    private SparePart createPart(String code, String name, String cat, Machine machine, int qty, int minLvl, double price, Supplier sup, int lead, CriticalityLevel crit) {
        SparePart p = new SparePart();
        p.setPartCode(code);
        p.setName(name);
        p.setCategory(cat);
        p.setMachine(machine);
        p.setAvailableQuantity(qty);
        p.setMinimumStockLevel(minLvl);
        p.setUnitPrice(BigDecimal.valueOf(price));
        p.setSupplier(sup);
        p.setSupplierLeadTimeDays(lead);
        p.setCriticalityLevel(crit);
        return sparePartRepository.save(p);
    }

    private void createInvTx(SparePart p, TransactionType type, int change, int prev, int next, String note, User user) {
        InventoryTransaction tx = new InventoryTransaction();
        tx.setSparePart(p);
        tx.setTransactionType(type);
        tx.setQuantityChange(change);
        tx.setPreviousQuantity(prev);
        tx.setNewQuantity(next);
        tx.setReferenceNote(note);
        tx.setPerformedBy(user);
        inventoryTransactionRepository.save(tx);
    }

    private void createMaintRec(Machine m, MaintenanceType type, String desc, User user, LocalDate date, double hrs, double cost, String parts) {
        MaintenanceRecord r = new MaintenanceRecord();
        r.setMachine(m);
        r.setMaintenanceType(type);
        r.setDescription(desc);
        r.setPerformedBy(user);
        r.setMaintenanceDate(date);
        r.setDowntimeHours(hrs);
        r.setCost(BigDecimal.valueOf(cost));
        r.setPartsUsedSummary(parts);
        r.setStatus(RecordStatus.COMPLETED);
        maintenanceRecordRepository.save(r);
    }

    private void createWorkOrder(String code, Machine m, MaintenanceType type, String desc, WorkOrderPriority prio, User tech, SparePart part, int qty, LocalDate woDate, LocalDate due, WorkOrderStatus status, String notes) {
        WorkOrder wo = new WorkOrder();
        wo.setWorkOrderCode(code);
        wo.setMachine(m);
        wo.setMaintenanceType(type);
        wo.setProblemDescription(desc);
        wo.setPriority(prio);
        wo.setAssignedTechnician(tech);
        wo.setSparePart(part);
        wo.setSparePartsRequiredQty(qty);
        wo.setWorkOrderDate(woDate);
        wo.setDueDate(due);
        wo.setStatus(status);
        if (status == WorkOrderStatus.COMPLETED) {
            wo.setCompletedAt(LocalDateTime.now().minusDays(2));
        }
        wo.setNotes(notes);
        workOrderRepository.save(wo);
    }

    private void createDemandPred(SparePart p, double m1, double m3, int req, int stock, int after, int reorder, ShortageRisk risk, double conf, String exp) {
        DemandPrediction dp = new DemandPrediction();
        dp.setSparePart(p);
        dp.setPredictedNextMonth(m1);
        dp.setPredictedNextThreeMonths(m3);
        dp.setExpectedRequirement(req);
        dp.setCurrentStock(stock);
        dp.setAvailableAfterDemand(after);
        dp.setRecommendedReorderQty(reorder);
        dp.setShortageRisk(risk);
        dp.setConfidenceScore(conf);
        dp.setExplanation(exp);
        demandPredictionRepository.save(dp);
    }

    private void createMaintPred(Machine m, RiskLevel risk, double prob, double score, double hrs, int breaks, double health, String action, String exp) {
        MaintenancePrediction mp = new MaintenancePrediction();
        mp.setMachine(m);
        mp.setRiskLevel(risk);
        mp.setRiskProbability(prob);
        mp.setPriorityScore(score);
        mp.setOperatingHours(hrs);
        mp.setPreviousBreakdowns(breaks);
        mp.setEquipmentHealthScore(health);
        mp.setRecommendedAction(action);
        mp.setExplanation(exp);
        maintenancePredictionRepository.save(mp);
    }

    private void createNotif(String title, String msg, NotificationType type, NotificationSeverity sev, TargetRole role, String entType, Long entId) {
        Notification n = new Notification();
        n.setTitle(title);
        n.setMessage(msg);
        n.setType(type);
        n.setSeverity(sev);
        n.setTargetRole(role);
        n.setRelatedEntityType(entType);
        n.setRelatedEntityId(entId);
        n.setIsRead(false);
        notificationRepository.save(n);
    }
}
