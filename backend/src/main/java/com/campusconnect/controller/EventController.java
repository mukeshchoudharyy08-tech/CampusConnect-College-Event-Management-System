package com.campusconnect.controller;

import com.campusconnect.dto.EventDto;
import com.campusconnect.dto.RegistrationDto;
import com.campusconnect.entity.Event;
import com.campusconnect.entity.EventStatus;
import com.campusconnect.entity.User;
import com.campusconnect.exception.ApiException;
import com.campusconnect.repository.EventRepository;
import com.campusconnect.security.UserPrincipal;
import com.campusconnect.service.ActivityLogService;
import com.campusconnect.service.AuthService;
import com.campusconnect.service.EventService;
import com.campusconnect.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;
    private final RegistrationService registrationService;
    private final AuthService authService;
    private final EventRepository eventRepository;
    private final ActivityLogService activityLogService;

    public EventController(EventService eventService,
                           RegistrationService registrationService,
                           AuthService authService,
                           EventRepository eventRepository,
                           ActivityLogService activityLogService) {
        this.eventService = eventService;
        this.registrationService = registrationService;
        this.authService = authService;
        this.eventRepository = eventRepository;
        this.activityLogService = activityLogService;
    }

    @GetMapping
    public ResponseEntity<List<EventDto.EventResponse>> listEvents(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "false") boolean upcomingOnly,
            @RequestParam(required = false) Long organizerId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(eventService.listEvents(search, categoryId, status, upcomingOnly, organizerId, principal));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventDto.EventResponse> getEvent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(eventService.getEventById(id, principal));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<EventDto.EventResponse> createEvent(
            @Valid @RequestBody EventDto.EventRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.createEvent(request, principal));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<EventDto.EventResponse> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventDto.EventRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(eventService.updateEvent(id, request, principal));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<EventDto.EventResponse> updateEventStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserPrincipal principal) {
        String statusStr = body.get("status");
        if (statusStr == null || statusStr.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Status is required");
        }
        EventStatus newStatus;
        try {
            newStatus = EventStatus.valueOf(statusStr.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid event status: " + statusStr);
        }
        Event event = eventService.getEventEntity(id);
        User actor = authService.getUserEntity(principal.getId());
        eventService.enforceEventOwnershipOrAdmin(event, actor);
        event.setStatus(newStatus);
        Event saved = eventRepository.save(event);
        activityLogService.log(actor, "EVENT_STATUS_CHANGED", "EVENT", saved.getId(),
                "Changed status of '" + saved.getTitle() + "' to " + newStatus.name());
        return ResponseEntity.ok(eventService.toResponse(saved, principal));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<Map<String, String>> deleteEvent(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        eventService.deleteEvent(id, principal);
        return ResponseEntity.ok(Map.of("message", "Event deleted successfully"));
    }

    @GetMapping("/{id}/participants")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<List<RegistrationDto.RegistrationResponse>> getParticipants(
            @PathVariable Long id,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String attendance,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(registrationService.getEventParticipants(id, search, attendance, principal));
    }

    @GetMapping("/{id}/participants/export")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<byte[]> exportParticipantsCsv(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        List<RegistrationDto.RegistrationResponse> participants =
                registrationService.getEventParticipants(id, null, null, principal);

        StringBuilder sb = new StringBuilder("Registration Code,Student Name,Email,Student ID,Department,Registered At,Attendance,Checked In At\n");
        for (RegistrationDto.RegistrationResponse p : participants) {
            sb.append(csv(p.getRegistrationCode())).append(',')
                    .append(csv(p.getStudentName())).append(',')
                    .append(csv(p.getStudentEmail())).append(',')
                    .append(csv(p.getStudentRollId())).append(',')
                    .append(csv(p.getStudentDepartment())).append(',')
                    .append(csv(p.getRegisteredAt() != null ? p.getRegisteredAt().toString() : "")).append(',')
                    .append(p.isAttended() ? "PRESENT" : "ABSENT").append(',')
                    .append(csv(p.getAttendedAt() != null ? p.getAttendedAt().toString() : ""))
                    .append('\n');
        }

        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"participants-event-" + id + ".csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(bytes);
    }

    private String csv(String value) {
        if (value == null) return "\"\"";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
