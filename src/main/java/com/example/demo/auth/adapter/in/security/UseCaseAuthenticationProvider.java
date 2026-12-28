package com.example.demo.auth.adapter.in.security;

import java.util.List;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.example.demo.auth.application.port.in.AuthenticateUserUseCase;

import lombok.RequiredArgsConstructor;

/**
 * Spring Security 의 인증 요청을 유스케이스로 연결한다.
 * 폼 로그인, 세션 저장, 세션 고정 보호, 로그아웃은 Spring Security 기본 동작을 그대로 쓴다.
 */
@Component
@RequiredArgsConstructor
class UseCaseAuthenticationProvider implements AuthenticationProvider {

	private final AuthenticateUserUseCase authenticateUserUseCase;

	@Override
	public Authentication authenticate(Authentication authentication) {
		String rawPassword = String.valueOf(authentication.getCredentials());
		return authenticateUserUseCase.authenticate(authentication.getName(), rawPassword)
			.map(user -> new UserPrincipal(user.id(), user.username()))
			.map(principal -> UsernamePasswordAuthenticationToken.authenticated(principal, null, List.of()))
			.orElseThrow(() -> new BadCredentialsException("Bad credentials"));
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
	}

}
