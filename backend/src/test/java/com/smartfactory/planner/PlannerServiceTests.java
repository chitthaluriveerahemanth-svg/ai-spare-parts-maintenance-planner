package com.smartfactory.planner;

import com.smartfactory.planner.dto.AiDtos.*;
import com.smartfactory.planner.dto.DashboardSummaryDto;
import com.smartfactory.planner.entity.*;
import com.smartfactory.planner.entity.Enums.*;
import com.smartfactory.planner.repository.*;
import com.smartfactory.planner.security.JwtUtil;
import com.smartfactory.planner.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlannerServiceTests {

    @Mock private RestTemplate restTemplate;
    @Mock private SparePartRepository sparePartRepository;
    @Mock private MachineRepository machineRepository;
    @Mock private DemandHistoryRepository demandHistoryRepository;
    @Mock private DemandPredictionRepository demandPredictionRepository;
    @Mock private MaintenancePredictionRepository maintenancePredictionRepository;
    @Mock private MaintenanceRecordRepository maintenanceRecordRepository;
    @Mock private WorkOrderRepository workOrderRepository;
    @Mock private NotificationService notificationService;

    @InjectMocks
    private AiIntegrationService aiIntegrationService;

    @Test
    void testShortageDetectionAndReorderCalculation() {
        ReflectionTestUtils.setField(aiIntegrationService, "aiServiceUrl", "http://localhost:8000");

        Machine m = new Machine();
        m.setId(1L);
        m.setName("CNC Milling Center 01");
        m.setMachineCode("MCH-001");

        SparePart part = new SparePart();
        part.setId(1L);
        part.setPartCode("PRT-101");
        part.setName("Spindle Bearing");
        part.setAvailableQuantity(2);
        part.setMinimumStockLevel(8);
        part.setSupplierLeadTimeDays(5);
        part.setMachine(m);

        FastApiDemandResponse mockAiResp = new FastApiDemandResponse();
        mockAiResp.setSparePartId(1L);
        mockAiResp.setPredictedNextMonth(8.4);
        mockAiResp.setPredictedNextThreeMonths(25.1);
        mockAiResp.setExpectedRequirement(9);
        mockAiResp.setConfidenceScore(0.91);
        mockAiResp.setModelR2Score(0.94);
        mockAiResp.setModelMae(1.24);
        mockAiResp.setExplanation("High usage drives bearing demand.");

        when(sparePartRepository.findById(1L)).thenReturn(Optional.of(part));
        when(demandHistoryRepository.findBySparePartIdOrderByRecordMonthAsc(1L)).thenReturn(List.of());
        when(restTemplate.postForObject(eq("http://localhost:8000/predict-demand"), any(), eq(FastApiDemandResponse.class)))
                .thenReturn(mockAiResp);
        when(demandPredictionRepository.save(any(DemandPrediction.class))).thenAnswer(inv -> inv.getArgument(0));

        DemandPrediction result = aiIntegrationService.predictDemandForPart(1L);

        assertEquals(ShortageRisk.CRITICAL_SHORTAGE, result.getShortageRisk());
        assertEquals(-7, result.getAvailableAfterDemand());
        assertTrue(result.getRecommendedReorderQty() > 0);
        verify(notificationService, times(1)).create(
                contains("Critical Shortage"), anyString(), eq(NotificationType.CRITICAL_SHORTAGE),
                eq(NotificationSeverity.CRITICAL), eq(TargetRole.ADMIN), eq("SPARE_PART"), eq(1L));
    }

    @Test
    void testMaintenanceRiskPredictionSavesAndNotifiesOnHighRisk() {
        ReflectionTestUtils.setField(aiIntegrationService, "aiServiceUrl", "http://localhost:8000");

        Machine m = new Machine();
        m.setId(1L);
        m.setName("CNC Milling Center 01");
        m.setCriticalityLevel(CriticalityLevel.HIGH);
        m.setOperatingHours(14850.0);
        m.setPreviousBreakdowns(6);
        m.setEquipmentHealthScore(42.5);
        m.setProductionImportance(10);

        FastApiMaintenanceResponse mockResp = new FastApiMaintenanceResponse();
        mockResp.setMachineId(1L);
        mockResp.setRiskLevel("HIGH_RISK");
        mockResp.setRiskProbability(0.95);
        mockResp.setPriorityScore(87.1);
        mockResp.setRecommendedAction("Schedule immediate maintenance.");
        mockResp.setExplanation("Criticality is HIGH; 6 previous breakdowns.");

        when(machineRepository.findById(1L)).thenReturn(Optional.of(m));
        when(maintenanceRecordRepository.countByMachineId(1L)).thenReturn(3L);
        when(workOrderRepository.countByMachineId(1L)).thenReturn(2L);
        when(restTemplate.postForObject(eq("http://localhost:8000/predict-maintenance-risk"), any(), eq(FastApiMaintenanceResponse.class)))
                .thenReturn(mockResp);
        when(maintenancePredictionRepository.save(any(MaintenancePrediction.class))).thenAnswer(inv -> inv.getArgument(0));

        MaintenancePrediction pred = aiIntegrationService.predictMaintenanceForMachine(1L);

        assertEquals(RiskLevel.HIGH_RISK, pred.getRiskLevel());
        assertEquals(87.1, pred.getPriorityScore());
        verify(notificationService, times(1)).create(
                contains("High Maintenance Risk"), anyString(), eq(NotificationType.HIGH_RISK_MACHINE),
                eq(NotificationSeverity.CRITICAL), eq(TargetRole.ALL), eq("MACHINE"), eq(1L));
    }

    @Test
    void testDashboardSummaryAggregation() {
        DashboardService dashboardService = new DashboardService(
                machineRepository, sparePartRepository, workOrderRepository,
                demandHistoryRepository, demandPredictionRepository, maintenancePredictionRepository
        );

        Machine m1 = new Machine();
        m1.setOperatingStatus(OperatingStatus.CRITICAL);
        m1.setEquipmentHealthScore(40.0);

        SparePart p1 = new SparePart();
        p1.setPartCode("PRT-1");
        p1.setName("Bearing");
        p1.setAvailableQuantity(2);
        p1.setMinimumStockLevel(5);
        p1.setCriticalityLevel(CriticalityLevel.HIGH);
        p1.setUnitPrice(BigDecimal.TEN);

        WorkOrder wo = new WorkOrder();
        wo.setStatus(WorkOrderStatus.PENDING);

        when(machineRepository.findAll()).thenReturn(List.of(m1));
        when(sparePartRepository.findAll()).thenReturn(List.of(p1));
        when(workOrderRepository.findAll()).thenReturn(List.of(wo));
        when(demandPredictionRepository.findLatestPredictionsPerPart()).thenReturn(List.of());
        when(maintenancePredictionRepository.findLatestPredictionsPerMachine()).thenReturn(List.of());
        when(demandHistoryRepository.findAllByOrderByRecordMonthAsc()).thenReturn(List.of());

        DashboardSummaryDto summary = dashboardService.getSummary();

        assertEquals(1, summary.getTotalMachines());
        assertEquals(1, summary.getTotalSpareParts());
        assertEquals(2, summary.getAvailableInventoryUnits());
        assertEquals(1, summary.getLowStockItems());
        assertEquals(1, summary.getCriticalSpareParts());
        assertEquals(1, summary.getPendingMaintenanceTasks());
    }

    @Test
    void testJwtTokenGenerationAndValidation() {
        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "jwtSecret", "SmartFactoryAISparePartsPlannerSuperSecretKeyForJWT2026ProductionGrade!");
        ReflectionTestUtils.setField(jwtUtil, "jwtExpirationMs", 3600000L);

        String token = jwtUtil.generateToken("admin", "ADMIN", 1L);
        assertTrue(jwtUtil.isTokenValid(token));
        assertEquals("admin", jwtUtil.extractUsername(token));
        assertEquals("ADMIN", jwtUtil.extractAllClaims(token).get("role"));
    }

    @Test
    void testReportCsvExport() {
        ReportService reportService = new ReportService(
                demandHistoryRepository, sparePartRepository, demandPredictionRepository,
                maintenanceRecordRepository, maintenancePredictionRepository
        );

        SparePart p = new SparePart();
        p.setPartCode("PRT-101");
        p.setName("Bearing");
        p.setCategory("Bearings");
        p.setAvailableQuantity(2);
        p.setMinimumStockLevel(8);
        p.setUnitPrice(BigDecimal.valueOf(145.0));
        p.setCriticalityLevel(CriticalityLevel.HIGH);

        when(sparePartRepository.findAll()).thenReturn(List.of(p));

        String csv = reportService.exportCsv("inventory");
        assertTrue(csv.contains("partCode,partName,category"));
        assertTrue(csv.contains("\"PRT-101\",\"Bearing\",\"Bearings\""));
        assertTrue(csv.contains("\"LOW_STOCK\""));
    }
}
