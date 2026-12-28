package com.example.demo.auth.adapter.in.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import jakarta.servlet.DispatcherType;

/**
 * Spring Boot 기본 보안 설정에 회원가입, API 문서, 헬스체크 공개만 더한 설정.
 * SecurityFilterChain 을 등록하면 기본 설정이 꺼지므로 폼 로그인과 HTTP Basic 을 다시 켠다.
 */
@Configuration(proxyBeanMethods = false)
class SecurityConfig {

	private static final RequestMatcher REGISTER_USER = PathPatternRequestMatcher.withDefaults()
		.matcher(HttpMethod.POST, "/api/users");

	private static final String[] API_DOCS = {"/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
		"/v3/api-docs.yaml"};

	private static final String HEALTH = "/actuator/health";

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
			.authorizeHttpRequests(requests -> requests
				// 공개 요청에서 난 오류가 로그인 페이지로 바뀌지 않게 한다
				.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
				.requestMatchers(REGISTER_USER).permitAll()
				.requestMatchers(HttpMethod.GET, API_DOCS).permitAll()
				// 다른 Actuator 엔드포인트를 노출해도 함께 공개되지 않게 헬스체크만 연다
				.requestMatchers(HttpMethod.GET, HEALTH).permitAll()
				.anyRequest().authenticated())
			// 회원가입은 세션 권한을 쓰지 않으므로 CSRF 토큰을 요구하지 않는다
			.csrf(csrf -> csrf.ignoringRequestMatchers(REGISTER_USER))
			.formLogin(Customizer.withDefaults())
			.httpBasic(Customizer.withDefaults())
			.build();
	}

}
