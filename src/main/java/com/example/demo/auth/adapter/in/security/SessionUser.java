package com.example.demo.auth.adapter.in.security;

import java.io.Serializable;

import org.springframework.security.core.AuthenticatedPrincipal;

/**
 * 세션에 저장하는 인증 주체. 세션을 직렬화하는 환경을 위해 Serializable 이며 비밀번호는 담지 않는다.
 */
public record SessionUser(Long id, String username) implements AuthenticatedPrincipal, Serializable {

	@Override
	public String getName() {
		return username;
	}

}
