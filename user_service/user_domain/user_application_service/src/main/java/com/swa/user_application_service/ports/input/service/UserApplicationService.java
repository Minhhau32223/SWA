package com.swa.user_application_service.ports.input.service;

import com.swa.user_application_service.dto.request.LoginCommand;
import com.swa.user_application_service.dto.response.UserDto;

import java.util.UUID;

public interface UserApplicationService {
    UserDto loadUserById(UUID userId);
    String login(LoginCommand loginCommand);
}
