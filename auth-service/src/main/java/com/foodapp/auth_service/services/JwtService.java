package com.foodapp.auth_service.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

@Component
public class JwtService {

	// grab the secret stamp and the timings from config (Step 1)
	@Value("${security.jwt.secret}")
	private String secret;

	@Value("${security.jwt.access-ttl}")
	private long accessTtl;

	@Value("${security.jwt.refresh-ttl}")
	private long refreshTtl;

	// turn the secret text into a real "stamp" the machine can use
	private SecretKey key() {
		return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	// 🎟️ make the everyday (access) wristband
	public String createAccessToken(Long userId, String roles) {
		Date now = new Date();
		Date expiry = new Date(now.getTime() + accessTtl);
		return Jwts.builder()
				       .setSubject(String.valueOf(userId))   // whose band is this
				       .claim("roles", roles)                // what the kid is allowed to do
				       .setIssuedAt(now)
				       .setExpiration(expiry)                // when it fades
				       .signWith(key(), SignatureAlgorithm.HS256)   // stamp it! 🖋️
				       .compact();
	}

	// 🔄 make the backup (refresh) wristband
	public String createRefreshToken(Long userId) {
		Date now = new Date();
		Date expiry = new Date(now.getTime() + refreshTtl);
		return Jwts.builder()
				       .setSubject(String.valueOf(userId))
				       .setIssuedAt(now)
				       .setExpiration(expiry)
				       .signWith(key(), SignatureAlgorithm.HS256)
				       .compact();
	}

	// 🔎 read what's inside a wristband (used later)
	public Claims extractClaims(String token) {
		return Jwts.parserBuilder().setSigningKey(key()).build()
				       .parseClaimsJws(token).getBody();
	}

	// ✅ is this wristband real and not faded?
	public boolean isValid(String token) {
		try {
			extractClaims(token);
			return true;
		} catch (Exception e) {
			return false;
		}
	}
}