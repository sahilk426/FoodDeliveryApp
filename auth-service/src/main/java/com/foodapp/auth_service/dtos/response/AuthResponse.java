package com.foodapp.auth_service.dtos.response;

import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
	private String accessToken;
	private String refreshToken;
	private String tokenType;
	private Long expiresIn;
	private Long userId;
	private Set<String> roles;
}
