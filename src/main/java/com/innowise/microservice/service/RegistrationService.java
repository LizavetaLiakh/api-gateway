package com.innowise.microservice.service;

import com.innowise.microservice.dto.AuthenticationUserRequestDto;
import com.innowise.microservice.dto.Role;
import com.innowise.microservice.dto.UserRequestDto;
import com.innowise.microservice.dto.UserResponseDto;
import com.innowise.microservice.exception.FailedRegistrationException;
import org.springframework.stereotype.Service;

/**
 * Service class for managing registration process.
 */
@Service
public class RegistrationService {

    private final UserClientService userClientService;
    private final AuthenticationClientService authenticationClientService;

    public RegistrationService(UserClientService userClientService,
                               AuthenticationClientService authenticationClientService) {
        this.userClientService = userClientService;
        this.authenticationClientService = authenticationClientService;
    }

    /**
     * Registers a user.
     *
     * @param username User's username.
     * @param password User's password.
     * @param role User's role inside an application.
     * @param userRequestDto User's information in a request format.
     */
    public void registerUser(String username, String password, Role role, UserRequestDto userRequestDto) {
        try {
            AuthenticationUserRequestDto authUserDto = new AuthenticationUserRequestDto(username, password, role);
            authenticationClientService.createAuthUser(authUserDto);
        } catch (Exception ex) {
            throw new FailedRegistrationException(ex.getMessage());
        }

        try {
            userClientService.createUser(userRequestDto);
        } catch (Exception ex) {
            try {
                authenticationClientService.deleteAuthUserByUsername(username);
            } catch (Exception exAuth) {
                throw new RuntimeException("Error occurred while deleting user profile", exAuth);
            }
            throw new FailedRegistrationException(ex.getMessage());
        }
    }
}
