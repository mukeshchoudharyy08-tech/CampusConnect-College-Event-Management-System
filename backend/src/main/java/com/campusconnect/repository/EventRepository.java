package com.campusconnect.repository;

import com.campusconnect.entity.Event;
import com.campusconnect.entity.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByOrganizerIdOrderByEventDateDescStartTimeDesc(Long organizerId);
    List<Event> findByStatusOrderByEventDateAscStartTimeAsc(EventStatus status);
    List<Event> findAllByOrderByEventDateDescStartTimeDesc();
    long countByOrganizerId(Long organizerId);
    long countByCategoryId(Long categoryId);
    long countByStatus(EventStatus status);
}
