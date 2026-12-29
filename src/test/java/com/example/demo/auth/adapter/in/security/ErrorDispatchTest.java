package com.example.demo.auth.adapter.in.security;

import static org.assertj.core.api.Assertions.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration;
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.demo.auth.application.port.in.AuthenticateUserUseCase;

/**
 * MockMvc 는 오류 디스패치를 하지 않으므로 실제 서버로 확인한다.
 */
@SpringBootTest(classes = ErrorDispatchTest.WebOnly.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ErrorDispatchTest {

	@LocalServerPort
	private int port;

	@MockitoBean
	private AuthenticateUserUseCase authenticateUserUseCase;

	@Test
	void keepsErrorStatusForAnonymousRequest() throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/users"))
			.header("Content-Type", "text/plain")
			.POST(HttpRequest.BodyPublishers.ofString("x"))
			.build();

		try (HttpClient client = HttpClient.newHttpClient()) {
			// 컨트롤러 없이 띄우므로 permitAll 경로는 404 를 sendError 로 보낸다
			assertThat(client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode()).isEqualTo(404);
		}
	}

	@Configuration(proxyBeanMethods = false)
	@EnableAutoConfiguration(exclude = {DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class,
		DataJpaRepositoriesAutoConfiguration.class, FlywayAutoConfiguration.class})
	@Import({SecurityConfig.class, UseCaseAuthenticationProvider.class})
	static class WebOnly {
	}

}
