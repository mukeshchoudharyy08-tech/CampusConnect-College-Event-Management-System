package com.campusconnect.controller;

import com.campusconnect.dto.DashboardDto;
import com.campusconnect.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    private final DashboardService dashboardService;

    public HealthController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "CampusConnect"));
    }

    @GetMapping("/public/stats")
    public ResponseEntity<DashboardDto.PublicStatsDto> publicStats() {
        return ResponseEntity.ok(dashboardService.getPublicStats());
    }
}
