package com.example.demo.auth.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.auth.application.port.in.RegisterUserUseCase.RegisteredUser;
import com.example.demo.auth.application.port.out.CreateUserPort;
import com.example.demo.auth.application.port.out.EncodePasswordPort;

@ExtendWith(MockitoExtension.class)
class RegisterUserServiceTest {

	@Mock
	private EncodePasswordPort encodePasswordPort;

	@Mock
	private CreateUserPort createUserPort;

	@InjectMocks
	private RegisterUserService service;

	@Test
	void storesEncodedPasswordAndReturnsRegisteredUser() {
		given(encodePasswordPort.encode("password")).willReturn("hash");
		given(createUserPort.create("alice", "hash")).willReturn(Optional.of(1L));

		assertThat(service.register("alice", "password")).contains(new RegisteredUser(1L, "alice"));
	}

	@Test
	void returnsEmptyWhenUsernameIsTaken() {
		given(encodePasswordPort.encode("password")).willReturn("hash");
		given(createUserPort.create("alice", "hash")).willReturn(Optional.empty());

		assertThat(service.register("alice", "password")).isEmpty();
	}

}
