package com.bai2.service.impl;


import com.bai2.dto.LoginRequest;
import com.bai2.dto.LoginResponse;
import com.bai2.dto.RefreshRequest;
import com.bai2.entity.Account;
import com.bai2.entity.Role;
import com.bai2.entity.TokenSession;
import com.bai2.enums.TokenType;
import com.bai2.repository.AccountRepository;
import com.bai2.repository.TokenSessionRepository;
import com.bai2.service.AuthService;
import com.bai2.util.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final AccountRepository accountRepository;
    private final TokenSessionRepository tokenRepository;
    private final JwtService jwtService;

    @Override
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        Account account = accountRepository.findByUsername(request.getUsername()).orElseThrow(() ->
                new RuntimeException("Account not found"));

        List<String> roles = account.getRoles().stream().map(Role::getRoleName).toList();

        UserDetails userDetails =
                User.builder().username(account.getUsername()).password(account.getPassword())
                        .authorities(roles.toArray(new String[0])).build();

        Map<String, Object> claims = new HashMap<>();

        claims.put("roles", roles);

        String accessToken = jwtService.generateAccessToken(userDetails, claims);

        String refreshToken = jwtService.generateRefreshToken(userDetails);

        saveToken(account, accessToken, TokenType.ACCESS);

        saveToken(account, refreshToken, TokenType.REFRESH);

        return LoginResponse.builder().accessToken(accessToken).refreshToken(refreshToken).build();
    }

    @Override
    public LoginResponse refresh(RefreshRequest request) {
        TokenSession tokenSession = tokenRepository.findByTokenValue(request.getRefreshToken())
                        .orElseThrow(() -> new RuntimeException("Refresh token invalid"));

        if (tokenSession.isRevoked() || tokenSession.isExpired()) {
            throw new RuntimeException("Refresh token revoked");
        }

        Account account = tokenSession.getAccount();

        List<String> roles = account.getRoles().stream().map(Role::getRoleName).toList();

        UserDetails userDetails = User.builder().username(account.getUsername())
                .password(account.getPassword())
                .authorities(roles.toArray(new String[0])).build();

        Map<String, Object> claims = new HashMap<>();

        claims.put("roles", roles);

        String newAccessToken = jwtService.generateAccessToken(userDetails, claims);

        saveToken(account, newAccessToken, TokenType.ACCESS);

        return LoginResponse.builder().accessToken(newAccessToken).refreshToken(request.getRefreshToken())
                .build();
    }

    @Override
    @Transactional
    public void logout(String username) {
        Account account = accountRepository.findByUsername(username).orElseThrow();

        List<TokenSession> tokens = tokenRepository.findAllByAccount_Id(account.getId());

        tokens.stream().filter(token -> !token.isRevoked())
                .forEach(token -> {
                    token.setRevoked(true);
                    token.setExpired(true);
                });

        tokenRepository.saveAll(tokens);
    }

    private void saveToken(Account account, String tokenValue, TokenType tokenType) {
        TokenSession token = TokenSession.builder().account(account).tokenValue(tokenValue).tokenType(tokenType)
                .revoked(false).expired(false).build();

        tokenRepository.save(token);
    }
}