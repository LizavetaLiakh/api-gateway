package com.innowise.microservice.service;

import com.innowise.microservice.dto.AuthenticationUserRequestDto;
import com.innowise.microservice.exception.RollbackException;
import com.innowise.microservice.exception.UserCreationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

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
    public void createAuthUser(AuthenticationUserRequestDto requestDto) {
        try {
            webClient.post()
                    .uri("/authentication/register")
                    .bodyValue(requestDto)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException ex) {
            throw new UserCreationException(ex.getMessage());
        }
    }

    /**
     * Deletes a user by ID via Authentication Service.
     *
     * @param id User's ID.
     */
    public void deleteAuthUser(Long id) {
        try {
            webClient.delete()
                    .uri("/admin/users/delete/{id}", id)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException ex) {
            throw new RollbackException(ex.getMessage());
        }
    }

    /**
     * Deletes a user by username via Authentication Service.
     *
     * @param username User's username.
     */
    public void deleteAuthUserByUsername(String username) {
        try {
            webClient.delete()
                    .uri("/admin/users/delete/username/{username}", username)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
        } catch (WebClientResponseException ex) {
            throw new RollbackException(ex.getMessage());
        }
    }
}