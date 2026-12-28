package com.example.demo.auth.application.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.auth.application.port.in.RegisterUserUseCase;
import com.example.demo.auth.application.port.out.CreateUserPort;
import com.example.demo.auth.application.port.out.EncodePasswordPort;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
class RegisterUserService implements RegisterUserUseCase {

	private final EncodePasswordPort encodePasswordPort;
	private final CreateUserPort createUserPort;

	@Override
	public Optional<RegisteredUser> register(String username, String rawPassword) {
		String encodedPassword = encodePasswordPort.encode(rawPassword);
		return createUserPort.create(username, encodedPassword)
			.map(id -> new RegisteredUser(id, username));
	}

}
