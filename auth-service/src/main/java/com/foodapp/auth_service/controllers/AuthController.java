package com.foodapp.auth_service.controllers;

import com.foodapp.auth_service.dtos.request.LoginRequest;
import com.foodapp.auth_service.dtos.request.RefreshRequest;
import com.foodapp.auth_service.dtos.request.RegisterRequest;
import com.foodapp.auth_service.dtos.response.AuthResponse;
import com.foodapp.auth_service.dtos.response.UserResponse;
import com.foodapp.auth_service.entities.User;
import com.foodapp.auth_service.repositories.UserRepository;
import com.foodapp.auth_service.services.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Sign up, log in, refresh, profile, logout")
public class AuthController {

	private final AuthService authService;
	private final UserRepository userRepository;

	@Operation(summary = "Create a new user account")
	@PostMapping("/register")
	public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
		return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(req));
	}
	@Operation(summary = "Login to the User")
	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
		AuthResponse authResponse = authService.login(req);
		return ResponseEntity.ok(authResponse);
	}

	@Operation(summary = "Refresh the token")
	@PostMapping("/refresh")
	public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest req) {
		AuthResponse authResponse =  authService.refresh(req);
		return ResponseEntity.ok(authResponse);
	}

	@Operation(summary = "View your profile details")
	@GetMapping("/me")
	public ResponseEntity<UserResponse> me(Authentication authentication) {
		Long userId = (Long) authentication.getPrincipal();
		return ResponseEntity.ok(authService.getCurrentUser(userId));
	}

	@Operation(summary = "Logout user")
	@PostMapping("/logout")
	public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest req) {
		authService.logout(req);
		return ResponseEntity.noContent().build();
	}
}
