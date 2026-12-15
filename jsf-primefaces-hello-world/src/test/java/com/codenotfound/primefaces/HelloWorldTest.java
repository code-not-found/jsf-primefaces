package com.codenotfound.primefaces;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

// the test doesn't use the Chrome DevTools Protocol, so hide the warning that Selenium has no
// DevTools support for the installed Chrome version
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
    properties = "logging.level.org.openqa.selenium.devtools=ERROR")
class HelloWorldTest {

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
  void testShowGreeting() {
    enter("helloworld-form:first-name", "Jane");
    enter("helloworld-form:last-name", "Doe");
    driver.findElement(By.id("helloworld-form:submit")).click();

    WebElement greeting = new WebDriverWait(driver, Duration.ofSeconds(5))
        .until(ExpectedConditions.visibilityOfElementLocated(By.id("helloworld-form:greeting")));
    assertThat(greeting.getText()).isEqualTo("Hello Jane Doe!");
  }

  @Test
  void testNewRequestStartsWithDefaultNames() {
    enter("helloworld-form:first-name", "Jane");
    driver.findElement(By.id("helloworld-form:submit")).click();
    new WebDriverWait(driver, Duration.ofSeconds(5)).until(
        ExpectedConditions.visibilityOfElementLocated(By.id("helloworld-form:greeting")));

    driver.navigate().refresh();

    assertThat(driver.findElement(By.id("helloworld-form:first-name")).getDomProperty("value"))
        .isEqualTo("John");
  }

  private void enter(String id, String text) {
    WebElement input = driver.findElement(By.id(id));
    input.clear();
    input.sendKeys(text);
  }
}
