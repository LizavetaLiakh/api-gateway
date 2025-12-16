package com.innowise.microservice.service;

import com.innowise.microservice.dto.*;
import com.innowise.microservice.exception.FailedRegistrationException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service class for managing registration process.
 */
@Service
public class RegistrationService {

    private static final Logger log = LoggerFactory.getLogger(RegistrationService.class);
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
     * @param requestDto Combined registration DTO.
     * @return Mono signaling completion or error.
     */
    public Mono<Void> registerUser(RegistrationRequestDto requestDto) {
        AuthenticationUserRequestDto authUserDto = new AuthenticationUserRequestDto(
                requestDto.getEmail(),
                requestDto.getPassword(),
                requestDto.getRole()
        );

        log.info("Starting registration for user: {}", requestDto.getEmail());

        return authenticationClientService.createAuthUser(authUserDto)
                .doOnSuccess(unused -> log.info("Auth user created: {}", requestDto.getEmail()))
                .then(userClientService.createUserInternal(requestDto.getUserInfo())
                                .doOnSuccess(unused -> log.info("User profile created: {}",
                                        requestDto.getEmail()))
                                .then())
                .onErrorResume(ex -> {
                    log.error("Error during registration for {}: {}", requestDto.getEmail(), ex.getMessage(), ex);
                    return authenticationClientService.deleteAuthUserByUsername(requestDto.getEmail())
                            .doOnSuccess(unused -> log.info("Rollback successful for auth user {}",
                                    requestDto.getEmail()))
                            .onErrorResume(rollbackEx -> {
                                log.error("Rollback failed for auth user {}: {}", requestDto.getEmail(),
                                        rollbackEx.getMessage(), rollbackEx);
                                return Mono.empty();
                            })
                            .then(Mono.error(new FailedRegistrationException("Registration failed: " +
                                    ex.getMessage())));
                });
    }
}
