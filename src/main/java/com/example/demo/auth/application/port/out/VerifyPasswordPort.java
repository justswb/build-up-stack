package com.example.demo.auth.application.port.out;

/**
 * 비밀번호 일치 여부를 검증하는 포트.
 */
public interface VerifyPasswordPort {

	boolean matches(String rawPassword, String encodedPassword);

}
