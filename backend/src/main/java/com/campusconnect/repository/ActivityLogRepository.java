package com.campusconnect.repository;

import com.campusconnect.entity.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findTop20ByUserIdOrderByCreatedAtDesc(Long userId);
    List<ActivityLog> findTop50ByOrderByCreatedAtDesc();
}
