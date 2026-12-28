package com.example.demo.auth.adapter.out.persistence;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.sql.SQLException;

import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.ConstraintViolationException.ConstraintKind;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

class UserPersistenceAdapterTest {

	private final UserJpaRepository repository = mock();
	private final UserPersistenceAdapter adapter = new UserPersistenceAdapter(repository);

	@Test
	void returnsEmptyWhenUsernameIsDuplicated() {
		when(repository.save(any())).thenThrow(violation(ConstraintKind.UNIQUE));

		assertThat(adapter.create("alice", "hash")).isEmpty();
	}

	@Test
	void doesNotTreatOtherViolationsAsDuplicate() {
		when(repository.save(any())).thenThrow(violation(ConstraintKind.NOT_NULL));

		assertThatThrownBy(() -> adapter.create("alice", "hash"))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	private static DataIntegrityViolationException violation(ConstraintKind kind) {
		return new DataIntegrityViolationException("violation",
			new ConstraintViolationException("violation", new SQLException(), kind, null));
	}

}
