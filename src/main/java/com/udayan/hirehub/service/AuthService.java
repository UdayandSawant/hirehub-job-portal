package com.udayan.hirehub.service;

import com.udayan.hirehub.dto.LoginRequest;
import com.udayan.hirehub.dto.RegisterRequest;
import com.udayan.hirehub.model.Role;
import com.udayan.hirehub.model.User;
import com.udayan.hirehub.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class AuthService {

    // Name of the session attribute that remembers who is logged in
    public static final String SESSION_KEY = "userId";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(RegisterRequest request) {
        String email = normalize(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "An account with this email already exists");
        }
        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        return userRepository.save(user);
    }

    public User login(LoginRequest request) {
        User user = userRepository.findByEmail(normalize(request.email()))
                .orElseThrow(this::invalidCredentials);
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw invalidCredentials();
        }
        return user;
    }

    /** The logged-in user, if any. */
    public Optional<User> findCurrentUser(HttpSession session) {
        Object id = session.getAttribute(SESSION_KEY);
        if (id instanceof Long userId) {
            return userRepository.findById(userId);
        }
        return Optional.empty();
    }

    /** The logged-in user, or a 401 error. */
    public User getCurrentUser(HttpSession session) {
        return findCurrentUser(session).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in first"));
    }

    /** The logged-in user, who must have the given role, or a 401 / 403 error. */
    public User requireRole(HttpSession session, Role role) {
        User user = getCurrentUser(session);
        if (user.getRole() != role) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    role == Role.RECRUITER ? "Only recruiters can do this" : "Only candidates can do this");
        }
        return user;
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }

    private String normalize(String email) {
        return email.trim().toLowerCase();
    }
}
