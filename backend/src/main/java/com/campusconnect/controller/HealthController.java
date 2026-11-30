package com.campusconnect.controller;

import com.campusconnect.dto.DashboardDto;
import com.campusconnect.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    private final DashboardService dashboardService;

    public HealthController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping({"/health", "/healthz", "/api/health"})
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "CampusConnect"));
    }

    @GetMapping("/api/public/stats")
    public ResponseEntity<DashboardDto.PublicStatsDto> publicStats() {
        return ResponseEntity.ok(dashboardService.getPublicStats());
    }
}
