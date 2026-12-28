package com.example.demo.auth.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.demo.auth.application.port.in.RegisterUserUseCase.RegisteredUser;
import com.example.demo.auth.application.port.out.CreateUserPort;
import com.example.demo.auth.application.port.out.EncodePasswordPort;

class RegisterUserServiceTest {

	private final EncodePasswordPort encodePort = mock();
	private final CreateUserPort createPort = mock();
	private final RegisterUserService service = new RegisterUserService(encodePort, createPort);

	@BeforeEach
	void setUp() {
		when(encodePort.encode("secret123")).thenReturn("hash");
	}

	@Test
	void createsUserWithEncodedPassword() {
		when(createPort.create("alice", "hash")).thenReturn(Optional.of(1L));

		assertThat(service.register("alice", "secret123")).contains(new RegisteredUser(1L, "alice"));
	}

	@Test
	void returnsEmptyWhenUsernameIsTaken() {
		when(createPort.create("alice", "hash")).thenReturn(Optional.empty());

		assertThat(service.register("alice", "secret123")).isEmpty();
	}

}
