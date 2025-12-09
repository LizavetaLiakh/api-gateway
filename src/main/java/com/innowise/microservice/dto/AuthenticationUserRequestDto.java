package com.innowise.microservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Data Transfer Object for creating or updating an authentication user in REST API requests.
 */
@Data
@AllArgsConstructor
public class AuthenticationUserRequestDto {

    /**
     * Username of the user.
     */
    private String username;

    /**
     * Password of the user.
     */
    private String password;

    /**
     * Role of the user. Can be administrator or simple user.
     */
    private Role role;
}
