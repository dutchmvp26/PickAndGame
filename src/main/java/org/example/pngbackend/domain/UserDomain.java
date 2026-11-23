package org.example.pngbackend.domain;

import java.time.LocalDateTime;

public class UserDomain {

    private final Long id;
    private final String username;
    private final String passwordHash;
    private final LocalDateTime createdAt;

    public UserDomain(Long id, String username, String passwordHash, LocalDateTime createdAt) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash is required.");
        }
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }

    public static UserDomain register(String username, String passwordHash) {
        return new UserDomain(null, username, passwordHash, LocalDateTime.now());
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}