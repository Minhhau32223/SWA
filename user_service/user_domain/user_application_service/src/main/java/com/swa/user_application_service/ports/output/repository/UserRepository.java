package com.swa.user_application_service.ports.output.repository;

import com.swa.user_domain_core.entity.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    Optional<User> findById(UUID userId);

    Optional<User> findByUserName(String username);
}
