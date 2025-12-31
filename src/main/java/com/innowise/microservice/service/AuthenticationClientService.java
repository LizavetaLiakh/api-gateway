package com.innowise.microservice.service;

import com.innowise.microservice.dto.AuthenticationUserRequestDto;
import com.innowise.microservice.exception.RollbackException;
import com.innowise.microservice.exception.UserCreationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import org.springframework.core.ParameterizedTypeReference;

import java.util.Map;

/**
 * Client that interacts with Authentication Service.
 * Used in API Gateway for creating and deleting Authentication users.
 */
@Service
public class AuthenticationClientService {

    private final WebClient webClient;

    public AuthenticationClientService(@Value("${AUTH_SERVICE_URL}") String authServiceUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(authServiceUrl)
                .build();
    }

    /**
     * Creating a user via Authentication Service.
     */
    public Mono<Void> createAuthUser(AuthenticationUserRequestDto requestDto) {
        return webClient.post()
                .uri("/authentication/register")
                .bodyValue(requestDto)
                .retrieve()
                .toBodilessEntity()
                .then()
                .onErrorMap(WebClientResponseException.class,
                        ex -> new UserCreationException(ex.getMessage()));
    }

    /**
     * Deletes a user by ID via Authentication Service.
     *
     * @param id User's ID.
     */
    public Mono<Void> deleteAuthUser(Long id) {
        return webClient.delete()
                .uri("/admin/users/delete/{id}", id)
                .retrieve()
                .toBodilessEntity()
                .then()
                .onErrorMap(WebClientResponseException.class,
                        ex -> new RollbackException(ex.getMessage()));
    }

    /**
     * Deletes a user by username via Authentication Service.
     *
     * @param username User's username.
     */
    public Mono<Void> deleteAuthUserByUsername(String username) {
        return webClient.delete()
                .uri("/internal/delete/username/{username}", username)
                .retrieve()
                .toBodilessEntity()
                .then()
                .onErrorMap(WebClientResponseException.class,
                        ex -> new RollbackException(ex.getMessage()));
    }

    /**
     * Authenticates a user via Authentication Service.
     *
     * @param requestDto User's login credentials (email + password)
     * @return Mono with tokens map if successful
     */
    public Mono<Map<String, String>> authenticateUser(AuthenticationUserRequestDto requestDto) {
        return webClient.post()
                .uri("/authentication/login")
                .bodyValue(requestDto)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, String>>() {})
                .onErrorMap(WebClientResponseException.class,
                        ex -> new RuntimeException("Authentication failed: " + ex.getMessage(), ex));
    }
}