package com.innowise.microservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Data Transfer Object to register a new user in REST API requests.
 */
@Data
@AllArgsConstructor
public class LoginUserRequestDto {

    /**
     * Email of the user.
     */
    @NotBlank
    @Email
    private String email;

    /**
     * Password of the user.
     */
    @NotBlank
    private String password;
}
