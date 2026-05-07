package com.swa.user_application_service.ports.output.container;

import java.util.UUID;

public interface JwtPort {
    String generateToken(UUID userId);
    String getSubjectFromToken(String token);
}

