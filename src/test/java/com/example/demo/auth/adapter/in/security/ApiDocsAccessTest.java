package com.example.demo.auth.adapter.in.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.smoke.WithoutDatabaseTest;

@WithoutDatabaseTest
class ApiDocsAccessTest {

	@Autowired
	private MockMvc mockMvc;

	@ParameterizedTest
	@ValueSource(strings = {"/swagger-ui/index.html", "/v3/api-docs", "/v3/api-docs/swagger-config",
		"/v3/api-docs.yaml"})
	void opensApiDocsWithoutLogin(String path) throws Exception {
		mockMvc.perform(get(path)).andExpect(status().isOk());
	}

	@Test
	void redirectsToSwaggerUiWithoutLogin() throws Exception {
		mockMvc.perform(get("/swagger-ui.html"))
			.andExpect(status().isFound())
			.andExpect(redirectedUrl("/swagger-ui/index.html"));
	}

}
