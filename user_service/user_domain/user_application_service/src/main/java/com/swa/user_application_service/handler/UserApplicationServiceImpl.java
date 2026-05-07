package com.swa.user_application_service.handler;

import com.swa.user_application_service.dto.request.LoginCommand;
import com.swa.user_application_service.dto.response.UserDto;
import com.swa.user_application_service.mapper.UserDtoMapper;
import com.swa.user_application_service.ports.input.service.UserApplicationService;
import com.swa.user_application_service.ports.output.container.PasswordEncoderPort;
import com.swa.user_application_service.ports.output.repository.UserRepository;
import com.swa.user_domain_core.entity.User;
import com.swa.user_domain_core.value_object.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserApplicationServiceImpl implements UserApplicationService {
    private final UserRepository userRepository;
    private final UserDtoMapper userDtoMapper;
    private final PasswordEncoderPort passwordEncoderPort;
    private final JwtHandler jwtHandler;
    @Override
    @Cacheable(value = "users", key = "#userId")
    public UserDto loadUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        return userDtoMapper.toDto(user);
    }

    @Override
    public String login(LoginCommand loginCommand) {
        User user = userRepository.findByUserName(loginCommand.getUserName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        if(user.getStatus() == UserStatus.INACTIVE){
            throw new RuntimeException("Tài khoản không còn hoạt động nữa");
        }

        if (!passwordEncoderPort.matches(loginCommand.getPassword(), user.getPassword())) {
            throw new RuntimeException("Tên tài khoản hoặc mật khẩu không đúng");
        }
        return jwtHandler.createTokenForUser(user);
    }

}
