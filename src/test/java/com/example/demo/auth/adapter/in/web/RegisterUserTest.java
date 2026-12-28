package com.example.demo.auth.adapter.in.web;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.example.demo.auth.application.port.out.CreateUserPort;
import com.example.demo.smoke.WithoutDatabaseTest;

@WithoutDatabaseTest
@ExtendWith(OutputCaptureExtension.class)
class RegisterUserTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private CreateUserPort createUserPort;

	@Test
	void registersWithoutLoginAndStoresEncodedPassword() throws Exception {
		when(createUserPort.create(eq("alice"), anyString())).thenReturn(Optional.of(1L));

		register("alice", "secret123")
			.andExpect(status().isCreated())
			.andExpect(content().json("{\"id\":1,\"username\":\"alice\"}"))
			.andExpect(jsonPath("$.password").doesNotExist());

		ArgumentCaptor<String> encoded = ArgumentCaptor.forClass(String.class);
		verify(createUserPort).create(eq("alice"), encoded.capture());
		assertThat(passwordEncoder.matches("secret123", encoded.getValue())).isTrue();
	}

	@Test
	void respondsConflictWhenUsernameIsTaken() throws Exception {
		when(createUserPort.create(anyString(), anyString())).thenReturn(Optional.empty());

		register("alice", "secret123").andExpect(status().isConflict());
	}

	@ParameterizedTest
	@CsvSource({"' ', secret123", "alice, short12"})
	void rejectsInvalidInput(String username, String password) throws Exception {
		register(username, password).andExpect(status().isBadRequest());

		verifyNoInteractions(createUserPort);
	}

	@Test
	void doesNotLogRejectedPassword(CapturedOutput output) throws Exception {
		register("alice", "leak-me").andExpect(status().isBadRequest());

		assertThat(output).doesNotContain("leak-me");
	}

	private ResultActions register(String username, String password) throws Exception {
		return mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
			.content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password)));
	}

}
