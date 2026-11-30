package com.campusconnect.service;

import com.campusconnect.dto.DashboardDto;
import com.campusconnect.dto.EventDto;
import com.campusconnect.dto.RegistrationDto;
import com.campusconnect.entity.*;
import com.campusconnect.repository.*;
import com.campusconnect.security.UserPrincipal;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final EventCategoryRepository categoryRepository;
    private final EventRegistrationRepository registrationRepository;
    private final AttendanceRepository attendanceRepository;
    private final FeedbackRepository feedbackRepository;
    private final EventService eventService;
    private final RegistrationService registrationService;
    private final ActivityLogService activityLogService;

    public DashboardService(UserRepository userRepository,
                            EventRepository eventRepository,
                            EventCategoryRepository categoryRepository,
                            EventRegistrationRepository registrationRepository,
                            AttendanceRepository attendanceRepository,
                            FeedbackRepository feedbackRepository,
                            EventService eventService,
                            RegistrationService registrationService,
                            ActivityLogService activityLogService) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.categoryRepository = categoryRepository;
        this.registrationRepository = registrationRepository;
        this.attendanceRepository = attendanceRepository;
        this.feedbackRepository = feedbackRepository;
        this.eventService = eventService;
        this.registrationService = registrationService;
        this.activityLogService = activityLogService;
    }

    public DashboardDto.PublicStatsDto getPublicStats() {
        DashboardDto.PublicStatsDto dto = new DashboardDto.PublicStatsDto();
        dto.setTotalEvents(eventRepository.count());
        dto.setTotalStudents(userRepository.countByRole(Role.STUDENT));
        dto.setTotalRegistrations(registrationRepository.countByStatus(RegistrationStatus.CONFIRMED));
        dto.setTotalAttendance(attendanceRepository.count());
        dto.setTotalCategories(categoryRepository.count());
        return dto;
    }

    public DashboardDto.StudentDashboardDto getStudentDashboard(UserPrincipal currentUser) {
        Long studentId = currentUser.getId();
        List<EventRegistration> confirmedRegs = registrationRepository
                .findByStudentIdAndStatusOrderByRegisteredAtDesc(studentId, RegistrationStatus.CONFIRMED);

        LocalDate today = LocalDate.now();
        List<RegistrationDto.RegistrationResponse> allResponses = confirmedRegs.stream()
                .map(r -> registrationService.toResponse(r, true))
                .toList();

        List<RegistrationDto.RegistrationResponse> upcomingTickets = allResponses.stream()
                .filter(r -> r.getEventStatus() == EventStatus.PUBLISHED && !r.getEventDate().isBefore(today))
                .toList();

        List<RegistrationDto.RegistrationResponse> pendingFeedback = allResponses.stream()
                .filter(r -> r.isAttended() && r.getEventStatus() == EventStatus.COMPLETED && !r.isFeedbackSubmitted())
                .toList();

        DashboardDto.StudentDashboardDto dto = new DashboardDto.StudentDashboardDto();
        dto.setTotalRegisteredEvents(confirmedRegs.size());
        dto.setUpcomingEventsCount(upcomingTickets.size());
        dto.setAttendedEventsCount(attendanceRepository.countByStudentId(studentId));
        dto.setPendingFeedbackCount(pendingFeedback.size());
        dto.setUpcomingTickets(upcomingTickets);
        dto.setPendingFeedbackEvents(pendingFeedback);
        dto.setRecentActivity(activityLogService.getUserActivity(studentId));
        return dto;
    }

    public DashboardDto.OrganizerDashboardDto getOrganizerDashboard(UserPrincipal currentUser) {
        Long organizerId = currentUser.getId();
        List<Event> events = eventRepository.findByOrganizerIdOrderByEventDateDescStartTimeDesc(organizerId);

        long totalRegs = registrationRepository.countByEventOrganizerIdAndStatus(organizerId, RegistrationStatus.CONFIRMED);
        long totalAtt = attendanceRepository.countByEventOrganizerId(organizerId);
        double pct = totalRegs > 0 ? Math.round((totalAtt * 1000.0) / totalRegs) / 10.0 : 0.0;

        LocalDate today = LocalDate.now();
        List<EventDto.EventResponse> upcoming = events.stream()
                .filter(e -> e.getStatus() == EventStatus.PUBLISHED && !e.getEventDate().isBefore(today))
                .map(e -> eventService.toResponse(e, currentUser))
                .toList();

        List<RegistrationDto.RegistrationResponse> recentRegs = registrationRepository
                .findTop10ByEventOrganizerIdAndStatusOrderByRegisteredAtDesc(organizerId, RegistrationStatus.CONFIRMED)
                .stream()
                .map(r -> registrationService.toResponse(r, false))
                .toList();

        List<DashboardDto.EventStatDto> stats = events.stream()
                .map(this::toEventStat)
                .toList();

        DashboardDto.OrganizerDashboardDto dto = new DashboardDto.OrganizerDashboardDto();
        dto.setTotalEventsCreated(events.size());
        dto.setTotalRegistrations(totalRegs);
        dto.setTotalAttendees(totalAtt);
        dto.setAttendancePercentage(pct);
        dto.setUpcomingEvents(upcoming);
        dto.setRecentRegistrations(recentRegs);
        dto.setEventWiseAnalytics(stats);
        return dto;
    }

    public DashboardDto.AdminDashboardDto getAdminDashboard() {
        DashboardDto.AdminDashboardDto dto = new DashboardDto.AdminDashboardDto();
        dto.setTotalStudents(userRepository.countByRole(Role.STUDENT));
        dto.setTotalOrganizers(userRepository.countByRole(Role.ORGANIZER));
        dto.setPendingOrganizers(userRepository.countByRoleAndStatus(Role.ORGANIZER, AccountStatus.PENDING));
        dto.setTotalEvents(eventRepository.count());
        dto.setTotalRegistrations(registrationRepository.countByStatus(RegistrationStatus.CONFIRMED));
        dto.setTotalAttendance(attendanceRepository.count());

        List<Event> allEvents = eventRepository.findAllByOrderByEventDateDescStartTimeDesc();
        List<DashboardDto.EventStatDto> popular = allEvents.stream()
                .map(this::toEventStat)
                .sorted(Comparator.comparingLong(DashboardDto.EventStatDto::getRegistrations).reversed())
                .limit(6)
                .toList();
        dto.setMostPopularEvents(popular);

        // Monthly registration trend (last 6 months)
        Map<YearMonth, Long> monthCounts = new LinkedHashMap<>();
        YearMonth current = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            monthCounts.put(current.minusMonths(i), 0L);
        }
        List<EventRegistration> confirmed = registrationRepository.findByStatusOrderByRegisteredAtAsc(RegistrationStatus.CONFIRMED);
        for (EventRegistration reg : confirmed) {
            if (reg.getRegisteredAt() != null) {
                YearMonth ym = YearMonth.from(reg.getRegisteredAt());
                if (monthCounts.containsKey(ym)) {
                    monthCounts.merge(ym, 1L, Long::sum);
                }
            }
        }
        List<String> monthLabels = new ArrayList<>();
        List<Long> monthValues = new ArrayList<>();
        for (Map.Entry<YearMonth, Long> entry : monthCounts.entrySet()) {
            monthLabels.add(entry.getKey().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + entry.getKey().getYear());
            monthValues.add(entry.getValue());
        }
        dto.setMonthlyRegistrations(new DashboardDto.ChartSeriesDto(monthLabels, monthValues));

        // Category distribution
        List<EventCategory> categories = categoryRepository.findAllByOrderByNameAsc();
        List<String> catLabels = new ArrayList<>();
        List<Long> catValues = new ArrayList<>();
        for (EventCategory c : categories) {
            catLabels.add(c.getName());
            catValues.add(eventRepository.countByCategoryId(c.getId()));
        }
        dto.setCategoryDistribution(new DashboardDto.ChartSeriesDto(catLabels, catValues));
        dto.setRecentActivity(activityLogService.getAllRecentActivity());
        return dto;
    }

    private DashboardDto.EventStatDto toEventStat(Event e) {
        DashboardDto.EventStatDto s = new DashboardDto.EventStatDto();
        long regs = registrationRepository.countByEventIdAndStatus(e.getId(), RegistrationStatus.CONFIRMED);
        long att = attendanceRepository.countByEventId(e.getId());
        double pct = regs > 0 ? Math.round((att * 1000.0) / regs) / 10.0 : 0.0;
        Double avg = feedbackRepository.findAverageRatingByEventId(e.getId());

        s.setEventId(e.getId());
        s.setTitle(e.getTitle());
        s.setCategoryName(e.getCategory().getName());
        s.setEventDate(e.getEventDate().toString());
        s.setStatus(e.getStatus().name());
        s.setRegistrations(regs);
        s.setCapacity(e.getMaxCapacity());
        s.setAttendees(att);
        s.setAttendancePercentage(pct);
        s.setAverageRating(avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0);
        return s;
    }
}
