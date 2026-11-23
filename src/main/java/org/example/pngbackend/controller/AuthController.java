package org.example.pngbackend.controller;

import jakarta.validation.Valid;
import org.example.pngbackend.domain.UserDomain;
import org.example.pngbackend.dto.AuthResponse;
import org.example.pngbackend.dto.LoginRequest;
import org.example.pngbackend.dto.RegisterRequest;
import org.example.pngbackend.dto.UserResponse;
import org.example.pngbackend.service.AuthService;
import org.example.pngbackend.service.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthController(AuthService authService,
                          JwtService jwtService,
                          AuthenticationManager authenticationManager) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserDomain user = authService.register(request.username(), request.password());
        return ResponseEntity.status(HttpStatus.CREATED).body(new UserResponse(user.getUsername()));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        String username = request.username().trim().toLowerCase();

        // throws BadCredentialsException if the password is wrong
        authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(username, request.password()));

        return new AuthResponse(jwtService.generateToken(username), username);
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return new UserResponse(authentication.getName());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, String>> handleBadCredentials() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Invalid username or password."));
    }
}