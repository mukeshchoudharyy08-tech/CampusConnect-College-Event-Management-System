package com.campusconnect.repository;

import com.campusconnect.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByRegistrationId(Long registrationId);
    boolean existsByRegistrationId(Long registrationId);
    boolean existsByEventIdAndStudentId(Long eventId, Long studentId);
    List<Attendance> findByEventIdOrderByScannedAtDesc(Long eventId);
    List<Attendance> findByStudentIdOrderByScannedAtDesc(Long studentId);
    long countByEventId(Long eventId);
    long countByStudentId(Long studentId);
    long countByEventOrganizerId(Long organizerId);
}
