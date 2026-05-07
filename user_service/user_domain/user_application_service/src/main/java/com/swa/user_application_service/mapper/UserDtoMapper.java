package com.swa.user_application_service.mapper;

import com.swa.user_application_service.dto.response.UserDto;
import com.swa.user_domain_core.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserDtoMapper {

    public UserDto toDto(User user) {
        if (user == null) return null;

        return UserDto.builder()
                .id(user.getId() != null ? user.getId().getValue() : null)
                .username(user.getUsername())
                .status(user.getStatus() != null ? user.getStatus() : null)
                .build();
    }

}