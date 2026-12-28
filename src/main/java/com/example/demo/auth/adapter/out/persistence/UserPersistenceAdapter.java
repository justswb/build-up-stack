package com.example.demo.auth.adapter.out.persistence;

import java.util.Optional;

import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.ConstraintViolationException.ConstraintKind;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import com.example.demo.auth.application.port.out.CreateUserPort;
import com.example.demo.auth.application.port.out.LoadUserCredentialsPort;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class UserPersistenceAdapter implements LoadUserCredentialsPort, CreateUserPort {

	private final UserJpaRepository userJpaRepository;

	@Override
	public Optional<UserCredentials> loadByUsername(String username) {
		return userJpaRepository.findByUsername(username)
			.map(user -> new UserCredentials(user.getId(), user.getUsername(), user.getEncodedPassword()));
	}

	@Override
	public Optional<Long> create(String username, String encodedPassword) {
		try {
			return Optional.of(userJpaRepository.save(new UserJpaEntity(username, encodedPassword)).getId());
		} catch (DataIntegrityViolationException exception) {
			if (isUniqueViolation(exception)) {
				return Optional.empty();
			}
			throw exception;
		}
	}

	// Spring 은 JPA 의 UNIQUE 위반을 DuplicateKeyException 으로 구분하지 않아 Hibernate 예외로 확인한다.
	// users 에서 가입 요청이 위반할 수 있는 UNIQUE 제약은 username 하나뿐이다
	private static boolean isUniqueViolation(DataIntegrityViolationException exception) {
		return exception.getCause() instanceof ConstraintViolationException violation
			&& violation.getKind() == ConstraintKind.UNIQUE;
	}

}
