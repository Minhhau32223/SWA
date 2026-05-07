package com.swa.user_dataaccess.adapter;

import com.swa.user_application_service.ports.output.repository.UserRepository;
import com.swa.user_dataaccess.mapper.UserDataAccessMapper;
import com.swa.user_dataaccess.repository.UserJpaRepository;
import com.swa.user_domain_core.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserJpaRepository userJpaRepository;
    private final UserDataAccessMapper userDataAccessMapper;

    @Override
    public Optional<User> findById(UUID userId) {
        return userJpaRepository.findById(userId)
                .map(userDataAccessMapper::userEntityToUser);
    }

    @Override
    public Optional<User> findByUserName(String username) {
        return userJpaRepository.findByUsername(username)
                .map(userDataAccessMapper::userEntityToUser);
    }
}