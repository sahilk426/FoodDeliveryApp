package com.foodapp.auth_service.services;

import com.foodapp.auth_service.dtos.request.LoginRequest;
import com.foodapp.auth_service.dtos.request.RefreshRequest;
import com.foodapp.auth_service.dtos.request.RegisterRequest;
import com.foodapp.auth_service.dtos.response.AuthResponse;
import com.foodapp.auth_service.dtos.response.UserResponse;

public interface AuthService {
	AuthResponse register(RegisterRequest req);
	AuthResponse login(LoginRequest login);
	AuthResponse refresh(RefreshRequest req);// 👈 new
	UserResponse getCurrentUser(Long userId);          // 👈 new
	void logout(RefreshRequest request);
}
