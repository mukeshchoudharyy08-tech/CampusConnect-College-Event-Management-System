package com.campusconnect.service;

import com.campusconnect.dto.AttendanceDto;
import com.campusconnect.entity.*;
import com.campusconnect.exception.ApiException;
import com.campusconnect.repository.AttendanceRepository;
import com.campusconnect.repository.EventRegistrationRepository;
import com.campusconnect.repository.UserRepository;
import com.campusconnect.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class AttendanceService {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final AttendanceRepository attendanceRepository;
    private final EventRegistrationRepository registrationRepository;
    private final UserRepository userRepository;
    private final QrCodeService qrCodeService;
    private final EventService eventService;
    private final ActivityLogService activityLogService;

    public AttendanceService(AttendanceRepository attendanceRepository,
                             EventRegistrationRepository registrationRepository,
                             UserRepository userRepository,
                             QrCodeService qrCodeService,
                             EventService eventService,
                             ActivityLogService activityLogService) {
        this.attendanceRepository = attendanceRepository;
        this.registrationRepository = registrationRepository;
        this.userRepository = userRepository;
        this.qrCodeService = qrCodeService;
        this.eventService = eventService;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public AttendanceDto.ScanQrResponse scanQrAndMarkAttendance(AttendanceDto.ScanQrRequest request, UserPrincipal currentUser) {
        User scanner = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        if (scanner.getRole() != Role.ORGANIZER && scanner.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only organizers or administrators can mark attendance");
        }

        String raw = request.getQrPayload() != null ? request.getQrPayload().trim() : "";
        if (raw.isEmpty()) {
            return invalidResponse("INVALID QR CODE: Empty QR payload.");
        }

        Optional<EventRegistration> regOpt;
        if (raw.startsWith("CC1:")) {
            if (!qrCodeService.isValidSignedTokenFormat(raw)) {
                return invalidResponse("INVALID QR CODE: Tampered or unrecognized QR signature.");
            }
            regOpt = registrationRepository.findByQrToken(raw);
        } else {
            regOpt = registrationRepository.findByRegistrationCode(raw.toUpperCase());
        }

        if (regOpt.isEmpty()) {
            return invalidResponse("INVALID QR CODE: Registration does not exist.");
        }

        EventRegistration reg = regOpt.get();
        Event event = reg.getEvent();

        if (scanner.getRole() == Role.ORGANIZER && !event.getOrganizer().getId().equals(scanner.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "You are not authorized to scan tickets for '" + event.getTitle() + "'");
        }

        if (request.getExpectedEventId() != null && !event.getId().equals(request.getExpectedEventId())) {
            return invalidResponse("INVALID QR CODE: Ticket is for '" + event.getTitle() + "', not the selected event.");
        }

        if (reg.getStatus() != RegistrationStatus.CONFIRMED) {
            return invalidResponse("INVALID QR CODE: This registration was cancelled.");
        }

        if (event.getStatus() == EventStatus.CANCELLED) {
            return invalidResponse("INVALID QR CODE: This event has been cancelled.");
        }

        Optional<Attendance> existingAtt = attendanceRepository.findByRegistrationId(reg.getId());
        if (existingAtt.isPresent()) {
            Attendance att = existingAtt.get();
            AttendanceDto.ScanQrResponse dup = buildStudentScanResponse(reg, "DUPLICATE_ENTRY",
                    "DUPLICATE ENTRY: Already checked in at " + att.getScannedAt().format(TIME_FMT));
            dup.setScannedAt(att.getScannedAt());
            return dup;
        }

        Attendance attendance = new Attendance();
        attendance.setRegistration(reg);
        attendance.setEvent(event);
        attendance.setStudent(reg.getStudent());
        attendance.setMarkedBy(scanner);
        attendance.setStatus(AttendanceStatus.PRESENT);
        attendance.setScannedAt(LocalDateTime.now());
        Attendance saved = attendanceRepository.save(attendance);

        activityLogService.log(scanner, "ATTENDANCE_MARKED", "ATTENDANCE", saved.getId(),
                "Marked PRESENT for " + reg.getStudent().getFullName() + " at " + event.getTitle());

        AttendanceDto.ScanQrResponse ok = buildStudentScanResponse(reg, "PRESENT",
                "Check-in successful! Marked PRESENT.");
        ok.setScannedAt(saved.getScannedAt());
        return ok;
    }

    public List<AttendanceDto.AttendanceRecordDto> getEventAttendance(Long eventId, UserPrincipal currentUser) {
        Event event = eventService.getEventEntity(eventId);
        User actor = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        eventService.enforceEventOwnershipOrAdmin(event, actor);

        return attendanceRepository.findByEventIdOrderByScannedAtDesc(eventId).stream()
                .map(this::toRecordDto)
                .toList();
    }

    private AttendanceDto.ScanQrResponse invalidResponse(String message) {
        AttendanceDto.ScanQrResponse res = new AttendanceDto.ScanQrResponse();
        res.setResult("INVALID_QR_CODE");
        res.setMessage(message);
        return res;
    }

    private AttendanceDto.ScanQrResponse buildStudentScanResponse(EventRegistration reg, String result, String message) {
        AttendanceDto.ScanQrResponse res = new AttendanceDto.ScanQrResponse();
        res.setResult(result);
        res.setMessage(message);
        res.setRegistrationId(reg.getId());
        res.setRegistrationCode(reg.getRegistrationCode());
        res.setEventId(reg.getEvent().getId());
        res.setEventTitle(reg.getEvent().getTitle());
        res.setStudentName(reg.getStudent().getFullName());
        res.setStudentEmail(reg.getStudent().getEmail());
        res.setStudentRollId(reg.getStudent().getStudentId());
        res.setStudentDepartment(reg.getStudent().getDepartment());
        return res;
    }

    private AttendanceDto.AttendanceRecordDto toRecordDto(Attendance a) {
        AttendanceDto.AttendanceRecordDto dto = new AttendanceDto.AttendanceRecordDto();
        dto.setId(a.getId());
        dto.setRegistrationId(a.getRegistration().getId());
        dto.setRegistrationCode(a.getRegistration().getRegistrationCode());
        dto.setEventId(a.getEvent().getId());
        dto.setEventTitle(a.getEvent().getTitle());
        dto.setStudentId(a.getStudent().getId());
        dto.setStudentName(a.getStudent().getFullName());
        dto.setStudentEmail(a.getStudent().getEmail());
        dto.setStudentRollId(a.getStudent().getStudentId());
        dto.setStudentDepartment(a.getStudent().getDepartment());
        dto.setMarkedByName(a.getMarkedBy().getFullName());
        dto.setStatus(a.getStatus().name());
        dto.setScannedAt(a.getScannedAt());
        return dto;
    }
}
