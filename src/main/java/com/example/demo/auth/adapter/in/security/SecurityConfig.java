package com.example.demo.auth.adapter.in.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import jakarta.servlet.DispatcherType;

@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) {
		RequestMatcher signUp = PathPatternRequestMatcher.pathPattern(HttpMethod.POST, "/api/users");
		return http
			.authorizeHttpRequests(requests -> requests
				// 오류 디스패치까지 막으면 400, 415, 500 응답이 로그인 리다이렉트로 바뀐다
				.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
				.requestMatchers(signUp).permitAll()
				.anyRequest().authenticated())
			// 회원가입은 세션의 권한을 쓰지 않고, JSON만 받아 다른 출처의 HTML 폼으로는 호출할 수 없다.
			// 로그인과 로그아웃은 CSRF 보호를 유지한다
			.csrf(csrf -> csrf.ignoringRequestMatchers(signUp))
			.formLogin(Customizer.withDefaults())
			.logout(Customizer.withDefaults())
			.build();
	}

}
