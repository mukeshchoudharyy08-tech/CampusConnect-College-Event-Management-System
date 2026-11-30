package com.campusconnect.service;

import com.campusconnect.dto.DashboardDto;
import com.campusconnect.entity.ActivityLog;
import com.campusconnect.entity.User;
import com.campusconnect.repository.ActivityLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    @Transactional
    public void log(User user, String action, String entityType, Long entityId, String details) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDetails(details);
        activityLogRepository.save(log);
    }

    public List<DashboardDto.ActivityDto> getUserActivity(Long userId) {
        return activityLogRepository.findTop20ByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public List<DashboardDto.ActivityDto> getAllRecentActivity() {
        return activityLogRepository.findTop50ByOrderByCreatedAtDesc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    private DashboardDto.ActivityDto toDto(ActivityLog log) {
        DashboardDto.ActivityDto dto = new DashboardDto.ActivityDto();
        dto.setId(log.getId());
        if (log.getUser() != null) {
            dto.setActorName(log.getUser().getFullName());
            dto.setActorRole(log.getUser().getRole().name());
        } else {
            dto.setActorName("System");
            dto.setActorRole("SYSTEM");
        }
        dto.setAction(log.getAction());
        dto.setEntityType(log.getEntityType());
        dto.setEntityId(log.getEntityId());
        dto.setDetails(log.getDetails());
        dto.setCreatedAt(log.getCreatedAt());
        return dto;
    }
}
