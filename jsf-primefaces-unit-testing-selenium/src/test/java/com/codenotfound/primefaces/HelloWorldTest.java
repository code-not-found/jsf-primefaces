package com.codenotfound.primefaces;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

// the test doesn't use the Chrome DevTools Protocol, so hide the warning that Selenium has no
// DevTools support for the installed Chrome version
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
    properties = "logging.level.org.openqa.selenium.devtools=ERROR")
class HelloWorldTest {

  @RegisterExtension
  private final ChromeExtension chrome = new ChromeExtension();

  @LocalServerPort
  private int port;

  private HelloWorldPage page;

  @BeforeEach
  void openPage() {
    page = HelloWorldPage.open(chrome.driver(), "http://localhost:" + port);
  }

  @Test
  void testPageShowsDefaultNames() {
    assertThat(page.getFirstName()).isEqualTo("John");
    assertThat(page.getLastName()).isEqualTo("Doe");
  }

  @Test
  void testGreetingWithDefaultNames() {
    assertThat(page.submit()).isEqualTo("Hello John Doe!");
  }

  @Test
  void testGreetingWithOtherNames() {
    assertThat(page.enterName("Jane", "Roe").submit()).isEqualTo("Hello Jane Roe!");
  }
}
