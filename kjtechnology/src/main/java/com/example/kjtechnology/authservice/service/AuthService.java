package com.example.kjtechnology.authservice.service;

import com.example.kjtechnology.authservice.dto.request.LoginRequest;
import com.example.kjtechnology.authservice.dto.request.RegisterRequest;
import com.example.kjtechnology.authservice.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
