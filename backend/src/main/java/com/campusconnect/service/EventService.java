package com.campusconnect.service;

import com.campusconnect.dto.EventDto;
import com.campusconnect.entity.*;
import com.campusconnect.exception.ApiException;
import com.campusconnect.repository.*;
import com.campusconnect.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final EventCategoryRepository categoryRepository;
    private final EventRegistrationRepository registrationRepository;
    private final AttendanceRepository attendanceRepository;
    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;

    public EventService(EventRepository eventRepository,
                        EventCategoryRepository categoryRepository,
                        EventRegistrationRepository registrationRepository,
                        AttendanceRepository attendanceRepository,
                        FeedbackRepository feedbackRepository,
                        UserRepository userRepository,
                        ActivityLogService activityLogService) {
        this.eventRepository = eventRepository;
        this.categoryRepository = categoryRepository;
        this.registrationRepository = registrationRepository;
        this.attendanceRepository = attendanceRepository;
        this.feedbackRepository = feedbackRepository;
        this.userRepository = userRepository;
        this.activityLogService = activityLogService;
    }

    public List<EventDto.EventResponse> listEvents(String search, Long categoryId, String status,
                                                   boolean upcomingOnly, Long organizerId, UserPrincipal currentUser) {
        List<Event> events = (organizerId != null)
                ? eventRepository.findByOrganizerIdOrderByEventDateDescStartTimeDesc(organizerId)
                : eventRepository.findAllByOrderByEventDateDescStartTimeDesc();

        LocalDate today = LocalDate.now();
        String query = search != null ? search.trim().toLowerCase() : "";

        return events.stream()
                .filter(e -> isVisibleTo(e, currentUser))
                .filter(e -> categoryId == null || e.getCategory().getId().equals(categoryId))
                .filter(e -> status == null || status.isBlank() || e.getStatus().name().equalsIgnoreCase(status))
                .filter(e -> !upcomingOnly || (!e.getEventDate().isBefore(today) && e.getStatus() == EventStatus.PUBLISHED))
                .filter(e -> query.isEmpty()
                        || e.getTitle().toLowerCase().contains(query)
                        || e.getDescription().toLowerCase().contains(query)
                        || e.getVenue().toLowerCase().contains(query)
                        || e.getCategory().getName().toLowerCase().contains(query))
                .map(e -> toResponse(e, currentUser))
                .toList();
    }

    public EventDto.EventResponse getEventById(Long id, UserPrincipal currentUser) {
        Event event = getEventEntity(id);
        if (!isVisibleTo(event, currentUser)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This event is not published yet");
        }
        return toResponse(event, currentUser);
    }

    @Transactional
    public EventDto.EventResponse createEvent(EventDto.EventRequest request, UserPrincipal currentUser) {
        User organizer = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organizer account not found"));

        validateEventTiming(request);
        EventCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Selected category does not exist"));

        Event event = new Event();
        applyRequest(event, request, category);
        event.setOrganizer(organizer);
        if (request.getStatus() != null) {
            event.setStatus(request.getStatus());
        }

        Event saved = eventRepository.save(event);
        activityLogService.log(organizer, "EVENT_CREATED", "EVENT", saved.getId(),
                "Created event: " + saved.getTitle());
        return toResponse(saved, currentUser);
    }

    @Transactional
    public EventDto.EventResponse updateEvent(Long id, EventDto.EventRequest request, UserPrincipal currentUser) {
        Event event = getEventEntity(id);
        User actor = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        enforceEventOwnershipOrAdmin(event, actor);
        validateEventTiming(request);

        long activeRegs = registrationRepository.countByEventIdAndStatus(id, RegistrationStatus.CONFIRMED);
        if (request.getMaxCapacity() < activeRegs) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Maximum capacity (" + request.getMaxCapacity() + ") cannot be less than current confirmed registrations (" + activeRegs + ")");
        }

        EventCategory category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Selected category does not exist"));

        applyRequest(event, request, category);
        if (request.getStatus() != null) {
            event.setStatus(request.getStatus());
        }

        Event saved = eventRepository.save(event);
        activityLogService.log(actor, "EVENT_UPDATED", "EVENT", saved.getId(),
                "Updated event: " + saved.getTitle());
        return toResponse(saved, currentUser);
    }

    @Transactional
    public void deleteEvent(Long id, UserPrincipal currentUser) {
        Event event = getEventEntity(id);
        User actor = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        enforceEventOwnershipOrAdmin(event, actor);

        // Clean up child records safely in order
        List<Feedback> feedbacks = feedbackRepository.findByEventIdOrderByCreatedAtDesc(id);
        feedbackRepository.deleteAll(feedbacks);

        List<Attendance> attendances = attendanceRepository.findByEventIdOrderByScannedAtDesc(id);
        attendanceRepository.deleteAll(attendances);

        List<EventRegistration> regs = registrationRepository.findByEventIdOrderByRegisteredAtDesc(id);
        registrationRepository.deleteAll(regs);

        eventRepository.delete(event);
        activityLogService.log(actor, "EVENT_DELETED", "EVENT", id, "Deleted event: " + event.getTitle());
    }

    public Event getEventEntity(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found"));
    }

    public void enforceEventOwnershipOrAdmin(Event event, User actor) {
        if (actor.getRole() == Role.ADMIN) {
            return;
        }
        if (actor.getRole() == Role.ORGANIZER && event.getOrganizer().getId().equals(actor.getId())) {
            return;
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "You are not authorized to manage this event");
    }

    private boolean isVisibleTo(Event event, UserPrincipal currentUser) {
        if (event.getStatus() != EventStatus.DRAFT) {
            return true;
        }
        if (currentUser == null) {
            return false;
        }
        return currentUser.getRole() == Role.ADMIN
                || (currentUser.getRole() == Role.ORGANIZER && event.getOrganizer().getId().equals(currentUser.getId()));
    }

    private void validateEventTiming(EventDto.EventRequest req) {
        if (!req.getEndTime().isAfter(req.getStartTime())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "End time must be after start time");
        }
    }

    private void applyRequest(Event event, EventDto.EventRequest req, EventCategory category) {
        event.setTitle(req.getTitle().trim());
        event.setDescription(req.getDescription().trim());
        event.setBannerUrl(req.getBannerUrl() != null && !req.getBannerUrl().isBlank()
                ? req.getBannerUrl().trim()
                : defaultBannerForCategory(category.getName()));
        event.setCategory(category);
        event.setEventDate(req.getEventDate());
        event.setStartTime(req.getStartTime());
        event.setEndTime(req.getEndTime());
        event.setVenue(req.getVenue().trim());
        event.setMaxCapacity(req.getMaxCapacity());
        event.setRegistrationDeadline(req.getRegistrationDeadline());
    }

    private String defaultBannerForCategory(String catName) {
        String lower = catName.toLowerCase();
        if (lower.contains("tech")) return "https://images.unsplash.com/photo-1540575467063-178a50c2df87?auto=format&fit=crop&w=1000&q=80";
        if (lower.contains("cultur") || lower.contains("fest")) return "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?auto=format&fit=crop&w=1000&q=80";
        if (lower.contains("sport")) return "https://images.unsplash.com/photo-1461896836934-ffe607ba8211?auto=format&fit=crop&w=1000&q=80";
        if (lower.contains("workshop")) return "https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?auto=format&fit=crop&w=1000&q=80";
        if (lower.contains("seminar")) return "https://images.unsplash.com/photo-1475721027785-f74eccf877e2?auto=format&fit=crop&w=1000&q=80";
        return "https://images.unsplash.com/photo-1523580494863-6f3031224c94?auto=format&fit=crop&w=1000&q=80";
    }

    public EventDto.EventResponse toResponse(Event e, UserPrincipal currentUser) {
        EventDto.EventResponse dto = new EventDto.EventResponse();
        dto.setId(e.getId());
        dto.setTitle(e.getTitle());
        dto.setDescription(e.getDescription());
        dto.setBannerUrl(e.getBannerUrl());
        dto.setCategoryId(e.getCategory().getId());
        dto.setCategoryName(e.getCategory().getName());
        dto.setCategoryColor(e.getCategory().getColor());
        dto.setCategoryIcon(e.getCategory().getIcon());
        dto.setOrganizerId(e.getOrganizer().getId());
        dto.setOrganizerName(e.getOrganizer().getFullName());
        dto.setOrganizationName(e.getOrganizer().getOrganizationName());
        dto.setEventDate(e.getEventDate());
        dto.setStartTime(e.getStartTime());
        dto.setEndTime(e.getEndTime());
        dto.setVenue(e.getVenue());
        dto.setMaxCapacity(e.getMaxCapacity());
        dto.setRegistrationDeadline(e.getRegistrationDeadline());
        dto.setStatus(e.getStatus());
        dto.setCreatedAt(e.getCreatedAt());

        long currentRegs = registrationRepository.countByEventIdAndStatus(e.getId(), RegistrationStatus.CONFIRMED);
        dto.setCurrentRegistrations(currentRegs);
        dto.setAvailableSeats(Math.max(0, e.getMaxCapacity() - currentRegs));
        dto.setAttendanceCount(attendanceRepository.countByEventId(e.getId()));

        Double avgRating = feedbackRepository.findAverageRatingByEventId(e.getId());
        dto.setAverageRating(avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : 0.0);
        dto.setFeedbackCount(feedbackRepository.countByEventId(e.getId()));

        if (currentUser != null) {
            Optional<EventRegistration> regOpt = registrationRepository.findByEventIdAndStudentId(e.getId(), currentUser.getId());
            if (regOpt.isPresent() && regOpt.get().getStatus() == RegistrationStatus.CONFIRMED) {
                dto.setRegisteredByCurrentUser(true);
                dto.setCurrentUserRegistrationId(regOpt.get().getId());
            }
            dto.setAttendedByCurrentUser(attendanceRepository.existsByEventIdAndStudentId(e.getId(), currentUser.getId()));
            dto.setFeedbackSubmittedByCurrentUser(feedbackRepository.existsByEventIdAndStudentId(e.getId(), currentUser.getId()));
        }
        return dto;
    }
}
