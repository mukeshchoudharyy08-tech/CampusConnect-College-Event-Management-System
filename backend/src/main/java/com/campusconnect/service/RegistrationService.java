package com.campusconnect.service;

import com.campusconnect.dto.RegistrationDto;
import com.campusconnect.entity.*;
import com.campusconnect.exception.ApiException;
import com.campusconnect.repository.*;
import com.campusconnect.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RegistrationService {

    private final EventRegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;
    private final FeedbackRepository feedbackRepository;
    private final QrCodeService qrCodeService;
    private final EmailService emailService;
    private final ActivityLogService activityLogService;
    private final EventService eventService;

    public RegistrationService(EventRegistrationRepository registrationRepository,
                               EventRepository eventRepository,
                               UserRepository userRepository,
                               AttendanceRepository attendanceRepository,
                               FeedbackRepository feedbackRepository,
                               QrCodeService qrCodeService,
                               EmailService emailService,
                               ActivityLogService activityLogService,
                               EventService eventService) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.attendanceRepository = attendanceRepository;
        this.feedbackRepository = feedbackRepository;
        this.qrCodeService = qrCodeService;
        this.emailService = emailService;
        this.activityLogService = activityLogService;
        this.eventService = eventService;
    }

    @Transactional
    public RegistrationDto.RegistrationResponse registerForEvent(Long eventId, UserPrincipal currentUser) {
        if (currentUser.getRole() != Role.STUDENT) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only student accounts can register for events");
        }

        User student = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Student not found"));
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found"));

        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Registrations are only open for published events");
        }

        if (LocalDateTime.now().isAfter(event.getRegistrationDeadline())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Registration deadline for this event has passed");
        }

        Optional<EventRegistration> existingOpt = registrationRepository.findByEventIdAndStudentId(eventId, student.getId());
        if (existingOpt.isPresent() && existingOpt.get().getStatus() == RegistrationStatus.CONFIRMED) {
            throw new ApiException(HttpStatus.CONFLICT, "You are already registered for this event");
        }

        long confirmedCount = registrationRepository.countByEventIdAndStatus(eventId, RegistrationStatus.CONFIRMED);
        if (confirmedCount >= event.getMaxCapacity()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Event has reached maximum capacity (" + event.getMaxCapacity() + " seats)");
        }

        EventRegistration reg = existingOpt.orElseGet(EventRegistration::new);
        String code = qrCodeService.generateRegistrationCode(eventId);
        reg.setRegistrationCode(code);
        reg.setQrToken(qrCodeService.generateSignedQrToken(code));
        reg.setEvent(event);
        reg.setStudent(student);
        reg.setStatus(RegistrationStatus.CONFIRMED);
        reg.setRegisteredAt(LocalDateTime.now());
        reg.setCancelledAt(null);

        EventRegistration saved = registrationRepository.save(reg);
        activityLogService.log(student, "EVENT_REGISTERED", "REGISTRATION", saved.getId(),
                "Registered for " + event.getTitle() + " (" + code + ")");

        emailService.sendRegistrationConfirmation(
                student.getEmail(),
                student.getFullName(),
                event.getTitle(),
                code,
                event.getVenue(),
                event.getEventDate() + " " + event.getStartTime());

        return toResponse(saved, true);
    }

    @Transactional
    public RegistrationDto.RegistrationResponse cancelRegistration(Long registrationId, UserPrincipal currentUser) {
        EventRegistration reg = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Registration not found"));

        if (!reg.getStudent().getId().equals(currentUser.getId()) && currentUser.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only cancel your own registration");
        }

        if (reg.getStatus() == RegistrationStatus.CANCELLED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Registration is already cancelled");
        }

        if (attendanceRepository.existsByRegistrationId(reg.getId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot cancel registration after attendance has been marked");
        }

        reg.setStatus(RegistrationStatus.CANCELLED);
        reg.setCancelledAt(LocalDateTime.now());
        EventRegistration saved = registrationRepository.save(reg);

        activityLogService.log(reg.getStudent(), "REGISTRATION_CANCELLED", "REGISTRATION", saved.getId(),
                "Cancelled registration for " + reg.getEvent().getTitle());
        return toResponse(saved, false);
    }

    public List<RegistrationDto.RegistrationResponse> getMyRegistrations(Long studentId) {
        return registrationRepository.findByStudentIdOrderByRegisteredAtDesc(studentId).stream()
                .map(r -> toResponse(r, r.getStatus() == RegistrationStatus.CONFIRMED))
                .toList();
    }

    public RegistrationDto.RegistrationResponse getTicket(Long registrationId, UserPrincipal currentUser) {
        EventRegistration reg = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Registration not found"));

        boolean isOwner = reg.getStudent().getId().equals(currentUser.getId());
        boolean isEventOrganizer = currentUser.getRole() == Role.ORGANIZER
                && reg.getEvent().getOrganizer().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        if (!isOwner && !isEventOrganizer && !isAdmin) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Access denied to this ticket");
        }

        return toResponse(reg, true);
    }

    public byte[] getTicketQrImage(Long registrationId, UserPrincipal currentUser) {
        EventRegistration reg = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Registration not found"));

        if (!reg.getStudent().getId().equals(currentUser.getId())
                && currentUser.getRole() != Role.ADMIN
                && !(currentUser.getRole() == Role.ORGANIZER && reg.getEvent().getOrganizer().getId().equals(currentUser.getId()))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Access denied to this QR pass");
        }

        if (reg.getStatus() != RegistrationStatus.CONFIRMED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "QR pass is inactive for cancelled registrations");
        }
        return qrCodeService.generateQrPng(reg.getQrToken(), 320);
    }

    public List<RegistrationDto.RegistrationResponse> getEventParticipants(
            Long eventId, String search, String attendanceFilter, UserPrincipal currentUser) {
        Event event = eventService.getEventEntity(eventId);
        User actor = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        eventService.enforceEventOwnershipOrAdmin(event, actor);

        String q = search != null ? search.trim().toLowerCase() : "";
        return registrationRepository.findByEventIdAndStatusOrderByRegisteredAtDesc(eventId, RegistrationStatus.CONFIRMED)
                .stream()
                .map(r -> toResponse(r, false))
                .filter(dto -> q.isEmpty()
                        || dto.getStudentName().toLowerCase().contains(q)
                        || dto.getStudentEmail().toLowerCase().contains(q)
                        || (dto.getStudentRollId() != null && dto.getStudentRollId().toLowerCase().contains(q))
                        || (dto.getStudentDepartment() != null && dto.getStudentDepartment().toLowerCase().contains(q))
                        || dto.getRegistrationCode().toLowerCase().contains(q))
                .filter(dto -> {
                    if ("PRESENT".equalsIgnoreCase(attendanceFilter)) return dto.isAttended();
                    if ("ABSENT".equalsIgnoreCase(attendanceFilter)) return !dto.isAttended();
                    return true;
                })
                .toList();
    }

    public RegistrationDto.RegistrationResponse toResponse(EventRegistration r, boolean includeQrImage) {
        RegistrationDto.RegistrationResponse dto = new RegistrationDto.RegistrationResponse();
        dto.setId(r.getId());
        dto.setRegistrationCode(r.getRegistrationCode());
        dto.setQrToken(r.getQrToken());
        if (includeQrImage && r.getStatus() == RegistrationStatus.CONFIRMED) {
            dto.setQrImageBase64(qrCodeService.generateQrBase64DataUri(r.getQrToken()));
        }
        dto.setStatus(r.getStatus());
        dto.setRegisteredAt(r.getRegisteredAt());
        dto.setCancelledAt(r.getCancelledAt());

        Event e = r.getEvent();
        dto.setEventId(e.getId());
        dto.setEventTitle(e.getTitle());
        dto.setEventBannerUrl(e.getBannerUrl());
        dto.setCategoryName(e.getCategory().getName());
        dto.setEventDate(e.getEventDate());
        dto.setStartTime(e.getStartTime());
        dto.setEndTime(e.getEndTime());
        dto.setVenue(e.getVenue());
        dto.setEventStatus(e.getStatus());
        dto.setOrganizerName(e.getOrganizer().getFullName());

        User s = r.getStudent();
        dto.setStudentId(s.getId());
        dto.setStudentName(s.getFullName());
        dto.setStudentEmail(s.getEmail());
        dto.setStudentRollId(s.getStudentId());
        dto.setStudentDepartment(s.getDepartment());

        attendanceRepository.findByRegistrationId(r.getId()).ifPresent(att -> {
            dto.setAttended(true);
            dto.setAttendedAt(att.getScannedAt());
        });
        dto.setFeedbackSubmitted(feedbackRepository.existsByEventIdAndStudentId(e.getId(), s.getId()));
        return dto;
    }
}
