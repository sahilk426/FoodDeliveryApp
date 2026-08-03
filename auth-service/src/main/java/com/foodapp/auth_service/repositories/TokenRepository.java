package com.foodapp.auth_service.repositories;

import com.foodapp.auth_service.entities.RefreshToken;
import com.foodapp.auth_service.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<RefreshToken, Long> {
	Optional<RefreshToken> findByToken(String token);
	void deleteByUser(User user);
}
