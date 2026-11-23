package org.example.pngbackend.repository;

import org.example.pngbackend.domain.UserDomain;

import java.util.Optional;

public interface UserRepository {
    UserDomain save(UserDomain user);
    Optional<UserDomain> findByUsername(String username);
    boolean existsByUsername(String username);
}