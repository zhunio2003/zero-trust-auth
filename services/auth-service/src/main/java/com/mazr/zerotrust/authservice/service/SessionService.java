package com.mazr.zerotrust.authservice.service;

import com.mazr.zerotrust.authservice.event.EventPublisher;
import com.mazr.zerotrust.authservice.exception.InvalidTokenException;
import com.mazr.zerotrust.authservice.model.dto.MfaVerifyResponse;
import com.mazr.zerotrust.authservice.model.dto.RefreshRequest;
import com.mazr.zerotrust.authservice.model.entity.User;
import com.mazr.zerotrust.authservice.model.event.AuthEvent;
import com.mazr.zerotrust.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class SessionService {

    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final EventPublisher eventPublisher;

    public MfaVerifyResponse refresh(RefreshRequest refreshRequest, String ip, String userAgent) {

        RefreshSession session = refreshTokenService.consume(refreshRequest.refreshToken());

        User user = userRepository.findById(session.userId())
            .orElseThrow(InvalidTokenException::new);

        String accessToken = jwtService.generateToken(user);
        String newRefreshToken = refreshTokenService.generateRefreshToken(user.getId(), session.familyId());

        eventPublisher.publish(AuthEvent.builder()
            .userId(user.getId())
            .ip(ip)
            .userAgent(userAgent)
            .result("REFRESH_SUCCESS")
            .build()
        );

        return MfaVerifyResponse.builder()
            .message("Refresh Success")
            .accessToken(accessToken)
                .refreshToken(newRefreshToken)
            .build();

    }

}
