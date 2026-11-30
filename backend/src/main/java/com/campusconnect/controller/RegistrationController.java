package com.campusconnect.controller;

import com.campusconnect.dto.RegistrationDto;
import com.campusconnect.security.UserPrincipal;
import com.campusconnect.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<RegistrationDto.RegistrationResponse> register(
            @Valid @RequestBody RegistrationDto.RegistrationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(registrationService.registerForEvent(request.getEventId(), principal));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<RegistrationDto.RegistrationResponse>> myRegistrations(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(registrationService.getMyRegistrations(principal.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegistrationDto.RegistrationResponse> getTicket(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(registrationService.getTicket(id, principal));
    }

    @GetMapping("/{id}/qr")
    public ResponseEntity<byte[]> downloadQr(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        byte[] png = registrationService.getTicketQrImage(id, principal);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"campusconnect-ticket-" + id + ".png\"")
                .contentType(MediaType.IMAGE_PNG)
                .body(png);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<RegistrationDto.RegistrationResponse> cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(registrationService.cancelRegistration(id, principal));
    }
}
