package com.foodapp.auth_service.services.impl;

import com.foodapp.auth_service.dtos.request.LoginRequest;
import com.foodapp.auth_service.dtos.request.RefreshRequest;
import com.foodapp.auth_service.dtos.request.RegisterRequest;
import com.foodapp.auth_service.dtos.response.AuthResponse;
import com.foodapp.auth_service.dtos.response.UserResponse;
import com.foodapp.auth_service.entities.RefreshToken;
import com.foodapp.auth_service.entities.Role;
import com.foodapp.auth_service.entities.User;
import com.foodapp.auth_service.repositories.RoleRepository;
import com.foodapp.auth_service.repositories.TokenRepository;
import com.foodapp.auth_service.repositories.UserRepository;
import com.foodapp.auth_service.services.AuthService;
import com.foodapp.auth_service.services.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;
	private final TokenRepository refreshTokenRepository;
	private final JwtService jwtService;                  // 👈 the wristband machine
	private final AuthenticationManager authenticationManager;

	@Override
	public AuthResponse register(RegisterRequest req) {
		if (userRepository.existsByEmail(req.getEmail())) {
			log.info("Checking Email Existence");
			throw new RuntimeException("Email Already Registered");
		}
		Role customerRole = roleRepository
				                    .findByName("ROLE_CUSTOMER")
				                    .orElseThrow(() -> new RuntimeException("Default Role Missing"));
		User user = User.builder()
				            .fullName(req.getFullName())
				            .email(req.getEmail())
				            .password(passwordEncoder.encode(req.getPassword()))  // <-- hashing happens here
				            .phone(req.getPhone())
				            .enabled(true)
				            .roles(Set.of(customerRole))
				            .createdAt(Instant.now())
				            .updatedAt(Instant.now())
				            .build();
		// 4. Save the user to the database
		User saved = userRepository.save(user);

		// 5. Build a response to send back
		return AuthResponse.builder()
				       .userId(saved.getId())
				       .tokenType("Bearer")
				       .roles(saved.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
				       .build();
	}

	@Override
	public AuthResponse login(LoginRequest request) {
		// 1. Check the password at the gate. If wrong, this throws an error.
		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

		// 2. Password was right! Find the kid.
		User user = userRepository.findByEmail(request.getEmail())
				            .orElseThrow(() -> new RuntimeException("User not found"));

		// 3. Gather what the kid is allowed to do (their roles), as text
		String roles = user.getRoles().stream()
				               .map(Role::getName).collect(Collectors.joining(","));

		// 4. Snap on the wristbands! 🎟️🔄
		String accessToken = jwtService.createAccessToken(user.getId(), roles);
		String refreshToken = jwtService.createRefreshToken(user.getId());

		// 5. Remember the backup band (save it)
		refreshTokenRepository.save(RefreshToken.builder()
				                            .token(refreshToken)
				                            .user(user)
				                            .expiryDate(Instant.now().plusSeconds(604800)) // 7 days
				                            .build());

		// 6. Give both bands back to the kid
		return AuthResponse.builder()
				       .accessToken(accessToken)
				       .refreshToken(refreshToken)
				       .tokenType("Bearer")
				       .expiresIn(900L)
				       .userId(user.getId())
				       .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
				       .build();
	}

	@Override
	public AuthResponse refresh(RefreshRequest req) {
		String token = req.getRefreshToken();
		if (!jwtService.isValid(token)) {
			throw new RuntimeException("Refresh token is invalid");
		}
		RefreshToken stored = refreshTokenRepository.findByToken(token)
				                      .orElseThrow(() -> new RuntimeException("User Token Not Recognised"));

		if (stored.getExpiryDate().isBefore(Instant.now())) {
			refreshTokenRepository.delete(stored);
			throw new RuntimeException("Token Expired");
		}
		//JWT Token is correct, lets find user

		User user = stored.getUser();
		String roles = user.getRoles().stream().map(Role::getName).collect(Collectors.joining(","));
		String newAccessToken = jwtService.createAccessToken(user.getId(), roles);
		return AuthResponse.builder()
				       .accessToken(newAccessToken)
				       .refreshToken(token)
				       .tokenType("Bearer")
				       .expiresIn(900L)
				       .userId(user.getId())
				       .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
				       .build();
	}

	@Override
	public UserResponse getCurrentUser(Long userId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User Not Found"));
		return UserResponse.builder()
				       .id(user.getId())
				       .fullName(user.getFullName())
				       .email(user.getEmail())
				       .phone(user.getPhone())
				       .enabled(user.getEnabled())
				       .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
				       .build();
	}

	@Override
	public void logout(RefreshRequest request) {
		refreshTokenRepository.findByToken(request.getRefreshToken()).ifPresent(refreshTokenRepository::delete);
	}
}
