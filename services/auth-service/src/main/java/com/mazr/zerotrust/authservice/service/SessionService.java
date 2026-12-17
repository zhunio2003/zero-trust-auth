package com.mazr.zerotrust.authservice.service;

import com.mazr.zerotrust.authservice.event.EventPublisher;
import com.mazr.zerotrust.authservice.exception.InvalidTokenException;
import com.mazr.zerotrust.authservice.exception.TokenReuseException;
import com.mazr.zerotrust.authservice.model.dto.MfaVerifyResponse;
import com.mazr.zerotrust.authservice.model.dto.RefreshRequest;
import com.mazr.zerotrust.authservice.model.entity.User;
import com.mazr.zerotrust.authservice.model.event.AuthEvent;
import com.mazr.zerotrust.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class SessionService {

    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final EventPublisher eventPublisher;

    public MfaVerifyResponse refresh(RefreshRequest refreshRequest, String ip, String userAgent) {

        RefreshSession session;

        try {
            session = refreshTokenService.consume(refreshRequest.refreshToken());
        } catch (TokenReuseException e) {
            publishEvent(null, ip, userAgent, "TOKEN_REUSE_DETECTED");
            throw e;
        } catch (InvalidTokenException e) {
            publishEvent(null, ip, userAgent, "REFRESH_FAILED");
            throw e;
        }

        User user = userRepository.findById(session.userId())
            .orElseThrow(InvalidTokenException::new);

        String accessToken = jwtService.generateToken(user);
        String newRefreshToken = refreshTokenService.generateRefreshToken(user.getId(), session.familyId());

        publishEvent(user.getId(), ip, userAgent, "REFRESH_SUCCESS");

        return MfaVerifyResponse.builder()
            .message("Refresh Success")
            .accessToken(accessToken)
                .refreshToken(newRefreshToken)
            .build();

    }

    private void publishEvent(UUID userId, String ip, String userAgent, String result) {
        eventPublisher.publish(
            AuthEvent.builder()
                .userId(userId)
                .ip(ip)
                .userAgent(userAgent)
                .result(result)
                .build()
        );
    }

}
