package com.innowise.microservice.controller;

import com.innowise.microservice.dto.RegistrationRequestDto;
import com.innowise.microservice.dto.Role;
import com.innowise.microservice.dto.UserRequestDto;
import com.innowise.microservice.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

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
     * @param requestDto User's profile information.
     * @return Message about success or fail.
     */
    @PostMapping
    public Mono<ResponseEntity<String>> registerUser(@Valid @RequestBody RegistrationRequestDto requestDto) {
        return registrationService.registerUser(requestDto)
                .thenReturn(ResponseEntity.status(HttpStatus.CREATED).body("Registration success"))
                .onErrorResume(ex -> Mono.just(
                        ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body("Registration failed: " + ex.getMessage())
                ));
    }
}
