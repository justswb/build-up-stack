package com.example.demo.auth.application.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.auth.application.port.in.RegisterUserUseCase;
import com.example.demo.auth.application.port.out.CreateUserPort;
import com.example.demo.auth.application.port.out.EncodePasswordPort;

@Service
public class RegisterUserService implements RegisterUserUseCase {

	private final EncodePasswordPort encodePasswordPort;
	private final CreateUserPort createUserPort;

	public RegisterUserService(EncodePasswordPort encodePasswordPort, CreateUserPort createUserPort) {
		this.encodePasswordPort = encodePasswordPort;
		this.createUserPort = createUserPort;
	}

	@Override
	public Optional<RegisteredUser> register(String username, String rawPassword) {
		// 중복 여부는 동시 요청까지 보장하는 CreateUserPort 에 맡긴다
		return createUserPort.create(username, encodePasswordPort.encode(rawPassword))
			.map(id -> new RegisteredUser(id, username));
	}

}
