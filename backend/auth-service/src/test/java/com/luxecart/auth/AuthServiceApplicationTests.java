package com.luxecart.auth;

import com.luxecart.auth.entity.Role;
import com.luxecart.auth.repository.RoleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.config.import=optional:configserver:http://localhost:8888",
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:luxecart_auth;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "luxecart.jwt.secret=unit-test-secret-key-minimum-256-bits-long-for-hs256-signing-key",
        "luxecart.jwt.access-token-expiration-ms=60000",
        "luxecart.jwt.refresh-token-expiration-ms=120000"
})
class AuthServiceApplicationTests {

    @Autowired
    private RoleRepository roleRepository;

    @Test
    void contextLoads() {
        roleRepository.save(Role.builder().name("ROLE_USER").build());
        roleRepository.save(Role.builder().name("ROLE_ADMIN").build());
    }
}
