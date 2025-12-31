package com.innowise.microservice.controller;

import com.innowise.microservice.dto.AuthenticationUserRequestDto;
import com.innowise.microservice.dto.LoginUserRequestDto;
import com.innowise.microservice.dto.Role;
import com.innowise.microservice.service.AuthenticationClientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/authentication")
public class AuthenticationController {

    private final AuthenticationClientService authenticationClientService;

    public AuthenticationController(AuthenticationClientService authenticationClientService) {
        this.authenticationClientService = authenticationClientService;
    }

    @PostMapping("/login")
    public Mono<ResponseEntity<Map<String, String>>> login(@RequestBody LoginUserRequestDto requestDto) {
        AuthenticationUserRequestDto userInfo = new AuthenticationUserRequestDto(requestDto.getEmail(),
                requestDto.getPassword(), Role.USER);
        return authenticationClientService.authenticateUser(userInfo)
                .map(tokens -> ResponseEntity.ok(tokens))
                .onErrorResume(ex -> Mono.just(
                        ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(Map.of("error", "Authentication failed"))
                ));
    }
}