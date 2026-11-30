package com.campusconnect;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CampusConnectIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("email", email, "password", password));
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("token").asText();
    }

    @Test
    void publicEndpointsAndSeededDataWork() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/healthz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(7))));

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.status == 'DRAFT')]").isEmpty());
    }

    @Test
    void roleBasedSecurityEnforced() throws Exception {
        String studentToken = loginAndGetToken("student@campusconnect.edu", "Student@123");
        String organizerToken = loginAndGetToken("organizer@campusconnect.edu", "Organizer@123");

        // Student cannot access admin or organizer endpoints
        mockMvc.perform(get("/api/dashboard/admin")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/attendance/scan")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"qrPayload\":\"test\"}"))
                .andExpect(status().isForbidden());

        // Organizer cannot access admin user list
        mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", "Bearer " + organizerToken))
                .andExpect(status().isForbidden());

        // Pending organizer cannot log in until approved
        String pendingBody = objectMapper.writeValueAsString(Map.of(
                "email", "pending.org@campusconnect.edu",
                "password", "Organizer@123"));
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pendingBody))
                .andExpect(status().isForbidden());
    }

    @Test
    void fullEventRegistrationQrAttendanceAndFeedbackLifecycle() throws Exception {
        String organizerToken = loginAndGetToken("organizer@campusconnect.edu", "Organizer@123");
        String otherOrganizerToken = loginAndGetToken("cultural@campusconnect.edu", "Organizer@123");
        String studentToken = loginAndGetToken("rohan@campusconnect.edu", "Student@123");

        // 1. Fetch category ID
        MvcResult catRes = mockMvc.perform(get("/api/categories")).andReturn();
        long techCategoryId = objectMapper.readTree(catRes.getResponse().getContentAsString()).get(0).get("id").asLong();

        // 2. Organizer creates a new event with capacity 2
        String eventPayload = objectMapper.writeValueAsString(Map.ofEntries(
                Map.entry("title", "Integration Test Cloud Jam"),
                Map.entry("description", "Hands-on integration test event for QR attendance verification."),
                Map.entry("categoryId", techCategoryId),
                Map.entry("eventDate", LocalDate.now().plusDays(2).toString()),
                Map.entry("startTime", "10:00:00"),
                Map.entry("endTime", "12:00:00"),
                Map.entry("venue", "Test Hall 101"),
                Map.entry("maxCapacity", 2),
                Map.entry("registrationDeadline", LocalDateTime.now().plusDays(1).withNano(0).toString()),
                Map.entry("status", "PUBLISHED")
        ));

        MvcResult createdEventRes = mockMvc.perform(post("/api/events")
                        .header("Authorization", "Bearer " + organizerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Integration Test Cloud Jam"))
                .andReturn();
        long eventId = objectMapper.readTree(createdEventRes.getResponse().getContentAsString()).get("id").asLong();

        // 3. Another organizer cannot modify or scan for this event
        mockMvc.perform(delete("/api/events/" + eventId)
                        .header("Authorization", "Bearer " + otherOrganizerToken))
                .andExpect(status().isForbidden());

        // 4. Student registers for the event -> gets QR token & PNG
        MvcResult regRes = mockMvc.perform(post("/api/registrations")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":" + eventId + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.qrToken").isNotEmpty())
                .andExpect(jsonPath("$.qrImageBase64", startsWith("data:image/png;base64,")))
                .andReturn();
        JsonNode regJson = objectMapper.readTree(regRes.getResponse().getContentAsString());
        long regId = regJson.get("id").asLong();
        String qrToken = regJson.get("qrToken").asText();

        // Duplicate registration blocked
        mockMvc.perform(post("/api/registrations")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"eventId\":" + eventId + "}"))
                .andExpect(status().isConflict());

        // Download QR PNG works
        mockMvc.perform(get("/api/registrations/" + regId + "/qr")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        // 5. Invalid QR scan
        mockMvc.perform(post("/api/attendance/scan")
                        .header("Authorization", "Bearer " + organizerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"qrPayload\":\"CC1:CC-FAKE:BADSIG\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("INVALID_QR_CODE"));

        // 6. Valid QR scan marks PRESENT
        mockMvc.perform(post("/api/attendance/scan")
                        .header("Authorization", "Bearer " + organizerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("qrPayload", qrToken, "expectedEventId", eventId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("PRESENT"))
                .andExpect(jsonPath("$.studentName").value("Rohan Verma"));

        // 7. Duplicate QR scan returns DUPLICATE_ENTRY
        mockMvc.perform(post("/api/attendance/scan")
                        .header("Authorization", "Bearer " + organizerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("qrPayload", qrToken, "expectedEventId", eventId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("DUPLICATE_ENTRY"));

        // 8. Feedback rejected before event is COMPLETED
        mockMvc.perform(post("/api/feedback")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("eventId", eventId, "rating", 5, "comment", "Awesome"))))
                .andExpect(status().isBadRequest());

        // 9. Organizer marks event COMPLETED -> student submits feedback -> duplicate feedback blocked
        mockMvc.perform(patch("/api/events/" + eventId + "/status")
                        .header("Authorization", "Bearer " + organizerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(post("/api/feedback")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("eventId", eventId, "rating", 5, "comment", "Great session!"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));

        mockMvc.perform(post("/api/feedback")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("eventId", eventId, "rating", 4, "comment", "Duplicate"))))
                .andExpect(status().isConflict());
    }
}
