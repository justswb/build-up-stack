package com.example.demo.auth.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.auth.application.port.in.AuthenticateUserUseCase.AuthenticatedUser;
import com.example.demo.auth.application.port.out.EncodePasswordPort;
import com.example.demo.auth.application.port.out.LoadUserCredentialsPort;
import com.example.demo.auth.application.port.out.LoadUserCredentialsPort.UserCredentials;
import com.example.demo.auth.application.port.out.VerifyPasswordPort;

@ExtendWith(MockitoExtension.class)
class AuthenticateUserServiceTest {

	@Mock
	private LoadUserCredentialsPort loadUserCredentialsPort;

	@Mock
	private VerifyPasswordPort verifyPasswordPort;

	@Mock
	private EncodePasswordPort encodePasswordPort;

	private AuthenticateUserService service;

	@BeforeEach
	void setUp() {
		given(encodePasswordPort.encode(anyString())).willReturn("dummy-hash");
		service = new AuthenticateUserService(loadUserCredentialsPort, verifyPasswordPort, encodePasswordPort);
	}

	@Test
	void returnsUserWhenPasswordMatches() {
		givenStoredUser();
		given(verifyPasswordPort.matches("password", "stored-hash")).willReturn(true);

		assertThat(service.authenticate("alice", "password")).contains(new AuthenticatedUser(1L, "alice"));
	}

	@Test
	void returnsEmptyWhenPasswordDoesNotMatch() {
		givenStoredUser();
		given(verifyPasswordPort.matches("wrong", "stored-hash")).willReturn(false);

		assertThat(service.authenticate("alice", "wrong")).isEmpty();
	}

	@Test
	void verifiesDummyHashAndReturnsEmptyWhenUserDoesNotExist() {
		given(loadUserCredentialsPort.loadByUsername("nobody")).willReturn(Optional.empty());
		// 더미 해시가 일치하더라도 인증되어서는 안 된다
		given(verifyPasswordPort.matches("password", "dummy-hash")).willReturn(true);

		assertThat(service.authenticate("nobody", "password")).isEmpty();
		then(verifyPasswordPort).should().matches("password", "dummy-hash");
	}

	private void givenStoredUser() {
		given(loadUserCredentialsPort.loadByUsername("alice"))
			.willReturn(Optional.of(new UserCredentials(1L, "alice", "stored-hash")));
	}

}
