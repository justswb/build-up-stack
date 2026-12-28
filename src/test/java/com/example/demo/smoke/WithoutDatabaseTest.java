package com.example.demo.smoke;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.example.demo.auth.application.port.out.CreateUserPort;
import com.example.demo.auth.application.port.out.LoadUserCredentialsPort;

/**
 * DB 없이 전체 컨텍스트를 띄우는 테스트. 영속성 어댑터는 목으로 대체한다.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(properties = "spring.autoconfigure.exclude="
	+ "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration")
@AutoConfigureMockMvc
@MockitoBean(types = {LoadUserCredentialsPort.class, CreateUserPort.class})
public @interface WithoutDatabaseTest {
}
