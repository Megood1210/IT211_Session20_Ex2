package com.bai2.service;

import com.bai2.dto.LoginRequest;
import com.bai2.dto.LoginResponse;
import com.bai2.dto.RefreshRequest;

public interface AuthService {
    LoginResponse login(LoginRequest request);

    LoginResponse refresh(RefreshRequest request);

    void logout(String username);
}