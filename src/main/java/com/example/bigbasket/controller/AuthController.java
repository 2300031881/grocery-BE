package com.example.bigbasket.controller;

import com.example.bigbasket.model.User;
import com.example.bigbasket.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth/")
@CrossOrigin
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

        if (userRepository.findByEmail(request.email).isPresent()) {
            return ResponseEntity.badRequest().body("Email already in use");
        }

        User user = new User();
        user.setName(request.name);
        user.setEmail(request.email);
        user.setPassword(request.password); // TODO: hash in real app
        user.setRole("customer");
        user.setCreatedAt(LocalDateTime.now());

        user = userRepository.save(user);

        return ResponseEntity.ok(UserResponse.from(user));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        return userRepository.findByEmail(request.email)
                .filter(u -> u.getPassword().equals(request.password))
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(UserResponse.from(u)))
                .orElse(ResponseEntity.status(401).body("Invalid credentials"));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok().build();
    }

    // DTOs (no Lombok)
    public static class RegisterRequest {
        public String name;
        public String email;
        public String password;
    }

    public static class LoginRequest {
        public String email;
        public String password;
    }

    public static class UserResponse {
        public Long id;
        public String name;
        public String email;
        public String role;
        public String token;

        public static UserResponse from(User user) {
            UserResponse dto = new UserResponse();
            dto.id = user.getId();
            dto.name = user.getName();
            dto.email = user.getEmail();
            dto.role = user.getRole();
            dto.token = String.valueOf(user.getId());
            return dto;
        }
    }
}
