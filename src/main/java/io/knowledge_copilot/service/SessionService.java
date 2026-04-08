package io.knowledge_copilot.service;

import io.knowledge_copilot.data.dto.request.AuthenticateUserRequestDto;
import io.knowledge_copilot.data.dto.request.LogoutUserRequestDto;
import io.knowledge_copilot.data.dto.request.RefreshUserRequestDto;
import io.knowledge_copilot.data.dto.response.AuthenticationResponseDto;
import io.knowledge_copilot.data.dto.response.CreateTokenResponseDto;
import io.knowledge_copilot.data.dto.response.RefreshResponseDto;
import io.knowledge_copilot.data.mapper.SessionMapper;
import io.knowledge_copilot.service.security.TokenService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Validated
@Service
@RequiredArgsConstructor
public class SessionService {
    private final AuthenticationManager authenticationManager;
    private final SessionMapper sessionMapper;
    private final TokenService tokenService;

    public AuthenticationResponseDto authenticate(@Valid @NotNull AuthenticateUserRequestDto request) {
        Authentication authentication = authenticationManager.authenticate(
                sessionMapper.toUsernamePasswordAuthenticationToken(request));
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        CreateTokenResponseDto createTokenResponseDto = tokenService.login(userDetails);
        return new AuthenticationResponseDto(
                createTokenResponseDto.accessToken(),
                createTokenResponseDto.refreshToken());
    }

    public RefreshResponseDto refresh(@Valid @NotNull RefreshUserRequestDto request) {
        CreateTokenResponseDto createTokenResponseDto = tokenService.refresh(request.refreshToken());
        return new RefreshResponseDto(createTokenResponseDto.accessToken(), createTokenResponseDto.refreshToken());
    }

    public void logout(@Valid @NotNull LogoutUserRequestDto request) {
        tokenService.logout(request.accessToken(), request.refreshToken());
    }
}
