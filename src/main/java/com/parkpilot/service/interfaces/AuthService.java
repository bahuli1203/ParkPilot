package com.parkpilot.service.interfaces;

import com.parkpilot.dto.AuthResponse;
import com.parkpilot.dto.LoginRequest;
import com.parkpilot.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
