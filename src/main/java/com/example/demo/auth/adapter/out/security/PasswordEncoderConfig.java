package com.example.demo.auth.adapter.out.security;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;

@Configuration(proxyBeanMethods = false)
public class PasswordEncoderConfig {

	private static final String ENCODING_ID = "pbkdf2@SpringSecurity_v5_8";

	@Bean
	PasswordEncoder passwordEncoder() {
		// bcrypt 는 72바이트를 넘는 입력을 받지 못해 PBKDF2 를 쓴다.
		// 알고리즘을 바꿀 때는 기존 해시 검증을 위해 이전 항목을 남기고 새 항목을 추가한다
		return new DelegatingPasswordEncoder(ENCODING_ID,
			Map.of(ENCODING_ID, Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8()));
	}

}
