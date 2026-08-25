package com.foodapp.infra_api_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

	@Bean
	public SecurityWebFilterChain filterChain(ServerHttpSecurity http) {
		http
				.csrf(ServerHttpSecurity.CsrfSpec::disable)
				.authorizeExchange(ex -> ex
						                         .pathMatchers("/api/auth/register",
								                         "/api/auth/login",
								                         "/api/auth/refresh").permitAll()
						                         .pathMatchers("/hello/**").permitAll()      // our test route, keep open for now
						                         .pathMatchers(HttpMethod.GET, "/api/restaurants/**").permitAll()
						                         // everything else needs a valid token
						                         .anyExchange().authenticated())
				.oauth2ResourceServer(oauth -> oauth.jwt(jwtSpec -> {}));
		return http.build();
	}

	// Tokens are HS256-signed with the shared security.jwt.secret (same key auth-service uses to sign).
	@Bean
	public ReactiveJwtDecoder jwtDecoder(@Value("${security.jwt.secret}") String secret) {
		SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
		return NimbusReactiveJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
	}
}
