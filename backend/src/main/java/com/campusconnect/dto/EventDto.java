package com.campusconnect.dto;

import com.campusconnect.entity.EventStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class EventDto {

    public static class EventRequest {
        @NotBlank(message = "Event title is required")
        @Size(min = 3, max = 180, message = "Title must be between 3 and 180 characters")
        private String title;

        @NotBlank(message = "Event description is required")
        @Size(min = 10, message = "Description must be at least 10 characters")
        private String description;

        private String bannerUrl;

        @NotNull(message = "Category is required")
        private Long categoryId;

        @NotNull(message = "Event date is required")
        private LocalDate eventDate;

        @NotNull(message = "Start time is required")
        private LocalTime startTime;

        @NotNull(message = "End time is required")
        private LocalTime endTime;

        @NotBlank(message = "Venue is required")
        @Size(max = 200)
        private String venue;

        @NotNull(message = "Maximum capacity is required")
        @Min(value = 1, message = "Capacity must be at least 1")
        @Max(value = 10000, message = "Capacity cannot exceed 10,000")
        private Integer maxCapacity;

        @NotNull(message = "Registration deadline is required")
        private LocalDateTime registrationDeadline;

        private EventStatus status = EventStatus.PUBLISHED;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getBannerUrl() { return bannerUrl; }
        public void setBannerUrl(String bannerUrl) { this.bannerUrl = bannerUrl; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        public LocalDate getEventDate() { return eventDate; }
        public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
        public LocalTime getStartTime() { return startTime; }
        public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
        public LocalTime getEndTime() { return endTime; }
        public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
        public String getVenue() { return venue; }
        public void setVenue(String venue) { this.venue = venue; }
        public Integer getMaxCapacity() { return maxCapacity; }
        public void setMaxCapacity(Integer maxCapacity) { this.maxCapacity = maxCapacity; }
        public LocalDateTime getRegistrationDeadline() { return registrationDeadline; }
        public void setRegistrationDeadline(LocalDateTime registrationDeadline) { this.registrationDeadline = registrationDeadline; }
        public EventStatus getStatus() { return status; }
        public void setStatus(EventStatus status) { this.status = status; }
    }

    public static class EventResponse {
        private Long id;
        private String title;
        private String description;
        private String bannerUrl;
        private Long categoryId;
        private String categoryName;
        private String categoryColor;
        private String categoryIcon;
        private Long organizerId;
        private String organizerName;
        private String organizationName;
        private LocalDate eventDate;
        private LocalTime startTime;
        private LocalTime endTime;
        private String venue;
        private Integer maxCapacity;
        private LocalDateTime registrationDeadline;
        private long currentRegistrations;
        private long availableSeats;
        private long attendanceCount;
        private Double averageRating;
        private long feedbackCount;
        private EventStatus status;
        private boolean registeredByCurrentUser;
        private Long currentUserRegistrationId;
        private boolean attendedByCurrentUser;
        private boolean feedbackSubmittedByCurrentUser;
        private LocalDateTime createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getBannerUrl() { return bannerUrl; }
        public void setBannerUrl(String bannerUrl) { this.bannerUrl = bannerUrl; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public String getCategoryColor() { return categoryColor; }
        public void setCategoryColor(String categoryColor) { this.categoryColor = categoryColor; }
        public String getCategoryIcon() { return categoryIcon; }
        public void setCategoryIcon(String categoryIcon) { this.categoryIcon = categoryIcon; }
        public Long getOrganizerId() { return organizerId; }
        public void setOrganizerId(Long organizerId) { this.organizerId = organizerId; }
        public String getOrganizerName() { return organizerName; }
        public void setOrganizerName(String organizerName) { this.organizerName = organizerName; }
        public String getOrganizationName() { return organizationName; }
        public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }
        public LocalDate getEventDate() { return eventDate; }
        public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
        public LocalTime getStartTime() { return startTime; }
        public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
        public LocalTime getEndTime() { return endTime; }
        public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
        public String getVenue() { return venue; }
        public void setVenue(String venue) { this.venue = venue; }
        public Integer getMaxCapacity() { return maxCapacity; }
        public void setMaxCapacity(Integer maxCapacity) { this.maxCapacity = maxCapacity; }
        public LocalDateTime getRegistrationDeadline() { return registrationDeadline; }
        public void setRegistrationDeadline(LocalDateTime registrationDeadline) { this.registrationDeadline = registrationDeadline; }
        public long getCurrentRegistrations() { return currentRegistrations; }
        public void setCurrentRegistrations(long currentRegistrations) { this.currentRegistrations = currentRegistrations; }
        public long getAvailableSeats() { return availableSeats; }
        public void setAvailableSeats(long availableSeats) { this.availableSeats = availableSeats; }
        public long getAttendanceCount() { return attendanceCount; }
        public void setAttendanceCount(long attendanceCount) { this.attendanceCount = attendanceCount; }
        public Double getAverageRating() { return averageRating; }
        public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }
        public long getFeedbackCount() { return feedbackCount; }
        public void setFeedbackCount(long feedbackCount) { this.feedbackCount = feedbackCount; }
        public EventStatus getStatus() { return status; }
        public void setStatus(EventStatus status) { this.status = status; }
        public boolean isRegisteredByCurrentUser() { return registeredByCurrentUser; }
        public void setRegisteredByCurrentUser(boolean registeredByCurrentUser) { this.registeredByCurrentUser = registeredByCurrentUser; }
        public Long getCurrentUserRegistrationId() { return currentUserRegistrationId; }
        public void setCurrentUserRegistrationId(Long currentUserRegistrationId) { this.currentUserRegistrationId = currentUserRegistrationId; }
        public boolean isAttendedByCurrentUser() { return attendedByCurrentUser; }
        public void setAttendedByCurrentUser(boolean attendedByCurrentUser) { this.attendedByCurrentUser = attendedByCurrentUser; }
        public boolean isFeedbackSubmittedByCurrentUser() { return feedbackSubmittedByCurrentUser; }
        public void setFeedbackSubmittedByCurrentUser(boolean feedbackSubmittedByCurrentUser) { this.feedbackSubmittedByCurrentUser = feedbackSubmittedByCurrentUser; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }
}
