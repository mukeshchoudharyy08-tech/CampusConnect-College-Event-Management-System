package com.campusconnect.dto;

import java.time.LocalDateTime;
import java.util.List;

public class DashboardDto {

    public static class ActivityDto {
        private Long id;
        private String actorName;
        private String actorRole;
        private String action;
        private String entityType;
        private Long entityId;
        private String details;
        private LocalDateTime createdAt;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getActorName() { return actorName; }
        public void setActorName(String actorName) { this.actorName = actorName; }
        public String getActorRole() { return actorRole; }
        public void setActorRole(String actorRole) { this.actorRole = actorRole; }
        public String getAction() { return action; }
        public void setAction(String action) { this.action = action; }
        public String getEntityType() { return entityType; }
        public void setEntityType(String entityType) { this.entityType = entityType; }
        public Long getEntityId() { return entityId; }
        public void setEntityId(Long entityId) { this.entityId = entityId; }
        public String getDetails() { return details; }
        public void setDetails(String details) { this.details = details; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }

    public static class ChartSeriesDto {
        private List<String> labels;
        private List<Long> values;

        public ChartSeriesDto() {}
        public ChartSeriesDto(List<String> labels, List<Long> values) {
            this.labels = labels;
            this.values = values;
        }

        public List<String> getLabels() { return labels; }
        public void setLabels(List<String> labels) { this.labels = labels; }
        public List<Long> getValues() { return values; }
        public void setValues(List<Long> values) { this.values = values; }
    }

    public static class EventStatDto {
        private Long eventId;
        private String title;
        private String categoryName;
        private String eventDate;
        private String status;
        private long registrations;
        private int capacity;
        private long attendees;
        private double attendancePercentage;
        private double averageRating;

        public Long getEventId() { return eventId; }
        public void setEventId(Long eventId) { this.eventId = eventId; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public String getEventDate() { return eventDate; }
        public void setEventDate(String eventDate) { this.eventDate = eventDate; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public long getRegistrations() { return registrations; }
        public void setRegistrations(long registrations) { this.registrations = registrations; }
        public int getCapacity() { return capacity; }
        public void setCapacity(int capacity) { this.capacity = capacity; }
        public long getAttendees() { return attendees; }
        public void setAttendees(long attendees) { this.attendees = attendees; }
        public double getAttendancePercentage() { return attendancePercentage; }
        public void setAttendancePercentage(double attendancePercentage) { this.attendancePercentage = attendancePercentage; }
        public double getAverageRating() { return averageRating; }
        public void setAverageRating(double averageRating) { this.averageRating = averageRating; }
    }

    public static class PublicStatsDto {
        private long totalEvents;
        private long totalStudents;
        private long totalRegistrations;
        private long totalAttendance;
        private long totalCategories;

        public long getTotalEvents() { return totalEvents; }
        public void setTotalEvents(long totalEvents) { this.totalEvents = totalEvents; }
        public long getTotalStudents() { return totalStudents; }
        public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }
        public long getTotalRegistrations() { return totalRegistrations; }
        public void setTotalRegistrations(long totalRegistrations) { this.totalRegistrations = totalRegistrations; }
        public long getTotalAttendance() { return totalAttendance; }
        public void setTotalAttendance(long totalAttendance) { this.totalAttendance = totalAttendance; }
        public long getTotalCategories() { return totalCategories; }
        public void setTotalCategories(long totalCategories) { this.totalCategories = totalCategories; }
    }

    public static class StudentDashboardDto {
        private long totalRegisteredEvents;
        private long upcomingEventsCount;
        private long attendedEventsCount;
        private long pendingFeedbackCount;
        private List<RegistrationDto.RegistrationResponse> upcomingTickets;
        private List<RegistrationDto.RegistrationResponse> pendingFeedbackEvents;
        private List<ActivityDto> recentActivity;

        public long getTotalRegisteredEvents() { return totalRegisteredEvents; }
        public void setTotalRegisteredEvents(long totalRegisteredEvents) { this.totalRegisteredEvents = totalRegisteredEvents; }
        public long getUpcomingEventsCount() { return upcomingEventsCount; }
        public void setUpcomingEventsCount(long upcomingEventsCount) { this.upcomingEventsCount = upcomingEventsCount; }
        public long getAttendedEventsCount() { return attendedEventsCount; }
        public void setAttendedEventsCount(long attendedEventsCount) { this.attendedEventsCount = attendedEventsCount; }
        public long getPendingFeedbackCount() { return pendingFeedbackCount; }
        public void setPendingFeedbackCount(long pendingFeedbackCount) { this.pendingFeedbackCount = pendingFeedbackCount; }
        public List<RegistrationDto.RegistrationResponse> getUpcomingTickets() { return upcomingTickets; }
        public void setUpcomingTickets(List<RegistrationDto.RegistrationResponse> upcomingTickets) { this.upcomingTickets = upcomingTickets; }
        public List<RegistrationDto.RegistrationResponse> getPendingFeedbackEvents() { return pendingFeedbackEvents; }
        public void setPendingFeedbackEvents(List<RegistrationDto.RegistrationResponse> pendingFeedbackEvents) { this.pendingFeedbackEvents = pendingFeedbackEvents; }
        public List<ActivityDto> getRecentActivity() { return recentActivity; }
        public void setRecentActivity(List<ActivityDto> recentActivity) { this.recentActivity = recentActivity; }
    }

    public static class OrganizerDashboardDto {
        private long totalEventsCreated;
        private long totalRegistrations;
        private long totalAttendees;
        private double attendancePercentage;
        private List<EventDto.EventResponse> upcomingEvents;
        private List<RegistrationDto.RegistrationResponse> recentRegistrations;
        private List<EventStatDto> eventWiseAnalytics;

        public long getTotalEventsCreated() { return totalEventsCreated; }
        public void setTotalEventsCreated(long totalEventsCreated) { this.totalEventsCreated = totalEventsCreated; }
        public long getTotalRegistrations() { return totalRegistrations; }
        public void setTotalRegistrations(long totalRegistrations) { this.totalRegistrations = totalRegistrations; }
        public long getTotalAttendees() { return totalAttendees; }
        public void setTotalAttendees(long totalAttendees) { this.totalAttendees = totalAttendees; }
        public double getAttendancePercentage() { return attendancePercentage; }
        public void setAttendancePercentage(double attendancePercentage) { this.attendancePercentage = attendancePercentage; }
        public List<EventDto.EventResponse> getUpcomingEvents() { return upcomingEvents; }
        public void setUpcomingEvents(List<EventDto.EventResponse> upcomingEvents) { this.upcomingEvents = upcomingEvents; }
        public List<RegistrationDto.RegistrationResponse> getRecentRegistrations() { return recentRegistrations; }
        public void setRecentRegistrations(List<RegistrationDto.RegistrationResponse> recentRegistrations) { this.recentRegistrations = recentRegistrations; }
        public List<EventStatDto> getEventWiseAnalytics() { return eventWiseAnalytics; }
        public void setEventWiseAnalytics(List<EventStatDto> eventWiseAnalytics) { this.eventWiseAnalytics = eventWiseAnalytics; }
    }

    public static class AdminDashboardDto {
        private long totalStudents;
        private long totalOrganizers;
        private long pendingOrganizers;
        private long totalEvents;
        private long totalRegistrations;
        private long totalAttendance;
        private List<EventStatDto> mostPopularEvents;
        private ChartSeriesDto monthlyRegistrations;
        private ChartSeriesDto categoryDistribution;
        private List<ActivityDto> recentActivity;

        public long getTotalStudents() { return totalStudents; }
        public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }
        public long getTotalOrganizers() { return totalOrganizers; }
        public void setTotalOrganizers(long totalOrganizers) { this.totalOrganizers = totalOrganizers; }
        public long getPendingOrganizers() { return pendingOrganizers; }
        public void setPendingOrganizers(long pendingOrganizers) { this.pendingOrganizers = pendingOrganizers; }
        public long getTotalEvents() { return totalEvents; }
        public void setTotalEvents(long totalEvents) { this.totalEvents = totalEvents; }
        public long getTotalRegistrations() { return totalRegistrations; }
        public void setTotalRegistrations(long totalRegistrations) { this.totalRegistrations = totalRegistrations; }
        public long getTotalAttendance() { return totalAttendance; }
        public void setTotalAttendance(long totalAttendance) { this.totalAttendance = totalAttendance; }
        public List<EventStatDto> getMostPopularEvents() { return mostPopularEvents; }
        public void setMostPopularEvents(List<EventStatDto> mostPopularEvents) { this.mostPopularEvents = mostPopularEvents; }
        public ChartSeriesDto getMonthlyRegistrations() { return monthlyRegistrations; }
        public void setMonthlyRegistrations(ChartSeriesDto monthlyRegistrations) { this.monthlyRegistrations = monthlyRegistrations; }
        public ChartSeriesDto getCategoryDistribution() { return categoryDistribution; }
        public void setCategoryDistribution(ChartSeriesDto categoryDistribution) { this.categoryDistribution = categoryDistribution; }
        public List<ActivityDto> getRecentActivity() { return recentActivity; }
        public void setRecentActivity(List<ActivityDto> recentActivity) { this.recentActivity = recentActivity; }
    }
}
