package com.snr.service;

import com.snr.dto.request.*;
import com.snr.dto.response.*;
import com.snr.entity.*;
import com.snr.exception.*;
import com.snr.repository.UserRepository;
import com.snr.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final Duration LOCK_TIME = Duration.ofMinutes(15);

    private record Attempts(int count, Instant last) { }

    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final Map<String, Attempts> failedAttempts = new ConcurrentHashMap<>();   // in memory: one server only

    /** Patients register themselves, so the role is always PATIENT. */
    public AuthResponse register(RegisterRequest request) {
        User user = userService.createUser(request.name(), request.email(), request.phone(), request.password(), Role.PATIENT);
        return buildResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        if (isLocked(email)) throw new TooManyRequestsException("Too many wrong passwords. Try again in 15 minutes");

        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            failedAttempts.merge(email, new Attempts(1, Instant.now()), (old, nu) -> new Attempts(old.count() + 1, nu.last()));
            log.warn("AUDIT failed login for {}", email);
            throw new UnauthorizedException("Invalid credentials");
        }
        failedAttempts.remove(email);
        log.info("AUDIT login {}", email);
        return buildResponse(user);
    }

    private boolean isLocked(String email) {
        Attempts a = failedAttempts.get(email);
        if (a == null) return false;
        if (a.last().plus(LOCK_TIME).isBefore(Instant.now())) { failedAttempts.remove(email); return false; }
        return a.count() >= MAX_FAILED_ATTEMPTS;
    }

    private AuthResponse buildResponse(User user) {
        return new AuthResponse(jwtUtil.generateToken(user), UserResponse.from(user));
    }
}
