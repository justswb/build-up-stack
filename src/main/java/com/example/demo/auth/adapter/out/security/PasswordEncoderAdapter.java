package com.example.demo.auth.adapter.out.security;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.auth.application.port.out.EncodePasswordPort;
import com.example.demo.auth.application.port.out.VerifyPasswordPort;

@Component
class PasswordEncoderAdapter implements VerifyPasswordPort, EncodePasswordPort {

	private final PasswordEncoder passwordEncoder;
	private final String dummyEncodedPassword;

	PasswordEncoderAdapter(PasswordEncoder passwordEncoder) {
		this.passwordEncoder = passwordEncoder;
		this.dummyEncodedPassword = passwordEncoder.encode("dummy");
	}

	@Override
	public boolean matches(String rawPassword, String encodedPassword) {
		return passwordEncoder.matches(rawPassword, encodedPassword);
	}

	@Override
	public void simulateMatch(String rawPassword) {
		passwordEncoder.matches(rawPassword, dummyEncodedPassword);
	}

	@Override
	public String encode(String rawPassword) {
		return passwordEncoder.encode(rawPassword);
	}

}
