package com.swa.user_domain_core.entity;

import com.swa.user_domain_core.value_object.*;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class User extends AggregateRoot<UserId> implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String username;
    private String password;
    private UserStatus status;

    public void initializeUser(String username, String password) {
        setId(UserId.generate());
        this.username = username;
        this.password = password;
        this.status = UserStatus.ACTIVE;
    }

    public void deactivate() {
        this.status = UserStatus.INACTIVE;
    }

    public void activate() {
        this.status = UserStatus.ACTIVE;
    }
}