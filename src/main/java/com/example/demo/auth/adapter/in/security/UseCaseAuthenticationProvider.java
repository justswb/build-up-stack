package com.example.demo.auth.adapter.in.security;

import java.util.List;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

import com.example.demo.auth.application.port.in.AuthenticateUserUseCase;

/**
 * Spring Security 의 인증 요청을 인증 유스케이스에 위임한다.
 */
@Component
public class UseCaseAuthenticationProvider implements AuthenticationProvider {

	private final AuthenticateUserUseCase authenticateUserUseCase;

	public UseCaseAuthenticationProvider(AuthenticateUserUseCase authenticateUserUseCase) {
		this.authenticateUserUseCase = authenticateUserUseCase;
	}

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		String rawPassword = (String)authentication.getCredentials();
		return authenticateUserUseCase.authenticate(authentication.getName(), rawPassword)
			.map(user -> UsernamePasswordAuthenticationToken.authenticated(
				new SessionUser(user.id(), user.username()), null, List.of()))
			.orElseThrow(() -> new BadCredentialsException("Bad credentials"));
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
	}

}
