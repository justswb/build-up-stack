package com.example.demo.auth.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.auth.application.port.in.RegisterUserUseCase;

import jakarta.validation.Valid;

@RestController
class UserRegistrationController {

	private final RegisterUserUseCase registerUserUseCase;

	UserRegistrationController(RegisterUserUseCase registerUserUseCase) {
		this.registerUserUseCase = registerUserUseCase;
	}

	// BindingResult 를 받지 않으면 거절된 값(비밀번호 원문)이 담긴 예외가 WARN 로그에 남는다
	@PostMapping(path = "/api/users", consumes = MediaType.APPLICATION_JSON_VALUE)
	ResponseEntity<SignUpResponse> signUp(
		@Valid
		@RequestBody
		SignUpRequest request, BindingResult bindingResult) {
		if (bindingResult.hasErrors()) {
			return ResponseEntity.badRequest().build();
		}
		return registerUserUseCase.register(request.username(), request.password())
			.map(user -> ResponseEntity.status(HttpStatus.CREATED)
				.body(new SignUpResponse(user.id(), user.username())))
			.orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).build());
	}

	// JSON 파싱 오류 메시지에는 입력 일부가 섞일 수 있어 기본 처리(WARN 로그)에 맡기지 않는다
	@ExceptionHandler(HttpMessageNotReadableException.class)
	ResponseEntity<Void> handleUnreadableBody() {
		return ResponseEntity.badRequest().build();
	}

}
