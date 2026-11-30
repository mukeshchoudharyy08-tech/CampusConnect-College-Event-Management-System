package com.campusconnect.dto;

import com.campusconnect.entity.EventStatus;
import com.campusconnect.entity.RegistrationStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class RegistrationDto {

    public static class RegistrationRequest {
        @NotNull(message = "Event ID is required")
        private Long eventId;

        public Long getEventId() { return eventId; }
        public void setEventId(Long eventId) { this.eventId = eventId; }
    }

    public static class RegistrationResponse {
        private Long id;
        private String registrationCode;
        private String qrToken;
        private String qrImageBase64;
        private RegistrationStatus status;
        private LocalDateTime registeredAt;
        private LocalDateTime cancelledAt;

        private Long eventId;
        private String eventTitle;
        private String eventBannerUrl;
        private String categoryName;
        private LocalDate eventDate;
        private LocalTime startTime;
        private LocalTime endTime;
        private String venue;
        private EventStatus eventStatus;
        private String organizerName;

        private Long studentId;
        private String studentName;
        private String studentEmail;
        private String studentRollId;
        private String studentDepartment;

        private boolean attended;
        private LocalDateTime attendedAt;
        private boolean feedbackSubmitted;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getRegistrationCode() { return registrationCode; }
        public void setRegistrationCode(String registrationCode) { this.registrationCode = registrationCode; }
        public String getQrToken() { return qrToken; }
        public void setQrToken(String qrToken) { this.qrToken = qrToken; }
        public String getQrImageBase64() { return qrImageBase64; }
        public void setQrImageBase64(String qrImageBase64) { this.qrImageBase64 = qrImageBase64; }
        public RegistrationStatus getStatus() { return status; }
        public void setStatus(RegistrationStatus status) { this.status = status; }
        public LocalDateTime getRegisteredAt() { return registeredAt; }
        public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
        public LocalDateTime getCancelledAt() { return cancelledAt; }
        public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }
        public Long getEventId() { return eventId; }
        public void setEventId(Long eventId) { this.eventId = eventId; }
        public String getEventTitle() { return eventTitle; }
        public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }
        public String getEventBannerUrl() { return eventBannerUrl; }
        public void setEventBannerUrl(String eventBannerUrl) { this.eventBannerUrl = eventBannerUrl; }
        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public LocalDate getEventDate() { return eventDate; }
        public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
        public LocalTime getStartTime() { return startTime; }
        public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
        public LocalTime getEndTime() { return endTime; }
        public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
        public String getVenue() { return venue; }
        public void setVenue(String venue) { this.venue = venue; }
        public EventStatus getEventStatus() { return eventStatus; }
        public void setEventStatus(EventStatus eventStatus) { this.eventStatus = eventStatus; }
        public String getOrganizerName() { return organizerName; }
        public void setOrganizerName(String organizerName) { this.organizerName = organizerName; }
        public Long getStudentId() { return studentId; }
        public void setStudentId(Long studentId) { this.studentId = studentId; }
        public String getStudentName() { return studentName; }
        public void setStudentName(String studentName) { this.studentName = studentName; }
        public String getStudentEmail() { return studentEmail; }
        public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
        public String getStudentRollId() { return studentRollId; }
        public void setStudentRollId(String studentRollId) { this.studentRollId = studentRollId; }
        public String getStudentDepartment() { return studentDepartment; }
        public void setStudentDepartment(String studentDepartment) { this.studentDepartment = studentDepartment; }
        public boolean isAttended() { return attended; }
        public void setAttended(boolean attended) { this.attended = attended; }
        public LocalDateTime getAttendedAt() { return attendedAt; }
        public void setAttendedAt(LocalDateTime attendedAt) { this.attendedAt = attendedAt; }
        public boolean isFeedbackSubmitted() { return feedbackSubmitted; }
        public void setFeedbackSubmitted(boolean feedbackSubmitted) { this.feedbackSubmitted = feedbackSubmitted; }
    }
}
