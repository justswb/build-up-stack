package com.example.demo.auth.adapter.out.security;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.auth.application.port.out.EncodePasswordPort;
import com.example.demo.auth.application.port.out.VerifyPasswordPort;

@Component
public class PasswordEncoderAdapter implements EncodePasswordPort, VerifyPasswordPort {

	private final PasswordEncoder passwordEncoder;

	public PasswordEncoderAdapter(PasswordEncoder passwordEncoder) {
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public String encode(String rawPassword) {
		return passwordEncoder.encode(rawPassword);
	}

	@Override
	public boolean matches(String rawPassword, String encodedPassword) {
		return passwordEncoder.matches(rawPassword, encodedPassword);
	}

}
