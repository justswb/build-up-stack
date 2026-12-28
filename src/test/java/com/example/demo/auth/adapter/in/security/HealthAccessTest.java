package com.example.demo.auth.adapter.in.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.smoke.WithoutDatabaseTest;

@WithoutDatabaseTest
class HealthAccessTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void opensOnlyHealthStatusWithoutLogin() throws Exception {
		mockMvc.perform(get("/actuator/health"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("UP"))
			.andExpect(jsonPath("$.components").doesNotExist());
	}

	@Test
	void keepsOtherActuatorPathsProtected() throws Exception {
		mockMvc.perform(get("/actuator")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
	}

}
