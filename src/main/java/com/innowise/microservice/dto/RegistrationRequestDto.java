package com.innowise.microservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Data Transfer Object for creating or updating am authentication profile in REST API requests.
 */
@Data
@AllArgsConstructor
public class RegistrationRequestDto {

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

    /**
     * Role of the user. Can be administrator or simple user.
     */
    @NotNull
    private Role role;

    @Valid
    private UserRequestDto userInfo;
}
