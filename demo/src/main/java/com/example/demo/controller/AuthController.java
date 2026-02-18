package com.example.demo.controller;

import com.example.demo.securityevent.SecurityEventService;
import org.springframework.security.core.Authentication;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtUtil;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

@RestController

@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final SecurityEventService securityEventService;

    public AuthController(UserRepository userRepository,PasswordEncoder passwordEncoder,AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          SecurityEventService securityEventService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.securityEventService = securityEventService;
    }
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("ROLE_USER")
                .build();

        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully");
    }
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        String ip = httpRequest.getRemoteAddr();
        String username = request.getUsername();

        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            username, request.getPassword())
            );

            if (auth.isAuthenticated()) {

                var threat = securityEventService.record(
                        username,
                        "LOGIN_SUCCESS",
                        ip
                );

                if (threat.block) {
                    return ResponseEntity
                            .status(403)
                            .body("Blocked: " + threat.reason);
                }
                String token = jwtUtil.generateToken(username);
                return ResponseEntity.ok(new JwtResponse(token));
            }
        } catch (Exception e) {
            securityEventService.record(
                    username,
                    "LOGIN_FAIL",
                    ip
            );
            return ResponseEntity
                    .status(401)
                    .body("Invalid credentials");
        }
        return ResponseEntity.status(401).body("Invalid credentials");

    }

    @Data
    static class RegisterRequest {
        private String username;
        private String password;
    }

    @Data
    static class LoginRequest {
        private String username;
        private String password;
    }

    @Data
    static class JwtResponse {
        private final String token;
    }
}
