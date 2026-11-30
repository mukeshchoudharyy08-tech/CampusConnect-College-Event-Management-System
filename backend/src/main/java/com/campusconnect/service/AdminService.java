package com.campusconnect.service;

import com.campusconnect.dto.AuthDto;
import com.campusconnect.entity.AccountStatus;
import com.campusconnect.entity.Role;
import com.campusconnect.entity.User;
import com.campusconnect.exception.ApiException;
import com.campusconnect.repository.UserRepository;
import com.campusconnect.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;

    public AdminService(UserRepository userRepository, ActivityLogService activityLogService) {
        this.userRepository = userRepository;
        this.activityLogService = activityLogService;
    }

    public List<AuthDto.UserDto> listUsers(String roleFilter, String statusFilter, String search) {
        String q = search != null ? search.trim().toLowerCase() : "";
        return userRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(u -> roleFilter == null || roleFilter.isBlank() || u.getRole().name().equalsIgnoreCase(roleFilter))
                .filter(u -> statusFilter == null || statusFilter.isBlank() || u.getStatus().name().equalsIgnoreCase(statusFilter))
                .filter(u -> q.isEmpty()
                        || u.getFullName().toLowerCase().contains(q)
                        || u.getEmail().toLowerCase().contains(q)
                        || (u.getDepartment() != null && u.getDepartment().toLowerCase().contains(q)))
                .map(AuthDto.UserDto::fromEntity)
                .toList();
    }

    @Transactional
    public AuthDto.UserDto updateUserStatus(Long targetUserId, AccountStatus newStatus, UserPrincipal adminPrincipal) {
        User admin = userRepository.findById(adminPrincipal.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Admin not found"));
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        if (target.getId().equals(admin.getId()) && newStatus != AccountStatus.ACTIVE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "You cannot deactivate your own admin account");
        }
        if (target.getRole() == Role.ADMIN && newStatus != AccountStatus.ACTIVE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Admin accounts cannot be suspended");
        }

        target.setStatus(newStatus);
        User saved = userRepository.save(target);
        activityLogService.log(admin, "USER_STATUS_UPDATED", "USER", saved.getId(),
                "Set status of " + saved.getEmail() + " to " + newStatus.name());
        return AuthDto.UserDto.fromEntity(saved);
    }
}
