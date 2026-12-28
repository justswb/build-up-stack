package com.example.demo.auth.adapter.out.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration(proxyBeanMethods = false)
class PasswordEncoderConfig {

	private static final int SALT_LENGTH = 16;
	private static final int HASH_LENGTH = 32;

	// OWASP 권장 argon2id 최소값: 메모리 19 MiB, 반복 2회, 병렬 1
	private static final int PARALLELISM = 1;
	private static final int MEMORY_KIB = 19456;
	private static final int ITERATIONS = 2;

	@Bean
	PasswordEncoder passwordEncoder() {
		return new Argon2PasswordEncoder(SALT_LENGTH, HASH_LENGTH, PARALLELISM, MEMORY_KIB, ITERATIONS);
	}

}
