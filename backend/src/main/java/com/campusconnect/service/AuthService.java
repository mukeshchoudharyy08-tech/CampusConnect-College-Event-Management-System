package com.campusconnect.service;

import com.campusconnect.dto.AuthDto;
import com.campusconnect.entity.AccountStatus;
import com.campusconnect.entity.Role;
import com.campusconnect.entity.User;
import com.campusconnect.exception.ApiException;
import com.campusconnect.repository.UserRepository;
import com.campusconnect.security.JwtTokenProvider;
import com.campusconnect.security.UserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final ActivityLogService activityLogService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider,
                       ActivityLogService activityLogService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public AuthDto.AuthResponse register(AuthDto.RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }

        Role requestedRole = request.getRole() != null ? request.getRole() : Role.STUDENT;
        if (requestedRole == Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Admin accounts cannot be self-registered");
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(requestedRole);
        user.setDepartment(request.getDepartment());
        user.setPhone(request.getPhone());

        if (requestedRole == Role.ORGANIZER) {
            user.setStatus(AccountStatus.PENDING);
            user.setOrganizationName(request.getOrganizationName());
        } else {
            user.setStatus(AccountStatus.ACTIVE);
            user.setStudentId(request.getStudentId());
        }

        User saved = userRepository.save(user);
        activityLogService.log(saved, "USER_REGISTERED", "USER", saved.getId(),
                saved.getRole().name() + " registered: " + saved.getEmail());

        if (saved.getStatus() == AccountStatus.PENDING) {
            return new AuthDto.AuthResponse(
                    null,
                    AuthDto.UserDto.fromEntity(saved),
                    "Organizer registration submitted. Please wait for administrator approval before logging in.");
        }

        UserPrincipal principal = new UserPrincipal(saved);
        String token = jwtTokenProvider.generateToken(principal);
        return new AuthDto.AuthResponse(token, AuthDto.UserDto.fromEntity(saved), "Registration successful");
    }

    public AuthDto.AuthResponse login(AuthDto.LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        if (user.getStatus() == AccountStatus.PENDING) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your organizer account is pending administrator approval.");
        }
        if (user.getStatus() == AccountStatus.REJECTED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your organizer account request was rejected.");
        }
        if (user.getStatus() == AccountStatus.SUSPENDED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your account has been suspended. Contact administrator.");
        }

        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtTokenProvider.generateToken(principal);
        activityLogService.log(user, "USER_LOGIN", "USER", user.getId(), "Logged in as " + user.getRole());

        return new AuthDto.AuthResponse(token, AuthDto.UserDto.fromEntity(user), "Login successful");
    }

    public User getUserEntity(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public AuthDto.UserDto getCurrentUserProfile(Long userId) {
        return AuthDto.UserDto.fromEntity(getUserEntity(userId));
    }
}
