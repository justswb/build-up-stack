package com.example.demo.auth.application.port.out;

import java.util.Optional;

/**
 * 저장소에서 인증에 필요한 사용자 정보를 조회하는 포트.
 */
public interface LoadUserCredentialsPort {

	Optional<UserCredentials> loadByUsername(String username);

	record UserCredentials(Long id, String username, String encodedPassword) {
	}

}
