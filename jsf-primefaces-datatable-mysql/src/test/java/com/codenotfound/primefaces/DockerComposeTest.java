package com.codenotfound.primefaces;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.junit.jupiter.Testcontainers;

// Spring Boot ignores compose.yaml in tests unless we ask for it
@SpringBootTest(properties = "spring.docker.compose.skip.in-tests=false")
// skip the test instead of failing it when Docker isn't available
@Testcontainers(disabledWithoutDocker = true)
class DockerComposeTest {

  @Autowired
  private JdbcClient jdbcClient;

  @Autowired
  private CarRepository carRepository;

  @Test
  void testApplicationUsesMySqlOfComposeFile() {
    assertThat(jdbcClient.sql("SELECT VERSION()").query(String.class).single()).startsWith("9.7");
    assertThat(carRepository.count()).isEqualTo(10);
  }
}
