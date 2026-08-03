package com.foodapp.auth_service.services;

import com.foodapp.auth_service.dtos.request.RegisterRequest;
import com.foodapp.auth_service.dtos.response.AuthResponse;

public interface AuthService {
	AuthResponse register(RegisterRequest req);
}
