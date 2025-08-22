package com.skillspark.backend.controller;

import com.skillspark.backend.dto.UserRegistrationDto;
import com.skillspark.backend.model.User;
import com.skillspark.backend.security.JwtUtil;
import com.skillspark.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allows requests from your frontend
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/signup")
    public ResponseEntity<String> signup(@RequestBody UserRegistrationDto dto) {
        if (userService.existsByEmail(dto.getEmail())) {
            return ResponseEntity.badRequest().body("Email already registered!");
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            return ResponseEntity.badRequest().body("Passwords do not match!");
        }

        if (!dto.getPhone().matches("^[6-9]\\d{9}$")) {
            return ResponseEntity.badRequest().body("Invalid phone number!");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setPassword(dto.getPassword());
        user.setMembership("free"); // Default membership upon signup

        if (userService.registerUser(user) != null) {
            return ResponseEntity.ok("Signup successful!");
        }
        return ResponseEntity.badRequest().body("Signup failed!");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User reqUser) {
        User user = userService.loginUser(reqUser.getEmail(), reqUser.getPassword());
        if (user != null) {
            String token = jwtUtil.generateToken(user.getEmail());
            return ResponseEntity.ok(Map.of("token", token));
        }
        return ResponseEntity.status(401).body("Invalid email or password!");
    }

    @PostMapping("/membership")
    public ResponseEntity<String> updateMembership(@RequestParam String membership, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        String userEmail = authentication.getName();
        User user = userService.findByEmail(userEmail);
        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        if (!membership.equalsIgnoreCase("free") &&
                !membership.equalsIgnoreCase("pro") &&
                !membership.equalsIgnoreCase("premium")) {
            return ResponseEntity.badRequest().body("Invalid membership type");
        }

        user.setMembership(membership.toLowerCase());
        userService.registerUser(user);
        return ResponseEntity.ok("Membership updated to " + membership);
    }

    @GetMapping("/profile")
    public ResponseEntity<User> getProfile(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        String userEmail = authentication.getName();
        User user = userService.findByEmail(userEmail);
        if (user == null) {
            return ResponseEntity.status(404).build();
        }

        return ResponseEntity.ok(user);
    }
}
