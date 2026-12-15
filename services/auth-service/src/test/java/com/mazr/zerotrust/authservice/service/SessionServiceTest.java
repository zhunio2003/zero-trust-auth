package com.mazr.zerotrust.authservice.service;

import com.mazr.zerotrust.authservice.event.EventPublisher;
import com.mazr.zerotrust.authservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class SessionServiceTest {

    @Mock private RefreshTokenService refreshTokenService;
    @Mock private JwtService jwtService;
    @Mock private UserRepository userRepository;
    @Mock private EventPublisher eventPublisher;

    @InjectMocks
    private SessionService sessionService;

    @Test
    void refreshSuccessReturnsNewTokens() {

    }
}
