package com.example.demo.auth.application.port.out;

/**
 * 비밀번호를 저장용 해시로 변환하는 포트.
 */
public interface EncodePasswordPort {

	String encode(String rawPassword);

}
