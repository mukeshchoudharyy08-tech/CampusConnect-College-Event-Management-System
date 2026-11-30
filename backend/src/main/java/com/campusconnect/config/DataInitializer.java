package com.campusconnect.config;

import com.campusconnect.entity.*;
import com.campusconnect.repository.*;
import com.campusconnect.service.QrCodeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EventCategoryRepository categoryRepository;
    private final EventRepository eventRepository;
    private final EventRegistrationRepository registrationRepository;
    private final AttendanceRepository attendanceRepository;
    private final FeedbackRepository feedbackRepository;
    private final ActivityLogRepository activityLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final QrCodeService qrCodeService;
    private final boolean seedEnabled;

    public DataInitializer(UserRepository userRepository,
                           EventCategoryRepository categoryRepository,
                           EventRepository eventRepository,
                           EventRegistrationRepository registrationRepository,
                           AttendanceRepository attendanceRepository,
                           FeedbackRepository feedbackRepository,
                           ActivityLogRepository activityLogRepository,
                           PasswordEncoder passwordEncoder,
                           QrCodeService qrCodeService,
                           @Value("${campusconnect.seed.enabled:true}") boolean seedEnabled) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.attendanceRepository = attendanceRepository;
        this.feedbackRepository = feedbackRepository;
        this.activityLogRepository = activityLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.qrCodeService = qrCodeService;
        this.seedEnabled = seedEnabled;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled || userRepository.count() > 0) {
            return;
        }

        // 1. Seed Users
        User admin = createUser("Dr. Ananya Rao", "admin@campusconnect.edu", "Admin@123",
                Role.ADMIN, AccountStatus.ACTIVE, null, "Administration", "9800010001", "Dean of Student Affairs");
        User org1 = createUser("Vikram Mehta", "organizer@campusconnect.edu", "Organizer@123",
                Role.ORGANIZER, AccountStatus.ACTIVE, null, "Computer Science", "9800020001", "ACM Student Chapter");
        User org2 = createUser("Neha Kapoor", "cultural@campusconnect.edu", "Organizer@123",
                Role.ORGANIZER, AccountStatus.ACTIVE, null, "Arts & Design", "9800020002", "Cultural & Sports Council");
        User pendingOrg = createUser("Siddharth Nair", "pending.org@campusconnect.edu", "Organizer@123",
                Role.ORGANIZER, AccountStatus.PENDING, null, "Electrical Engineering", "9800020003", "Robotics Society");

        User s1 = createUser("Aarav Sharma", "student@campusconnect.edu", "Student@123",
                Role.STUDENT, AccountStatus.ACTIVE, "CS2024001", "Computer Science", "9800030001", null);
        User s2 = createUser("Priya Patel", "priya@campusconnect.edu", "Student@123",
                Role.STUDENT, AccountStatus.ACTIVE, "EC2024014", "Electronics & Comm.", "9800030002", null);
        User s3 = createUser("Rohan Verma", "rohan@campusconnect.edu", "Student@123",
                Role.STUDENT, AccountStatus.ACTIVE, "ME2024029", "Mechanical Engineering", "9800030003", null);

        userRepository.saveAll(List.of(admin, org1, org2, pendingOrg, s1, s2, s3));

        // 2. Seed Categories
        EventCategory tech = createCategory("Technical", "Hackathons, coding contests, and tech talks", "bi-cpu", "#4f46e5");
        EventCategory cultural = createCategory("Cultural", "Music, dance, theater, and fine arts", "bi-music-note-beamed", "#ec4899");
        EventCategory sports = createCategory("Sports", "Inter-department tournaments and athletics", "bi-trophy", "#10b981");
        EventCategory workshops = createCategory("Workshops", "Hands-on skill labs and bootcamps", "bi-tools", "#f59e0b");
        EventCategory seminars = createCategory("Seminars", "Guest lectures and career symposiums", "bi-mic", "#0ea5e9");
        EventCategory competitions = createCategory("Competitions", "Debates, quizzes, and case challenges", "bi-award", "#8b5cf6");
        EventCategory fest = createCategory("Fest", "Flagship annual college festivals", "bi-stars", "#ef4444");

        categoryRepository.saveAll(List.of(tech, cultural, sports, workshops, seminars, competitions, fest));

        // 3. Seed Events (Upcoming Published + Completed + Draft)
        LocalDate today = LocalDate.now();

        Event e1 = createEvent(
                "HackCampus 2026: 24-Hour AI & Cloud Hackathon",
                "Collaborate in teams of up to 4 to build real-world campus solutions using AI, cloud APIs, and modern web frameworks. Mentors from top tech companies will guide participants throughout the night, with ₹1,00,000 in prizes and internship interviews.",
                "https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&w=1000&q=80",
                tech, org1, today.plusDays(6), LocalTime.of(9, 0), LocalTime.of(18, 0),
                "Innovation Center Auditorium", 120, today.plusDays(5).atTime(23, 59), EventStatus.PUBLISHED);

        Event e2 = createEvent(
                "Full-Stack Spring Boot & Cloud Deployment Workshop",
                "A hands-on intensive bootcamp covering REST API design, JWT authentication, SQLite/PostgreSQL persistence, and deploying scalable web applications. Bring your laptop with JDK 21 installed.",
                "https://images.unsplash.com/photo-1517245386807-bb43f82c33c4?auto=format&fit=crop&w=1000&q=80",
                workshops, org1, today.plusDays(10), LocalTime.of(14, 0), LocalTime.of(17, 30),
                "CS Lab Block B - Room 302", 60, today.plusDays(9).atTime(18, 0), EventStatus.PUBLISHED);

        Event e3 = createEvent(
                "Aurora '26: Annual Cultural Night & Battle of Bands",
                "Experience an unforgettable evening of live college rock bands, classical fusion dance performances, stand-up comedy, and light shows at the Open Air Amphitheatre.",
                "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?auto=format&fit=crop&w=1000&q=80",
                fest, org2, today.plusDays(14), LocalTime.of(17, 30), LocalTime.of(22, 0),
                "Open Air Amphitheatre", 350, today.plusDays(13).atTime(20, 0), EventStatus.PUBLISHED);

        Event e4 = createEvent(
                "Inter-Department Futsal & Basketball Championship",
                "Cheer for your department or compete on the floodlit courts! Knock-out rounds followed by the grand finale. Mandatory QR entry pass required for both players and spectators.",
                "https://images.unsplash.com/photo-1546519638-68e109498ffc?auto=format&fit=crop&w=1000&q=80",
                sports, org2, today.plusDays(4), LocalTime.of(16, 0), LocalTime.of(20, 0),
                "Main Sports Complex", 200, today.plusDays(3).atTime(21, 0), EventStatus.PUBLISHED);

        Event e5 = createEvent(
                "Future of Generative AI & Research Careers Seminar",
                "Keynote session by industry researchers and alumni on publishing papers, building production LLM systems, and preparing for graduate research programs.",
                "https://images.unsplash.com/photo-1475721027785-f74eccf877e2?auto=format&fit=crop&w=1000&q=80",
                seminars, org1, today.minusDays(5), LocalTime.of(11, 0), LocalTime.of(13, 0),
                "Main Seminar Hall A", 150, today.minusDays(6).atTime(18, 0), EventStatus.COMPLETED);

        Event e6 = createEvent(
                "National Parliamentary Debate & Quiz Bowl",
                "Test your general awareness, policy reasoning, and rapid-fire trivia skills against the sharpest teams on campus.",
                "https://images.unsplash.com/photo-1523580494863-6f3031224c94?auto=format&fit=crop&w=1000&q=80",
                competitions, org2, today.minusDays(12), LocalTime.of(10, 0), LocalTime.of(15, 0),
                "Humanities Auditorium", 80, today.minusDays(13).atTime(20, 0), EventStatus.COMPLETED);

        Event e7 = createEvent(
                "Winter Robotics Expo (Draft Preview)",
                "Autonomous rover showcase and drone racing qualifiers — currently finalizing lab safety approvals.",
                "https://images.unsplash.com/photo-1581091226825-a6a2a5aee158?auto=format&fit=crop&w=1000&q=80",
                cultural, org1, today.plusDays(25), LocalTime.of(10, 0), LocalTime.of(16, 0),
                "Engineering Quadrangle", 100, today.plusDays(23).atTime(18, 0), EventStatus.DRAFT);

        eventRepository.saveAll(List.of(e1, e2, e3, e4, e5, e6, e7));

        // 4. Seed Registrations + Attendance + Feedback
        EventRegistration r1 = createReg(e1, s1, LocalDateTime.now().minusDays(2));
        EventRegistration r2 = createReg(e1, s2, LocalDateTime.now().minusDays(1));
        EventRegistration r3 = createReg(e2, s1, LocalDateTime.now().minusDays(1));
        EventRegistration r4 = createReg(e3, s2, LocalDateTime.now().minusHours(10));
        EventRegistration r5 = createReg(e3, s3, LocalDateTime.now().minusHours(5));
        EventRegistration r6 = createReg(e5, s1, LocalDateTime.now().minusDays(8)); // Attended, NO feedback yet (pending feedback!)
        EventRegistration r7 = createReg(e5, s2, LocalDateTime.now().minusDays(8)); // Attended + feedback submitted
        EventRegistration r8 = createReg(e6, s1, LocalDateTime.now().minusDays(15)); // Attended + feedback submitted
        EventRegistration r9 = createReg(e6, s3, LocalDateTime.now().minusDays(15)); // Attended + feedback submitted

        registrationRepository.saveAll(List.of(r1, r2, r3, r4, r5, r6, r7, r8, r9));

        Attendance a1 = createAttendance(r6, org1, LocalDateTime.now().minusDays(5));
        Attendance a2 = createAttendance(r7, org1, LocalDateTime.now().minusDays(5));
        Attendance a3 = createAttendance(r8, org2, LocalDateTime.now().minusDays(12));
        Attendance a4 = createAttendance(r9, org2, LocalDateTime.now().minusDays(12));
        attendanceRepository.saveAll(List.of(a1, a2, a3, a4));

        Feedback f1 = createFeedback(e5, s2, 5, "Incredible keynote! The Q&A on LLM evaluation was super practical.");
        Feedback f2 = createFeedback(e6, s1, 4, "Great energy and well-moderated debate rounds. Sound system could be louder.");
        Feedback f3 = createFeedback(e6, s3, 5, "Best quiz bowl of the semester! Seamless QR check-in at the gate.");
        feedbackRepository.saveAll(List.of(f1, f2, f3));

        // 5. Seed Activity Logs
        activityLogRepository.saveAll(List.of(
                createLog(org1, "EVENT_CREATED", "EVENT", e1.getId(), "Published HackCampus 2026"),
                createLog(s1, "EVENT_REGISTERED", "REGISTRATION", r1.getId(), "Registered for HackCampus 2026"),
                createLog(s2, "FEEDBACK_SUBMITTED", "FEEDBACK", f1.getId(), "Rated Future of Generative AI 5/5"),
                createLog(admin, "SYSTEM_INITIALIZED", "SYSTEM", 0L, "CampusConnect platform ready with sample data")
        ));
    }

    private User createUser(String name, String email, String rawPass, Role role, AccountStatus status,
                            String studentId, String dept, String phone, String orgName) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPass));
        u.setRole(role);
        u.setStatus(status);
        u.setStudentId(studentId);
        u.setDepartment(dept);
        u.setPhone(phone);
        u.setOrganizationName(orgName);
        return u;
    }

    private EventCategory createCategory(String name, String desc, String icon, String color) {
        EventCategory c = new EventCategory();
        c.setName(name);
        c.setDescription(desc);
        c.setIcon(icon);
        c.setColor(color);
        return c;
    }

    private Event createEvent(String title, String desc, String banner, EventCategory cat, User org,
                              LocalDate date, LocalTime start, LocalTime end, String venue,
                              int capacity, LocalDateTime deadline, EventStatus status) {
        Event e = new Event();
        e.setTitle(title);
        e.setDescription(desc);
        e.setBannerUrl(banner);
        e.setCategory(cat);
        e.setOrganizer(org);
        e.setEventDate(date);
        e.setStartTime(start);
        e.setEndTime(end);
        e.setVenue(venue);
        e.setMaxCapacity(capacity);
        e.setRegistrationDeadline(deadline);
        e.setStatus(status);
        return e;
    }

    private EventRegistration createReg(Event event, User student, LocalDateTime registeredAt) {
        EventRegistration reg = new EventRegistration();
        String code = qrCodeService.generateRegistrationCode(event.getId());
        reg.setRegistrationCode(code);
        reg.setQrToken(qrCodeService.generateSignedQrToken(code));
        reg.setEvent(event);
        reg.setStudent(student);
        reg.setStatus(RegistrationStatus.CONFIRMED);
        reg.setRegisteredAt(registeredAt);
        return reg;
    }

    private Attendance createAttendance(EventRegistration reg, User marker, LocalDateTime scannedAt) {
        Attendance a = new Attendance();
        a.setRegistration(reg);
        a.setEvent(reg.getEvent());
        a.setStudent(reg.getStudent());
        a.setMarkedBy(marker);
        a.setStatus(AttendanceStatus.PRESENT);
        a.setScannedAt(scannedAt);
        return a;
    }

    private Feedback createFeedback(Event event, User student, int rating, String comment) {
        Feedback f = new Feedback();
        f.setEvent(event);
        f.setStudent(student);
        f.setRating(rating);
        f.setComment(comment);
        return f;
    }

    private ActivityLog createLog(User user, String action, String type, Long entityId, String details) {
        ActivityLog l = new ActivityLog();
        l.setUser(user);
        l.setAction(action);
        l.setEntityType(type);
        l.setEntityId(entityId);
        l.setDetails(details);
        return l;
    }
}
