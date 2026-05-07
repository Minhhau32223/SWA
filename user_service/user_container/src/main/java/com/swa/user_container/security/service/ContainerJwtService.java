package com.swa.user_container.security.service;

import com.swa.user_container.config.JwtConfig;
import com.swa.user_container.security.util.JwtUtil;
import com.swa.user_application_service.ports.output.container.JwtPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ContainerJwtService implements JwtPort {

    private final JwtConfig jwtConfig;

    @Override
    public String generateToken(UUID userId) {
        return JwtUtil.generateToken(userId, jwtConfig.getPrivateKey(), jwtConfig.getTokenExpirationMs());

    }

    @Override
    public String getSubjectFromToken(String token) {
        return JwtUtil.getClaims(token, jwtConfig.getPrivateKey()).getSubject();
    }

    public String getPrivateKey() {
        return jwtConfig.getPrivateKey();
    }
}

