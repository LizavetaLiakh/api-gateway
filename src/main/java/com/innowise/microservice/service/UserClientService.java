package com.innowise.microservice.service;

import com.innowise.microservice.dto.UserRequestDto;
import com.innowise.microservice.dto.UserResponseDto;
import com.innowise.microservice.exception.UserCreationException;
import com.innowise.microservice.exception.UserDeletingException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

/**
 * Client that interacts with User Service.
 * Used in API Gateway for creating and deleting Users.
 */
@Service
public class UserClientService {

    private final WebClient webClient;

    public UserClientService(@Value("${USER_SERVICE_URL}") String userServiceUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(userServiceUrl)
                .build();
    }

    /**
     * Creates a user via User Service.
     *
     * @param userDto User's information in a request format.
     * @return Created user.
     */
    public Mono<UserResponseDto> createUserInternal(UserRequestDto userDto) {
        return webClient.post()
                .uri("/users/internal/add")
                .bodyValue(userDto)
                .retrieve()
                .bodyToMono(UserResponseDto.class)
                .onErrorMap(WebClientResponseException.class,
                        ex ->
                                new UserCreationException("Error occurred while creating a user: " + ex.getMessage()));
    }


    /**
     * Deletes a user via User Service.
     *
     * @param id User's id.
     */
    public Mono<Void> deleteUser(long id) {
        return webClient.delete()
                .uri("/users/internal/delete/{id}", id)
                .retrieve()
                .toBodilessEntity()
                .then()
                .onErrorMap(WebClientResponseException.class,
                        ex -> new UserDeletingException(ex.getMessage()));
    }
}
