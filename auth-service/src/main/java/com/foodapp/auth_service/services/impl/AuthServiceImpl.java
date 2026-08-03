package com.foodapp.auth_service.services.impl;

import com.foodapp.auth_service.dtos.request.RegisterRequest;
import com.foodapp.auth_service.dtos.response.AuthResponse;
import com.foodapp.auth_service.entities.Role;
import com.foodapp.auth_service.entities.User;
import com.foodapp.auth_service.repositories.RoleRepository;
import com.foodapp.auth_service.repositories.UserRepository;
import com.foodapp.auth_service.services.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
}
