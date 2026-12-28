package com.example.demo.auth.adapter.out.security;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class PasswordEncoderConfigTest {

	private final PasswordEncoder passwordEncoder = new PasswordEncoderConfig().passwordEncoder();

	@Test
	void encodesWithArgon2id() {
		String encoded = passwordEncoder.encode("secret");

		assertThat(encoded).startsWith("$argon2id$v=19$m=19456,t=2,p=1$");
		assertThat(passwordEncoder.matches("secret", encoded)).isTrue();
		assertThat(passwordEncoder.matches("wrong", encoded)).isFalse();
	}

}
