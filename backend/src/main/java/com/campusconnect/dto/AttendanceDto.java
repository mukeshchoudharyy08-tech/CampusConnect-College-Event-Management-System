package com.campusconnect.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public class AttendanceDto {

    public static class ScanQrRequest {
        @NotBlank(message = "QR payload or registration code is required")
        private String qrPayload;

        private Long expectedEventId;

        public String getQrPayload() { return qrPayload; }
        public void setQrPayload(String qrPayload) { this.qrPayload = qrPayload; }
        public Long getExpectedEventId() { return expectedEventId; }
        public void setExpectedEventId(Long expectedEventId) { this.expectedEventId = expectedEventId; }
    }

    public static class ScanQrResponse {
        private String result; // PRESENT, DUPLICATE_ENTRY, INVALID_QR_CODE
        private String message;
        private Long registrationId;
        private String registrationCode;
        private Long eventId;
        private String eventTitle;
        private String studentName;
        private String studentEmail;
        private String studentRollId;
        private String studentDepartment;
        private LocalDateTime scannedAt;

        public String getResult() { return result; }
        public void setResult(String result) { this.result = result; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Long getRegistrationId() { return registrationId; }
        public void setRegistrationId(Long registrationId) { this.registrationId = registrationId; }
        public String getRegistrationCode() { return registrationCode; }
        public void setRegistrationCode(String registrationCode) { this.registrationCode = registrationCode; }
        public Long getEventId() { return eventId; }
        public void setEventId(Long eventId) { this.eventId = eventId; }
        public String getEventTitle() { return eventTitle; }
        public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }
        public String getStudentName() { return studentName; }
        public void setStudentName(String studentName) { this.studentName = studentName; }
        public String getStudentEmail() { return studentEmail; }
        public void setStudentEmail(String studentEmail) { this.studentEmail = studentEmail; }
        public String getStudentRollId() { return studentRollId; }
        public void setStudentRollId(String studentRollId) { this.studentRollId = studentRollId; }
        public String getStudentDepartment() { return studentDepartment; }
        public void setStudentDepartment(String studentDepartment) { this.studentDepartment = studentDepartment; }
        public LocalDateTime getScannedAt() { return scannedAt; }
        public void setScannedAt(LocalDateTime scannedAt) { this.scannedAt = scannedAt; }
    }

    public static class AttendanceRecordDto {
        private Long id;
        private Long registrationId;
        private String registrationCode;
        private Long eventId;
        private String eventTitle;
        private Long studentId;
        private String studentName;
        private String studentEmail;
        private String studentRollId;
        private String studentDepartment;
        private String markedByName;
        private String status;
        private LocalDateTime scannedAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getRegistrationId() { return registrationId; }
        public void setRegistrationId(Long registrationId) { this.registrationId = registrationId; }
        public String getRegistrationCode() { return registrationCode; }
        public void setRegistrationCode(String registrationCode) { this.registrationCode = registrationCode; }
        public Long getEventId() { return eventId; }
        public void setEventId(Long eventId) { this.eventId = eventId; }
        public String getEventTitle() { return eventTitle; }
        public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }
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
        public String getMarkedByName() { return markedByName; }
        public void setMarkedByName(String markedByName) { this.markedByName = markedByName; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public LocalDateTime getScannedAt() { return scannedAt; }
        public void setScannedAt(LocalDateTime scannedAt) { this.scannedAt = scannedAt; }
    }
}
