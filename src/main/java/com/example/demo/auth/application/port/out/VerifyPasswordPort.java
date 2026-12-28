package com.example.demo.auth.application.port.out;

/**
 * 비밀번호 일치 여부를 검증하는 포트.
 */
public interface VerifyPasswordPort {

	boolean matches(String rawPassword, String encodedPassword);

	/**
	 * 사용자가 없을 때 {@link #matches}와 같은 비용을 들인다. 응답 시간으로 계정 존재 여부가 드러나는 것을 막는다.
	 */
	void simulateMatch(String rawPassword);

}
