package com.codenotfound.primefaces;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

class HelloWorldIT {

  // the URL of the application on Open Liberty: Liberty dev mode passes on the HTTP port of the
  // server, ./mvnw verify the whole URL through the Failsafe plugin (see pom.xml)
  private static final String APP_URL = System.getProperty("liberty.http.port") != null
      ? "http://localhost:" + System.getProperty("liberty.http.port") + "/jsf-primefaces-open-liberty"
      : System.getProperty("app.url");

  // a field, as Java only keeps the level of a logger as long as the logger is referenced
  private static final Logger DEVTOOLS_LOGGER = Logger.getLogger("org.openqa.selenium.devtools");

  private WebDriver driver;

  @BeforeAll
  static void hideDevToolsWarning() {
    // the test doesn't use the Chrome DevTools Protocol, so hide the warning that Selenium has
    // no DevTools support for the installed Chrome version
    DEVTOOLS_LOGGER.setLevel(Level.SEVERE);
  }

  @BeforeEach
  void setUp() {
    // Chrome without a window, so the test also runs on a build server
    driver = new ChromeDriver(new ChromeOptions().addArguments("--headless"));
    // the root URL, which shows the welcome page
    driver.get(APP_URL + "/");
  }

  @AfterEach
  void tearDown() {
    driver.quit();
  }

  @Test
  void testShowGreeting() {
    WebElement firstName = driver.findElement(By.id("helloworld-form:first-name"));
    firstName.clear();
    firstName.sendKeys("Jane");
    driver.findElement(By.id("helloworld-form:submit")).click();

    WebElement greeting = new WebDriverWait(driver, Duration.ofSeconds(5))
        .until(ExpectedConditions.visibilityOfElementLocated(By.id("helloworld-form:greeting")));
    assertThat(greeting.getText()).isEqualTo("Hello Jane Doe!");
  }
}
