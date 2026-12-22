package com.smartfactory.planner.controller;

import com.smartfactory.planner.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/{type}")
    public List<Map<String, Object>> getReport(@PathVariable String type) {
        return reportService.getReportData(type);
    }

    @GetMapping("/{type}/export")
    public ResponseEntity<String> exportCsv(@PathVariable String type) {
        String csv = reportService.exportCsv(type);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + type + "-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
