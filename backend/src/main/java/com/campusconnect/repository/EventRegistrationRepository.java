package com.campusconnect.repository;

import com.campusconnect.entity.EventRegistration;
import com.campusconnect.entity.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {
    Optional<EventRegistration> findByEventIdAndStudentId(Long eventId, Long studentId);
    Optional<EventRegistration> findByRegistrationCode(String registrationCode);
    Optional<EventRegistration> findByQrToken(String qrToken);
    List<EventRegistration> findByStudentIdOrderByRegisteredAtDesc(Long studentId);
    List<EventRegistration> findByStudentIdAndStatusOrderByRegisteredAtDesc(Long studentId, RegistrationStatus status);
    List<EventRegistration> findByEventIdOrderByRegisteredAtDesc(Long eventId);
    List<EventRegistration> findByEventIdAndStatusOrderByRegisteredAtDesc(Long eventId, RegistrationStatus status);
    List<EventRegistration> findByEventOrganizerIdAndStatusOrderByRegisteredAtDesc(Long organizerId, RegistrationStatus status);
    List<EventRegistration> findTop10ByEventOrganizerIdAndStatusOrderByRegisteredAtDesc(Long organizerId, RegistrationStatus status);
    List<EventRegistration> findByStatusOrderByRegisteredAtAsc(RegistrationStatus status);
    long countByEventIdAndStatus(Long eventId, RegistrationStatus status);
    long countByStatus(RegistrationStatus status);
    long countByStudentIdAndStatus(Long studentId, RegistrationStatus status);
    long countByEventOrganizerIdAndStatus(Long organizerId, RegistrationStatus status);
}
