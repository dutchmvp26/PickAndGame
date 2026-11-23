package org.example.pngbackend.service;

import org.example.pngbackend.domain.UserDomain;
import org.example.pngbackend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDomain register(String username, String rawPassword) {
        String normalized = username.trim().toLowerCase();

        if (userRepository.existsByUsername(normalized)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username is already taken.");
        }

        return userRepository.save(
                UserDomain.register(normalized, passwordEncoder.encode(rawPassword)));
    }
}