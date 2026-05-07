package com.swa.user_dataaccess.mapper;

import com.swa.user_dataaccess.entity.UserEntity;
import com.swa.user_domain_core.entity.User;
import com.swa.user_domain_core.value_object.UserId;
import org.springframework.stereotype.Component;

@Component
public class UserDataAccessMapper {

    public UserEntity userToUserEntity(User user) {
        if (user == null) return null;

        return UserEntity.builder()
                .id(user.getId() != null ? user.getId().getValue() : null)
                .username(user.getUsername())
                .password(user.getPassword())
                .status(user.getStatus())
                .build();
    }

    public User userEntityToUser(UserEntity entity) {
        if (entity == null) return null;

        User user = User.builder()
                .username(entity.getUsername())
                .password(entity.getPassword())
                .status(entity.getStatus())
                .build();

        if (entity.getId() != null) {
            user.setId(new UserId(entity.getId()));
        }

        return user;
    }
}