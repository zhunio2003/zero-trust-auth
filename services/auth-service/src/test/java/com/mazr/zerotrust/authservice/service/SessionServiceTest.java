package com.mazr.zerotrust.authservice.service;

import com.mazr.zerotrust.authservice.event.EventPublisher;
import com.mazr.zerotrust.authservice.exception.InvalidTokenException;
import com.mazr.zerotrust.authservice.model.dto.MfaVerifyResponse;
import com.mazr.zerotrust.authservice.model.dto.RefreshRequest;
import com.mazr.zerotrust.authservice.model.entity.User;
import com.mazr.zerotrust.authservice.model.event.AuthEvent;
import com.mazr.zerotrust.authservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock private RefreshTokenService refreshTokenService;
    @Mock private JwtService jwtService;
    @Mock private UserRepository userRepository;
    @Mock private EventPublisher eventPublisher;

    @InjectMocks
    private SessionService sessionService;

    @Test
    void refreshSuccessReturnsNewTokens() {

        UUID userId = UUID.randomUUID();
        UUID familyId = UUID.randomUUID();
        User user = User.builder().id(userId).build();

        when(refreshTokenService.consume("old-refresh-token")).thenReturn(new RefreshSession(userId, familyId));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("new-access-token");
        when(refreshTokenService.generateRefreshToken(userId, familyId)).thenReturn("new-refresh-token");

        MfaVerifyResponse response = sessionService.refresh(
            new RefreshRequest("old-refresh-token"), "127.0.0.1", "Junit");

        assertEquals("new-access-token", response.accessToken());
        assertEquals("new-refresh-token", response.refreshToken());
        verify(refreshTokenService).generateRefreshToken(userId, familyId);

        ArgumentCaptor<AuthEvent> captor = ArgumentCaptor.forClass(AuthEvent.class);

        verify(eventPublisher).publish(captor.capture());
        assertEquals("REFRESH_SUCCESS", captor.getValue().getResult());

    }

    @Test
    void refreshWithInvalidTokenThrowsException() {

        when(refreshTokenService.consume("old-refresh-token")).thenThrow(new InvalidTokenException());

        assertThrows(InvalidTokenException.class, () ->
            sessionService.refresh(new RefreshRequest("old-refresh-token"), "127.0.0.1", "Junit")
        );
        verify(jwtService, never()).generateToken(any());

        ArgumentCaptor<AuthEvent> captor = ArgumentCaptor.forClass(AuthEvent.class);
        verify(eventPublisher).publish(captor.capture());

        assertEquals("REFRESH_FAILED", captor.getValue().getResult());

    }

    @Test
    void refreshWithReuseTokenThrowsException() {

    }

}
