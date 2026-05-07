package com.swa.user_application_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginCommand {
    @NotBlank
    private String userName;
    @NotBlank
    private String password;
}
