package com.example.demo.auth.adapter.in.security;

import java.io.Serializable;
import java.security.Principal;

/**
 * 세션에 저장되는 인증 주체.
 */
public record UserPrincipal(Long id, String username) implements Principal, Serializable {

	@Override
	public String getName() {
		return username;
	}

}
