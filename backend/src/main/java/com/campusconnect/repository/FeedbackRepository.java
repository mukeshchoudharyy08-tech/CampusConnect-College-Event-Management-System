package com.campusconnect.repository;

import com.campusconnect.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findByEventIdOrderByCreatedAtDesc(Long eventId);
    List<Feedback> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    List<Feedback> findByEventOrganizerIdOrderByCreatedAtDesc(Long organizerId);
    boolean existsByEventIdAndStudentId(Long eventId, Long studentId);
    long countByEventId(Long eventId);

    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.event.id = :eventId")
    Double findAverageRatingByEventId(@Param("eventId") Long eventId);
}
