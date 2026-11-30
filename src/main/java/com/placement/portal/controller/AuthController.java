package com.placement.portal.controller;

import com.placement.portal.model.User;
import com.placement.portal.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Register, login, logout and "who am I".
 * Login stores userId + role in the HTTP session;
 * the AuthInterceptor reads it on later requests.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Register a new student. Admin accounts are created by the seeder only. */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        String email = body.get("email");
        String password = body.get("password");

        Map<String, Object> out = new HashMap<>();
        if (name == null || email == null || password == null
                || name.isBlank() || email.isBlank() || password.isBlank()) {
            out.put("error", "Name, email and password are required");
            return ResponseEntity.badRequest().body(out);
        }
        if (userRepository.existsByEmail(email)) {
            out.put("error", "Email already registered");
            return ResponseEntity.badRequest().body(out);
        }

        User user = new User(name, email, passwordEncoder.encode(password), "STUDENT");
        userRepository.save(user);

        out.put("message", "Registered successfully. Please login.");
        return ResponseEntity.ok(out);
    }

    /** Login: checks the BCrypt hash, then stores the user in the session. */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body,
                                                     HttpSession session) {
        String email = body.get("email");
        String password = body.get("password");

        Map<String, Object> out = new HashMap<>();
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            out.put("error", "Invalid email or password");
            return ResponseEntity.status(401).body(out);
        }

        session.setAttribute("userId", user.getId());
        session.setAttribute("role", user.getRole());

        out.put("message", "Login successful");
        out.put("name", user.getName());
        out.put("email", user.getEmail());
        out.put("role", user.getRole());
        return ResponseEntity.ok(out);
    }

    /** Logout: destroys the session. */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpSession session) {
        session.invalidate();
        Map<String, Object> out = new HashMap<>();
        out.put("message", "Logged out");
        return ResponseEntity.ok(out);
    }

    /** Who is logged in right now (used by the pages to show name/role). */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        Map<String, Object> out = new HashMap<>();
        if (userId == null) {
            out.put("error", "Not logged in");
            return ResponseEntity.status(401).body(out);
        }
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            out.put("error", "User not found");
            return ResponseEntity.status(401).body(out);
        }
        out.put("name", user.getName());
        out.put("email", user.getEmail());
        out.put("role", user.getRole());
        out.put("resumeFileName", user.getResumeFileName());
        return ResponseEntity.ok(out);
    }
}
