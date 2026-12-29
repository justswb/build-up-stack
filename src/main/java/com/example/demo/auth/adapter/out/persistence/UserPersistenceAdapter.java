package com.example.demo.auth.adapter.out.persistence;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.example.demo.auth.application.port.out.CreateUserPort;
import com.example.demo.auth.application.port.out.LoadUserCredentialsPort;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class UserPersistenceAdapter implements LoadUserCredentialsPort, CreateUserPort {

	private final UserJpaRepository repository;

	@Override
	public Optional<UserCredentials> loadByUsername(String username) {
		return repository.findByUsername(username)
			.map(user -> new UserCredentials(user.getId(), user.getUsername(), user.getEncodedPassword()));
	}

	@Override
	public Optional<Long> create(String username, String encodedPassword) {
		return repository.insertIfAbsent(username, encodedPassword);
	}

}
