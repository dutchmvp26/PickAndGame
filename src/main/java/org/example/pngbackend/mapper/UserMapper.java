package org.example.pngbackend.mapper;

import org.example.pngbackend.domain.UserDomain;
import org.example.pngbackend.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserDomain domain) {
        User entity = new User();
        entity.setId(domain.getId());
        entity.setUsername(domain.getUsername());
        entity.setPasswordHash(domain.getPasswordHash());
        entity.setCreatedAt(domain.getCreatedAt());
        return entity;
    }

    public UserDomain toDomain(User entity) {
        return new UserDomain(entity.getId(), entity.getUsername(),
                entity.getPasswordHash(), entity.getCreatedAt());
    }
}