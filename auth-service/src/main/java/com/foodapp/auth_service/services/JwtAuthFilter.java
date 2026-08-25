package com.foodapp.auth_service.services;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

	private final JwtService jwtService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
	                                FilterChain filterChain) throws ServletException, IOException {
			String header = request.getHeader("Authorization");
			if (header == null || !header.startsWith("Bearer ")) {
				filterChain.doFilter(request, response);
				return;
			}

			String token = header.substring(7);
			if (jwtService.isValid(token)) {
				Claims claims = jwtService.extractClaims(token);
				Long userId = Long.valueOf(claims.getSubject());
				String rolesText = claims.get("roles", String.class);
				List<SimpleGrantedAuthority> authorities = (rolesText == null || rolesText.isBlank()) ? List.of() : Arrays.stream(rolesText.split(","))
						                                                                                                    .map(SimpleGrantedAuthority::new)
						                                                                                                    .collect(Collectors.toList());
				UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(userId, null, authorities);
				// this line = "Spring, this request belongs to this user"
				SecurityContextHolder.getContext().setAuthentication(auth);
			}
			//	Let the request continue
			filterChain.doFilter(request, response);
	}
}
