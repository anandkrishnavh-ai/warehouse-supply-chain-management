
        package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.entity.User;
import com.warehouse.warehouse_management.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(
            @RequestBody Map<String, String> data) {

        String fullName = value(data, "fullName");
        String username = value(data, "username");
        String email = value(data, "email");
        String phone = value(data, "phone");
        String password = value(data, "password");
        String role = "Administrator";

        if (fullName.isBlank() || username.isBlank()
                || email.isBlank() || password.length() < 6) {
            return response(HttpStatus.BAD_REQUEST,
                    "Please provide all required fields and a password of at least 6 characters.");
        }

        if (username.length() > 50 || fullName.length() > 100
                || email.length() > 100 || phone.length() > 15) {
            return response(HttpStatus.BAD_REQUEST,
                    "One or more fields exceed the allowed length.");
        }

        if (userRepository.existsByUsername(username)) {
            return response(HttpStatus.CONFLICT,
                    "That username already exists.");
        }

        if (userRepository.existsByEmail(email)) {
            return response(HttpStatus.CONFLICT,
                    "That email address is already registered.");
        }



        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setEmail(email);
        user.setPhone(phone.isBlank() ? null : phone);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setStatus("Active");

        userRepository.save(user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Account created successfully."));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @RequestBody Map<String, String> data) {

        String username = value(data, "username");
        String password = value(data, "password");

        User user = userRepository.findByUsername(username).orElse(null);

        if (user == null || !"Active".equalsIgnoreCase(user.getStatus())) {
            return response(HttpStatus.UNAUTHORIZED,
                    "Invalid username or password.");
        }

        String storedPassword = user.getPassword();
        boolean matches = storedPassword != null
                && (storedPassword.startsWith("$2a$")
                || storedPassword.startsWith("$2b$")
                || storedPassword.startsWith("$2y$"))
                ? passwordEncoder.matches(password, storedPassword)
                : password.equals(storedPassword);

        if (!matches) {
            return response(HttpStatus.UNAUTHORIZED,
                    "Invalid username or password.");
        }

        if (storedPassword == null
                || !(storedPassword.startsWith("$2a$")
                || storedPassword.startsWith("$2b$")
                || storedPassword.startsWith("$2y$"))) {
            user.setPassword(passwordEncoder.encode(password));
            userRepository.save(user);
        }

        return ResponseEntity.ok(Map.of(
                "message", "Login successful.",
                "username", user.getUsername(),
                "fullName", user.getFullName(),
                "role", user.getRole()
        ));
    }

    private String value(Map<String, String> data, String key) {
        String value = data.get(key);
        return value == null ? "" : value.trim();
    }

    private ResponseEntity<Map<String, String>> response(
            HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(Map.of("message", message));
    }
}

