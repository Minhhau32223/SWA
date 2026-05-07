package com.swa.user_container.rest;

import com.swa.user_application_service.dto.request.LoginCommand;
import com.swa.user_application_service.ports.input.service.UserApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserApplicationService userApplicationService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginCommand loginCommand) {
        String token = userApplicationService.login(loginCommand);
        return ResponseEntity.ok(Map.of("accessToken", token));
    }
}
