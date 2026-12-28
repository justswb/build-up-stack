package com.example.demo.auth.application.port.in;

import java.util.Optional;

/**
 * 회원가입 유스케이스.
 */
public interface RegisterUserUseCase {

	/**
	 * 사용자 이름과 비밀번호로 새 사용자를 등록한다.
	 *
	 * @return 등록된 사용자. 이미 사용 중인 사용자 이름이면 빈 값
	 */
	Optional<RegisteredUser> register(String username, String rawPassword);

	record RegisteredUser(Long id, String username) {
	}

}
