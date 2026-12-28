package com.example.demo.auth.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.example.demo.auth.application.port.in.AuthenticateUserUseCase.AuthenticatedUser;
import com.example.demo.auth.application.port.out.LoadUserCredentialsPort;
import com.example.demo.auth.application.port.out.LoadUserCredentialsPort.UserCredentials;
import com.example.demo.auth.application.port.out.VerifyPasswordPort;

class AuthenticateUserServiceTest {

	private final LoadUserCredentialsPort loadPort = mock();
	private final VerifyPasswordPort verifyPort = mock();
	private final AuthenticateUserService service = new AuthenticateUserService(loadPort, verifyPort);

	@Test
	void returnsUserWhenPasswordMatches() {
		when(loadPort.loadByUsername("alice")).thenReturn(Optional.of(new UserCredentials(1L, "alice", "hash")));
		when(verifyPort.matches("secret", "hash")).thenReturn(true);

		assertThat(service.authenticate("alice", "secret")).contains(new AuthenticatedUser(1L, "alice"));
	}

	@Test
	void returnsEmptyWhenPasswordDoesNotMatch() {
		when(loadPort.loadByUsername("alice")).thenReturn(Optional.of(new UserCredentials(1L, "alice", "hash")));

		assertThat(service.authenticate("alice", "wrong")).isEmpty();
	}

	@Test
	void simulatesMatchWhenUserDoesNotExist() {
		when(loadPort.loadByUsername("nobody")).thenReturn(Optional.empty());

		assertThat(service.authenticate("nobody", "secret")).isEmpty();
		verify(verifyPort).simulateMatch("secret");
	}

}
