package com.innowise.microservice.service;

import com.innowise.microservice.dto.UserRequestDto;
import com.innowise.microservice.dto.UserResponseDto;
import com.innowise.microservice.exception.UserCreationException;
import com.innowise.microservice.exception.UserDeletingException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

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
     * @param userRequestDto User's information in a request format.
     * @return Created user.
     */
    public UserResponseDto createUser(UserRequestDto userRequestDto) {
        try {
            return webClient.post()
                    .uri("/users/add")
                    .bodyValue(userRequestDto)
                    .retrieve()
                    .bodyToMono(UserResponseDto.class)
                    .block();
        } catch (WebClientResponseException ex) {
            throw new UserCreationException(ex.getMessage());
        }
    }

    /**
     * Deletes a user via User Service.
     *
     * @param id User's id.
     */
    public void deleteUser(long id) {
        try {
            webClient.delete()
                    .uri("/users/delete/{id}", id)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
        } catch (WebClientResponseException ex) {
            throw new UserDeletingException(ex.getMessage());
        }
    }
}
