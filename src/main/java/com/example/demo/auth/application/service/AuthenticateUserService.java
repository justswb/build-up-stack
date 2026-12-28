package com.example.demo.auth.application.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.auth.application.port.in.AuthenticateUserUseCase;
import com.example.demo.auth.application.port.out.LoadUserCredentialsPort;
import com.example.demo.auth.application.port.out.LoadUserCredentialsPort.UserCredentials;
import com.example.demo.auth.application.port.out.VerifyPasswordPort;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
class AuthenticateUserService implements AuthenticateUserUseCase {

	private final LoadUserCredentialsPort loadUserCredentialsPort;
	private final VerifyPasswordPort verifyPasswordPort;

	@Override
	public Optional<AuthenticatedUser> authenticate(String username, String rawPassword) {
		Optional<UserCredentials> credentials = loadUserCredentialsPort.loadByUsername(username);
		if (credentials.isEmpty()) {
			verifyPasswordPort.simulateMatch(rawPassword);
			return Optional.empty();
		}
		return credentials
			.filter(user -> verifyPasswordPort.matches(rawPassword, user.encodedPassword()))
			.map(user -> new AuthenticatedUser(user.id(), user.username()));
	}

}
