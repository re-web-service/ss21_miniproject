package com.example.base_spring_boot.models.services;

import com.example.base_spring_boot.models.entities.RefreshToken;
import org.springframework.security.core.userdetails.User;

public interface IRefreshTokenService {

    RefreshToken createRefreshToken(Long userId);

    RefreshToken verifyExpiration(RefreshToken token);

    void revokeAllUserTokens(User user);

    void revokeAllUserTokens(com.example.base_spring_boot.models.entities.User user);
}
