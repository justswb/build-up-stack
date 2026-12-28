package com.example.demo.auth.application.port.in;

import java.util.Optional;

/**
 * 사용자 인증 유스케이스.
 */
public interface AuthenticateUserUseCase {

	/**
	 * 사용자 이름과 비밀번호로 사용자를 인증한다.
	 *
	 * @return 인증된 사용자. 실패하면 빈 값이며, 사용자 없음과 비밀번호 불일치를 구분하지 않는다
	 */
	Optional<AuthenticatedUser> authenticate(String username, String rawPassword);

	record AuthenticatedUser(Long id, String username) {
	}

}
