package io.knowledge_copilot.controller;

import io.knowledge_copilot.data.dto.request.AuthenticateUserRequestDto;
import io.knowledge_copilot.data.dto.request.LogoutUserRequestDto;
import io.knowledge_copilot.data.dto.request.RefreshUserRequestDto;
import io.knowledge_copilot.data.dto.response.ApiResponseDto;
import io.knowledge_copilot.data.dto.response.AuthenticationResponseDto;
import io.knowledge_copilot.data.dto.response.RefreshResponseDto;
import io.knowledge_copilot.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
public class SessionsController {
    private final SessionService sessionService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponseDto<AuthenticationResponseDto>>
    authenticate(@RequestBody AuthenticateUserRequestDto request) {
        return new ResponseEntity<>(ApiResponseDto.build(sessionService.authenticate(request)), HttpStatus.CREATED);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponseDto<RefreshResponseDto>>
    refresh(@RequestBody RefreshUserRequestDto request) {
        return new ResponseEntity<>(ApiResponseDto.build(sessionService.refresh(request)), HttpStatus.CREATED);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponseDto<Void>>
    logout(@RequestBody LogoutUserRequestDto request) {
        sessionService.logout(request);
        return new ResponseEntity<>(ApiResponseDto.empty(), HttpStatus.NO_CONTENT);
    }
}
