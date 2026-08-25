package com.foodapp.auth_service.services;

import com.foodapp.auth_service.entities.User;
import com.foodapp.auth_service.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User Not Found"));
		return org.springframework.security.core.userdetails.User
				       .withUsername(user.getEmail())
				       .password(user.getPassword())
				       .authorities(user.getRoles().stream()
						                    .map((r) -> new SimpleGrantedAuthority(r.getName()))
				                            .collect(Collectors.toSet()))
				       .build();

	}
}
