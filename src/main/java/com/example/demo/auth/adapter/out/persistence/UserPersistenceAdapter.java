package com.example.demo.auth.adapter.out.persistence;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.example.demo.auth.application.port.out.LoadUserCredentialsPort;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class UserPersistenceAdapter implements LoadUserCredentialsPort {

	private final UserJpaRepository userJpaRepository;

	@Override
	public Optional<UserCredentials> loadByUsername(String username) {
		return userJpaRepository.findByUsername(username)
			.map(user -> new UserCredentials(user.getId(), user.getUsername(), user.getEncodedPassword()));
	}

}
