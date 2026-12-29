package com.example.demo.auth.adapter.in.web;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.example.demo.auth.adapter.in.security.SecurityConfig;
import com.example.demo.auth.adapter.in.security.UseCaseAuthenticationProvider;
import com.example.demo.auth.application.port.in.AuthenticateUserUseCase;
import com.example.demo.auth.application.port.in.RegisterUserUseCase;
import com.example.demo.auth.application.port.in.RegisterUserUseCase.RegisteredUser;

@WebMvcTest(UserRegistrationController.class)
@Import({SecurityConfig.class, UseCaseAuthenticationProvider.class})
@ExtendWith(OutputCaptureExtension.class)
class UserRegistrationControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private RegisterUserUseCase registerUserUseCase;

	@MockitoBean
	private AuthenticateUserUseCase authenticateUserUseCase;

	@Test
	void registersUserWithoutLoginOrCsrfToken() throws Exception {
		given(registerUserUseCase.register("alice", "password123"))
			.willReturn(Optional.of(new RegisteredUser(1L, "alice")));

		signUp(json("alice", "password123"))
			.andExpect(status().isCreated())
			.andExpect(content().json("{\"id\":1,\"username\":\"alice\"}", JsonCompareMode.STRICT));
	}

	@Test
	void returnsConflictForTakenUsername() throws Exception {
		given(registerUserUseCase.register("alice", "password123")).willReturn(Optional.empty());

		signUp(json("alice", "password123")).andExpect(status().isConflict());
	}

	static String[] acceptedBodies() {
		return new String[] {
			json("a".repeat(50), "a".repeat(8)),
			// 보조 문자 50개: UTF-16 길이는 100
			json("😀".repeat(50), "a".repeat(72)),
			// 한글 24자 = UTF-8 72바이트
			json("alice", "가".repeat(24))
		};
	}

	@ParameterizedTest
	@MethodSource("acceptedBodies")
	void acceptsBoundaryValues(String body) throws Exception {
		given(registerUserUseCase.register(anyString(), anyString()))
			.willReturn(Optional.of(new RegisteredUser(1L, "alice")));

		signUp(body).andExpect(status().isCreated());
	}

	static String[] rejectedBodies() {
		return new String[] {
			json(" ", "password123"),
			json("a".repeat(51), "password123"),
			json("alice", "secret7"),
			// 4개 문자이지만 UTF-16 길이는 8
			json("alice", "😀".repeat(4)),
			json("alice", "s".repeat(73)),
			json("alice", "가".repeat(25)),
			"{\"password\":\"password123\"}",
			"{\"username\":\"alice\"}",
			"{\"username\":\"alice\",\"password\":",
			""
		};
	}

	@ParameterizedTest
	@MethodSource("rejectedBodies")
	void rejectsInvalidBody(String body) throws Exception {
		signUp(body).andExpect(status().isBadRequest()).andExpect(content().string(""));

		then(registerUserUseCase).shouldHaveNoInteractions();
	}

	@Test
	void doesNotLogRejectedPassword(CapturedOutput output) throws Exception {
		signUp(json("alice", "Zq9!x")).andExpect(status().isBadRequest());
		signUp("{\"username\":\"alice\",\"password\":Zq9unquoted}").andExpect(status().isBadRequest());

		assertThat(output).doesNotContain("Zq9!x", "Zq9unquoted");
	}

	@Test
	void rejectsFormEncodedSignUp() throws Exception {
		mockMvc.perform(post("/api/users")
			.contentType(MediaType.APPLICATION_FORM_URLENCODED)
			.param("username", "alice")
			.param("password", "password123"))
			.andExpect(status().isUnsupportedMediaType());

		then(registerUserUseCase).shouldHaveNoInteractions();
	}

	private ResultActions signUp(String body) throws Exception {
		return mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(body));
	}

	private static String json(String username, String password) {
		return "{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password);
	}

}
