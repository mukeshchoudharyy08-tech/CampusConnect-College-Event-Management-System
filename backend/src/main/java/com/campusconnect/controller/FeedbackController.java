package com.campusconnect.controller;

import com.campusconnect.dto.FeedbackDto;
import com.campusconnect.security.UserPrincipal;
import com.campusconnect.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<FeedbackDto.FeedbackResponse> submitFeedback(
            @Valid @RequestBody FeedbackDto.FeedbackRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.submitFeedback(request, principal));
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<FeedbackDto.EventFeedbackSummaryDto> getEventFeedback(@PathVariable Long eventId) {
        return ResponseEntity.ok(feedbackService.getEventFeedbackSummary(eventId));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<FeedbackDto.FeedbackResponse>> getMyFeedback(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(feedbackService.getMyFeedback(principal.getId()));
    }

    @GetMapping("/organizer")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'ADMIN')")
    public ResponseEntity<List<FeedbackDto.FeedbackResponse>> getOrganizerFeedback(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(feedbackService.getOrganizerFeedback(principal.getId()));
    }
}
