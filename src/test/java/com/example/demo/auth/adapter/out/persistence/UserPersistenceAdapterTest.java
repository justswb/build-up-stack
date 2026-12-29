package com.example.demo.auth.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import com.example.demo.auth.application.port.out.LoadUserCredentialsPort.UserCredentials;

@ExtendWith(MockitoExtension.class)
class UserPersistenceAdapterTest {

	@Mock
	private UserJpaRepository repository;

	@InjectMocks
	private UserPersistenceAdapter adapter;

	@Test
	void loadsCredentialsByUsername() {
		UserJpaEntity user = mock(UserJpaEntity.class);
		given(user.getId()).willReturn(1L);
		given(user.getUsername()).willReturn("alice");
		given(user.getEncodedPassword()).willReturn("hash");
		given(repository.findByUsername("alice")).willReturn(Optional.of(user));

		assertThat(adapter.loadByUsername("alice")).contains(new UserCredentials(1L, "alice", "hash"));
	}

	@Test
	void returnsEmptyWhenUserDoesNotExist() {
		given(repository.findByUsername("nobody")).willReturn(Optional.empty());

		assertThat(adapter.loadByUsername("nobody")).isEmpty();
	}

	@Test
	void returnsIdOfCreatedUser() {
		given(repository.insertIfAbsent("alice", "hash")).willReturn(Optional.of(1L));

		assertThat(adapter.create("alice", "hash")).contains(1L);
	}

	@Test
	void returnsEmptyWhenUsernameIsTaken() {
		given(repository.insertIfAbsent("alice", "hash")).willReturn(Optional.empty());

		assertThat(adapter.create("alice", "hash")).isEmpty();
	}

	@Test
	void propagatesOtherDatabaseErrors() {
		DataIntegrityViolationException error = new DataIntegrityViolationException("value too long");
		given(repository.insertIfAbsent("alice", "hash")).willThrow(error);

		assertThatThrownBy(() -> adapter.create("alice", "hash")).isSameAs(error);
	}

}
