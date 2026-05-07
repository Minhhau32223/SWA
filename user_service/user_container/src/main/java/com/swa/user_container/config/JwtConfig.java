package com.swa.user_container.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
public class JwtConfig {
    @Value("${jwt.privateKey}")
    private String privateKey;

    @Value("${jwt.tokenExpirationMs}")
    private long tokenExpirationMs;
}
