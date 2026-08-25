package com.foodapp.restaurant_service.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public class CurrentUser {
	private CurrentUser() {};

	public static Long id(Authentication authentication) {
		if (authentication instanceof JwtAuthenticationToken jwtAuth) {
			Jwt jwt = jwtAuth.getToken();
			String subject = jwt.getSubject();       // we stored userId here on Day 11
			return Long.valueOf(subject);
		}

		throw new IllegalStateException("No valid token found");
	}
}
