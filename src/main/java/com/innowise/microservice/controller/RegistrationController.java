package com.innowise.microservice.controller;

import com.innowise.microservice.dto.Role;
import com.innowise.microservice.dto.UserRequestDto;
import com.innowise.microservice.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/registration")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    /**
     * Registers a new user.
     *
     * @param username User's username.
     * @param password User's password.
     * @param role User's role inside the application.
     * @param userRequestDto User's information.
     * @return Message about success or fail.
     */
    public ResponseEntity<String> registerUser(@RequestParam String username, @RequestParam String password,
                                               @RequestParam(defaultValue = "USER") Role role,
                                               @RequestBody UserRequestDto userRequestDto) {
        try {
            registrationService.registerUser(username, password, role, userRequestDto);
            return ResponseEntity.status(HttpStatus.CREATED).body("Registration success");
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Registration failed");
        }
    }
}
