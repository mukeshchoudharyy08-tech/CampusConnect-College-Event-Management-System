package com.campusconnect.service;

import com.campusconnect.dto.FeedbackDto;
import com.campusconnect.entity.*;
import com.campusconnect.exception.ApiException;
import com.campusconnect.repository.AttendanceRepository;
import com.campusconnect.repository.EventRepository;
import com.campusconnect.repository.FeedbackRepository;
import com.campusconnect.repository.UserRepository;
import com.campusconnect.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final EventRepository eventRepository;
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;

    public FeedbackService(FeedbackRepository feedbackRepository,
                           EventRepository eventRepository,
                           AttendanceRepository attendanceRepository,
                           UserRepository userRepository,
                           ActivityLogService activityLogService) {
        this.feedbackRepository = feedbackRepository;
        this.eventRepository = eventRepository;
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public FeedbackDto.FeedbackResponse submitFeedback(FeedbackDto.FeedbackRequest request, UserPrincipal currentUser) {
        if (currentUser.getRole() != Role.STUDENT) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only students can submit event feedback");
        }

        User student = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Student not found"));
        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found"));

        if (event.getStatus() != EventStatus.COMPLETED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Feedback can only be submitted after an event is marked COMPLETED");
        }

        if (!attendanceRepository.existsByEventIdAndStudentId(event.getId(), student.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only students marked PRESENT can submit feedback for this event");
        }

        if (feedbackRepository.existsByEventIdAndStudentId(event.getId(), student.getId())) {
            throw new ApiException(HttpStatus.CONFLICT, "You have already submitted feedback for this event");
        }

        Feedback feedback = new Feedback();
        feedback.setEvent(event);
        feedback.setStudent(student);
        feedback.setRating(request.getRating());
        feedback.setComment(request.getComment() != null ? request.getComment().trim() : "");

        Feedback saved = feedbackRepository.save(feedback);
        activityLogService.log(student, "FEEDBACK_SUBMITTED", "FEEDBACK", saved.getId(),
                "Rated '" + event.getTitle() + "' " + saved.getRating() + "/5");
        return toResponse(saved);
    }

    public FeedbackDto.EventFeedbackSummaryDto getEventFeedbackSummary(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found"));
        List<Feedback> list = feedbackRepository.findByEventIdOrderByCreatedAtDesc(eventId);

        Map<Integer, Long> dist = new LinkedHashMap<>();
        for (int star = 5; star >= 1; star--) {
            dist.put(star, 0L);
        }
        double sum = 0;
        for (Feedback f : list) {
            dist.merge(f.getRating(), 1L, Long::sum);
            sum += f.getRating();
        }
        double avg = list.isEmpty() ? 0.0 : Math.round((sum / list.size()) * 10.0) / 10.0;

        FeedbackDto.EventFeedbackSummaryDto summary = new FeedbackDto.EventFeedbackSummaryDto();
        summary.setEventId(event.getId());
        summary.setEventTitle(event.getTitle());
        summary.setAverageRating(avg);
        summary.setTotalReviews(list.size());
        summary.setRatingDistribution(dist);
        summary.setReviews(list.stream().map(this::toResponse).toList());
        return summary;
    }

    public List<FeedbackDto.FeedbackResponse> getMyFeedback(Long studentId) {
        return feedbackRepository.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<FeedbackDto.FeedbackResponse> getOrganizerFeedback(Long organizerId) {
        return feedbackRepository.findByEventOrganizerIdOrderByCreatedAtDesc(organizerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private FeedbackDto.FeedbackResponse toResponse(Feedback f) {
        FeedbackDto.FeedbackResponse dto = new FeedbackDto.FeedbackResponse();
        dto.setId(f.getId());
        dto.setEventId(f.getEvent().getId());
        dto.setEventTitle(f.getEvent().getTitle());
        dto.setStudentId(f.getStudent().getId());
        dto.setStudentName(f.getStudent().getFullName());
        dto.setStudentDepartment(f.getStudent().getDepartment());
        dto.setRating(f.getRating());
        dto.setComment(f.getComment());
        dto.setCreatedAt(f.getCreatedAt());
        return dto;
    }
}
