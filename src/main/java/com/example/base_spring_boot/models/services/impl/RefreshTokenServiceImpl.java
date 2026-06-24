package com.example.base_spring_boot.models.services.impl;

import com.example.base_spring_boot.exceptions.HttpBadRequestException;
import com.example.base_spring_boot.exceptions.HttpNotFoundException;
import com.example.base_spring_boot.models.entities.RefreshToken;
import com.example.base_spring_boot.models.entities.User;
import com.example.base_spring_boot.models.repositories.IRefreshTokenRepository;
import com.example.base_spring_boot.models.repositories.IUserRepository;
import com.example.base_spring_boot.models.services.IRefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements IRefreshTokenService {

    private final IUserRepository userRepository;
    private final IRefreshTokenRepository refreshTokenRepository;

    private final long REFRESH_DURATION = 7 * 24 * 60 * 60 * 1000L;

    @Override
    public RefreshToken createRefreshToken(Long userId) {

        User user = userRepository.findById(userId).orElseThrow(() -> new HttpNotFoundException("User not found"));

        RefreshToken refreshToken = RefreshToken.builder()
                        .user(user)
                        .token(UUID.randomUUID().toString())
                        .expiryDate(Instant.now().plusMillis(REFRESH_DURATION))
                        .revoked(false)
                        .build();

        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken verifyExpiration(
            RefreshToken token) {

        if (token.getExpiryDate()
                .compareTo(Instant.now()) < 0)
        {
            refreshTokenRepository.delete(token);
            throw new HttpBadRequestException("Refresh token expired");
        }

        if (token.isRevoked()) {
            throw new HttpBadRequestException("Refresh token revoked");
        }
        return token;
    }

    @Override
    public void revokeAllUserTokens(org.springframework.security.core.userdetails.User user) {
    }

    @Override
    public void revokeAllUserTokens(User user) {
        refreshTokenRepository.deleteByUser(user);
    }
}
