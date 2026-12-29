package com.example.demo.auth.adapter.out.persistence;

import java.util.Optional;

import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

interface UserJpaRepository extends Repository<UserJpaEntity, Long> {

	Optional<UserJpaEntity> findByUsername(String username);

	/**
	 * 사용자 이름이 이미 있으면 아무것도 저장하지 않고 빈 값을 돌려준다.
	 */
	// save 후 제약 위반 예외를 잡으면 PostgreSQL 은 호출자의 트랜잭션까지 중단시키므로 ON CONFLICT 를 쓴다.
	// 충돌 대상을 username 으로 한정해 다른 제약 위반은 예외로 남긴다.
	@Transactional
	@NativeQuery("""
		INSERT INTO users (username, encoded_password)
		VALUES (:username, :encodedPassword)
		ON CONFLICT (username) DO NOTHING
		RETURNING id
		""")
	Optional<Long> insertIfAbsent(
		@Param("username")
		String username,
		@Param("encodedPassword")
		String encodedPassword);

}
