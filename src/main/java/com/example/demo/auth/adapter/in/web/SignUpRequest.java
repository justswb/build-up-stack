package com.example.demo.auth.adapter.in.web;

import java.nio.charset.StandardCharsets;

import org.hibernate.validator.constraints.CodePointLength;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

record SignUpRequest(
	// DB의 VARCHAR(50)은 UTF-16 단위가 아니라 문자 수를 센다
	@NotBlank @CodePointLength(max = 50) String username,
	@NotNull @CodePointLength(min = 8) String password) {

	// 현재 해시(PBKDF2)에는 한도가 없지만, 한도가 72바이트인 BCrypt 로도 바꿀 수 있게 제한한다.
	// 바이트 길이 제약은 Bean Validation 과 Hibernate Validator 에 없다
	private static final int MAX_PASSWORD_BYTES = 72;

	@Schema(hidden = true)
	@AssertTrue
	boolean isPasswordWithinByteLimit() {
		return password == null || password.getBytes(StandardCharsets.UTF_8).length <= MAX_PASSWORD_BYTES;
	}

	// Spring MVC 가 DEBUG 로그에 요청 객체를 남기므로 비밀번호를 뺀다
	@Override
	public String toString() {
		return "SignUpRequest[username=" + username + "]";
	}

}
