package com.codenotfound.primefaces;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

// the test doesn't use the Chrome DevTools Protocol, so hide the warning that Selenium has no
// DevTools support for the installed Chrome version
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
    properties = "logging.level.org.openqa.selenium.devtools=ERROR")
class ThemeTest {

  @LocalServerPort
  private int port;

  private WebDriver driver;

  @BeforeEach
  void setUp() {
    // Chrome without a window, so the test also runs on a build server
    driver = new ChromeDriver(new ChromeOptions().addArguments("--headless"));
    driver.get("http://localhost:" + port + "/helloworld.xhtml");
  }

  @AfterEach
  void tearDown() {
    driver.quit();
  }

  @Test
  void testThemeStylesheetIsLoaded() {
    assertThat(driver.findElements(By.cssSelector("link[rel=stylesheet]")))
        .anySatisfy(link -> assertThat(link.getDomAttribute("href"))
            .contains("theme.css").contains("ln=primefaces-bootstrap4-blue-light"));
  }

  @Test
  void testButtonHasBootstrapColor() {
    // #007bff, the primary color of Bootstrap 4
    assertThat(driver.findElement(By.id("helloworld-form:submit")).getCssValue("background-color"))
        .isEqualTo("rgba(0, 123, 255, 1)");
  }
}
