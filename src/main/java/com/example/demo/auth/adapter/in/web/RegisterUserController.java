package com.example.demo.auth.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.auth.application.port.in.RegisterUserUseCase;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
class RegisterUserController {

	private final RegisterUserUseCase registerUserUseCase;

	@PostMapping("/api/users")
	ResponseEntity<RegisterUserResponse> register(
		@Valid
		@RequestBody
		RegisterUserRequest request) {
		return registerUserUseCase.register(request.username(), request.password())
			.map(user -> new RegisterUserResponse(user.id(), user.username()))
			.map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response))
			.orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).build());
	}

	record RegisterUserRequest(
		@NotBlank @Size(max = 50) String username,
		@NotNull @Size(min = 8, max = 64) String password) {
	}

	record RegisterUserResponse(Long id, String username) {
	}

}
