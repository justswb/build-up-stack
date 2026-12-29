package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// DB 없이 컨텍스트를 띄운다. 기동 중 접속하는 Flyway, 스키마 검증, JDBC 메타데이터 조회를 끈다.
@SpringBootTest(properties = {
	"spring.flyway.enabled=false",
	"spring.jpa.hibernate.ddl-auto=none",
	"spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect",
	"spring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false"
})
class DemoApplicationTests {

	@Test
	void contextLoads() {
	}

}
