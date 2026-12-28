package com.example.demo.auth.application.port.out;

import java.util.Optional;

/**
 * 저장소에 새 사용자를 저장하는 포트.
 */
public interface CreateUserPort {

	/**
	 * 새 사용자를 저장한다. 같은 사용자 이름으로 동시에 요청해도 하나만 저장된다.
	 *
	 * @return 저장된 사용자의 id. 이미 사용 중인 사용자 이름이면 빈 값
	 */
	Optional<Long> create(String username, String encodedPassword);

}
