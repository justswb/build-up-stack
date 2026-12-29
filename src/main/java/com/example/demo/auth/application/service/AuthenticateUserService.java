package com.example.demo.auth.application.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.demo.auth.application.port.in.AuthenticateUserUseCase;
import com.example.demo.auth.application.port.out.EncodePasswordPort;
import com.example.demo.auth.application.port.out.LoadUserCredentialsPort;
import com.example.demo.auth.application.port.out.LoadUserCredentialsPort.UserCredentials;
import com.example.demo.auth.application.port.out.VerifyPasswordPort;

@Service
public class AuthenticateUserService implements AuthenticateUserUseCase {

	private final LoadUserCredentialsPort loadUserCredentialsPort;
	private final VerifyPasswordPort verifyPasswordPort;
	private final String dummyEncodedPassword;

	public AuthenticateUserService(LoadUserCredentialsPort loadUserCredentialsPort,
		VerifyPasswordPort verifyPasswordPort, EncodePasswordPort encodePasswordPort) {
		this.loadUserCredentialsPort = loadUserCredentialsPort;
		this.verifyPasswordPort = verifyPasswordPort;
		// 현재 알고리즘으로 만들어야 알고리즘을 바꿔도 검증 비용이 같다
		this.dummyEncodedPassword = encodePasswordPort.encode(UUID.randomUUID().toString());
	}

	@Override
	public Optional<AuthenticatedUser> authenticate(String username, String rawPassword) {
		Optional<UserCredentials> credentials = loadUserCredentialsPort.loadByUsername(username);
		// 사용자가 없어도 해시를 검증해 응답 시간으로 사용자 존재 여부가 드러나지 않게 한다
		boolean matched = verifyPasswordPort.matches(rawPassword,
			credentials.map(UserCredentials::encodedPassword).orElse(dummyEncodedPassword));

		return credentials.filter(found -> matched)
			.map(found -> new AuthenticatedUser(found.id(), found.username()));
	}

}
