package com.example.demo.auth.adapter.in.security;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.auth.application.port.out.LoadUserCredentialsPort;
import com.example.demo.auth.application.port.out.LoadUserCredentialsPort.UserCredentials;
import com.example.demo.smoke.WithoutDatabaseTest;

@WithoutDatabaseTest
class SessionLoginTest {

	private static final String PROTECTED_PATH = "/v3/api-docs";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private LoadUserCredentialsPort loadUserCredentialsPort;

	@BeforeEach
	void setUp() {
		when(loadUserCredentialsPort.loadByUsername("alice"))
			.thenReturn(Optional.of(new UserCredentials(1L, "alice", passwordEncoder.encode("secret"))));
	}

	@Test
	void redirectsToLoginPageWithoutSession() throws Exception {
		mockMvc.perform(get(PROTECTED_PATH).accept(MediaType.TEXT_HTML))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/login"));
	}

	@Test
	void keepsAuthenticationInSessionUntilLogout() throws Exception {
		MockHttpSession session = (MockHttpSession)mockMvc.perform(formLogin().user("alice").password("secret"))
			.andExpect(authenticated().withUsername("alice"))
			.andReturn()
			.getRequest()
			.getSession(false);

		mockMvc.perform(get(PROTECTED_PATH).session(session)).andExpect(status().isOk());

		mockMvc.perform(post("/logout").session(session).with(csrf())).andExpect(unauthenticated());
		assertThat(session.isInvalid()).isTrue();
	}

	@Test
	void rejectsWrongPasswordAndUnknownUserTheSameWay() throws Exception {
		mockMvc.perform(formLogin().user("alice").password("wrong"))
			.andExpect(unauthenticated())
			.andExpect(redirectedUrl("/login?error"));
		mockMvc.perform(formLogin().user("nobody").password("secret"))
			.andExpect(unauthenticated())
			.andExpect(redirectedUrl("/login?error"));
	}

}
