package com.campusconnect.controller;

import com.campusconnect.dto.AuthDto;
import com.campusconnect.dto.DashboardDto;
import com.campusconnect.entity.AccountStatus;
import com.campusconnect.exception.ApiException;
import com.campusconnect.security.UserPrincipal;
import com.campusconnect.service.ActivityLogService;
import com.campusconnect.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final ActivityLogService activityLogService;

    public AdminController(AdminService adminService, ActivityLogService activityLogService) {
        this.adminService = adminService;
        this.activityLogService = activityLogService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<AuthDto.UserDto>> listUsers(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(adminService.listUsers(role, status, search));
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<AuthDto.UserDto> updateUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserPrincipal principal) {
        String statusStr = body.get("status");
        if (statusStr == null || statusStr.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Account status is required");
        }
        AccountStatus status;
        try {
            status = AccountStatus.valueOf(statusStr.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid account status: " + statusStr);
        }
        return ResponseEntity.ok(adminService.updateUserStatus(id, status, principal));
    }

    @GetMapping("/activity")
    public ResponseEntity<List<DashboardDto.ActivityDto>> getActivity() {
        return ResponseEntity.ok(activityLogService.getAllRecentActivity());
    }
}
