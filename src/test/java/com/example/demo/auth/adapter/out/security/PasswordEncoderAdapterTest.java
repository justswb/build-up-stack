package com.example.demo.auth.adapter.out.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PasswordEncoderAdapterTest {

	private final PasswordEncoderAdapter adapter = new PasswordEncoderAdapter(
		new PasswordEncoderConfig().passwordEncoder());

	@Test
	void encodesWithAlgorithmIdAndSalt() {
		String first = adapter.encode("password");
		String second = adapter.encode("password");

		assertThat(first).startsWith("{pbkdf2@SpringSecurity_v5_8}").doesNotContain("password").isNotEqualTo(second);
		assertThat(adapter.matches("password", first)).isTrue();
		assertThat(adapter.matches("password", second)).isTrue();
		assertThat(adapter.matches("wrong", first)).isFalse();
	}

	@Test
	void distinguishesPasswordsBeyond72Bytes() {
		String prefix = "a".repeat(72);
		String encoded = adapter.encode(prefix + "first");

		assertThat(adapter.matches(prefix + "first", encoded)).isTrue();
		assertThat(adapter.matches(prefix + "other", encoded)).isFalse();
	}

}
