package io.knowledge_copilot.service.security;

import io.knowledge_copilot.config.security.SecurityTokenProperties;
import io.knowledge_copilot.data.dto.response.CreateTokenResponseDto;
import io.knowledge_copilot.data.entity.RefreshToken;
import io.knowledge_copilot.data.repository.RefreshTokenRepository;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.session.SessionAuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static io.knowledge_copilot.config.security.SecurityConstant.BEARER_PREFIX;
import static io.knowledge_copilot.config.security.SecurityConstant.TOKEN_START;

//todo session logic
@Validated
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {
    private final JwtUtil jwtUtil;
    private final SecurityTokenProperties securityTokenProperties;
    private final RefreshTokenRepository refreshTokenRepository;

    public CreateTokenResponseDto login(@NotNull UserDetails userDetails) {
        String token = jwtUtil.generateToken(userDetails);
        RefreshToken refreshToken = RefreshToken.builder()
                .username(userDetails.getUsername())
                .token(UUID.randomUUID().toString())
                .revoked(Boolean.FALSE)
                .expiresAt(Instant.now().plus(Duration.ofMinutes(securityTokenProperties.getRefreshTokenExpirationMinutes())))
                .build();
        refreshTokenRepository.save(refreshToken);
        return new CreateTokenResponseDto(token, refreshToken.getToken());
    }

    @Transactional
    public CreateTokenResponseDto refresh(@NotEmpty String refreshTokenValue) {
        RefreshToken oldRefreshToken = refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(() -> new BadCredentialsException("Refresh token not found"));
        if (oldRefreshToken.getExpiresAt().isBefore(Instant.now()) || Boolean.TRUE.equals(oldRefreshToken.getRevoked())) {
            throw new BadCredentialsException("Token expired");
        }

        oldRefreshToken.setRevoked(Boolean.TRUE);

        RefreshToken refreshToken = RefreshToken.builder()
                .username(oldRefreshToken.getUsername())
                .token(UUID.randomUUID().toString())
                .revoked(Boolean.FALSE)
                .expiresAt(Instant.now().plus(Duration.ofMinutes(securityTokenProperties.getRefreshTokenExpirationMinutes())))
                .build();
        refreshTokenRepository.save(refreshToken);

        oldRefreshToken.setReplacedBy(refreshToken);
        refreshTokenRepository.save(oldRefreshToken);

        String accessToken = jwtUtil.generateToken(
                new User(refreshToken.getUsername(), null, Collections.emptyList()));
        return new CreateTokenResponseDto(accessToken, refreshToken.getToken());
    }

    public void logout(String accessTokenValue, @NotEmpty String refreshTokenValue) {
        if (StringUtils.hasText(accessTokenValue)) {
            //todo blacklist
        }
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(() -> new BadCredentialsException("Refresh token not found"));
        refreshToken.setRevoked(Boolean.TRUE);
        refreshTokenRepository.save(refreshToken);
    }

    //todo blacklist
    public boolean validate(String token, UserDetails userDetails) {
        try {
            return jwtUtil.isTokenValid(token, userDetails);
        } catch (Exception e) {
            log.error(e.getMessage());
            return false;
        }
    }

    public Optional<String> getValue(String token) {
        if (token == null || !hasValidPrefix(token)) {
            return Optional.empty();
        }
        return Optional.of(token.substring(TOKEN_START));
    }

    private boolean hasValidPrefix(String token) {
        return token.startsWith(BEARER_PREFIX);
    }

    public Optional<String> getUsername(String token) {
        try {
            return Optional.ofNullable(jwtUtil.extractUsername(token));
        } catch (Exception e) {
            log.error(e.getMessage());
            return Optional.empty();
        }
    }
}
