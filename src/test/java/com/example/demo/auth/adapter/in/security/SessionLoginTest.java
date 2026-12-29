package com.example.demo.auth.adapter.in.security;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.util.SerializationUtils;

import com.example.demo.auth.application.port.in.AuthenticateUserUseCase;
import com.example.demo.auth.application.port.in.AuthenticateUserUseCase.AuthenticatedUser;
import com.example.demo.auth.application.port.in.RegisterUserUseCase;

@WebMvcTest
@Import({SecurityConfig.class, UseCaseAuthenticationProvider.class})
class SessionLoginTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private AuthenticateUserUseCase authenticateUserUseCase;

	@MockitoBean
	private RegisterUserUseCase registerUserUseCase;

	@Test
	void logsInWithNewSessionIdAndKeepsNoPassword() throws Exception {
		givenAlice();
		MockHttpSession session = new MockHttpSession();
		String idBeforeLogin = session.getId();

		mockMvc.perform(login("password123").session(session).with(csrf()).with(request -> {
			// 유효한 세션 쿠키를 보낸 상황. 이 표시가 없으면 mock 요청에서는 세션 고정 방어가 실행되지 않는다
			request.setRequestedSessionIdValid(true);
			return request;
		}))
			.andExpect(status().is3xxRedirection())
			.andExpect(authenticated().withUsername("alice"));

		assertThat(session.getId()).isNotEqualTo(idBeforeLogin);
		SecurityContext context = (SecurityContext)session.getAttribute(
			HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
		assertThat(context.getAuthentication().getPrincipal()).isEqualTo(new SessionUser(1L, "alice"));
		assertThat(context.getAuthentication().getCredentials()).isNull();
		assertThat(SerializationUtils.serialize(context)).isNotEmpty();

		// 인증을 통과했으므로 매핑이 없는 경로는 404
		mockMvc.perform(get("/private").session(session)).andExpect(status().isNotFound());
	}

	@Test
	void rejectsWrongPassword() throws Exception {
		given(authenticateUserUseCase.authenticate("alice", "wrong-password")).willReturn(Optional.empty());

		mockMvc.perform(login("wrong-password").with(csrf()))
			.andExpect(redirectedUrl("/login?error"))
			.andExpect(unauthenticated());
	}

	@Test
	void rejectsLoginWithoutCsrfToken() throws Exception {
		mockMvc.perform(login("password123")).andExpect(status().isForbidden());

		then(authenticateUserUseCase).shouldHaveNoInteractions();
	}

	@Test
	void requiresAuthenticationForOtherPaths() throws Exception {
		mockMvc.perform(get("/private")).andExpect(redirectedUrl("/login"));
		mockMvc.perform(get("/api/users")).andExpect(redirectedUrl("/login"));
	}

	@Test
	void logsOutAndInvalidatesSession() throws Exception {
		givenAlice();
		MockHttpSession session = new MockHttpSession();
		mockMvc.perform(login("password123").session(session).with(csrf()));

		mockMvc.perform(post("/logout").session(session).with(csrf()))
			.andExpect(redirectedUrl("/login?logout"))
			.andExpect(unauthenticated());

		assertThat(session.isInvalid()).isTrue();
	}

	private void givenAlice() {
		given(authenticateUserUseCase.authenticate("alice", "password123"))
			.willReturn(Optional.of(new AuthenticatedUser(1L, "alice")));
	}

	private static MockHttpServletRequestBuilder login(String password) {
		return post("/login").param("username", "alice").param("password", password);
	}

}
