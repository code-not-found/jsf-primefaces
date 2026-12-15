package com.codenotfound.primefaces;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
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
class SecurityTest {

  @LocalServerPort
  private int port;

  private WebDriver driver;

  @BeforeEach
  void setUp() {
    // Chrome without a window, so the test also runs on a build server
    ChromeOptions options = new ChromeOptions().addArguments("--headless");
    // after a login with a password that is known from data breaches, such as 1234, Chrome
    // shows a "Change your password" dialog, which blocks all clicks on the page
    options.setExperimentalOption("prefs",
        Map.of("profile.password_manager_leak_detection", false));
    driver = new ChromeDriver(options);
  }

  @AfterEach
  void tearDown() {
    driver.quit();
  }

  @Test
  void testPageRedirectsToLoginPage() {
    driver.get(url("/helloworld.xhtml"));

    assertThat(driver.getCurrentUrl()).isEqualTo(url("/login.xhtml"));
    assertThat(driver.getTitle()).isEqualTo("Login");
  }

  @Test
  void testUserSeesUserRoleAndGreeting() {
    driver.get(url("/helloworld.xhtml"));
    login("john.doe", "1234");

    assertThat(driver.getCurrentUrl()).startsWith(url("/helloworld.xhtml"));
    assertThat(driver.findElement(By.id("role")).getText()).isEqualTo("You have the USER role");

    driver.findElement(By.id("helloworld-form:greet")).click();
    By greeting = By.id("helloworld-form:greeting");
    new WebDriverWait(driver, Duration.ofSeconds(5))
        .until(ExpectedConditions.visibilityOfElementLocated(greeting));
    assertThat(driver.findElement(greeting).getText()).isEqualTo("Hello john.doe!");
  }

  @Test
  void testAdminSeesAdminRole() {
    driver.get(url("/"));
    login("jane.doe", "5678");

    assertThat(driver.getTitle()).isEqualTo("PrimeFaces Spring Security Example");
    assertThat(driver.findElement(By.id("role")).getText()).isEqualTo("You have the ADMIN role");
  }

  @Test
  void testWrongPasswordShowsError() {
    driver.get(url("/helloworld.xhtml"));
    login("john.doe", "wrong");

    assertThat(driver.getCurrentUrl()).isEqualTo(url("/login.xhtml?error"));
    assertThat(driver.findElement(By.id("error")).getText()).isEqualTo("Login failed!");
  }

  @Test
  void testLogout() {
    driver.get(url("/helloworld.xhtml"));
    login("john.doe", "1234");

    clickAndWaitForNextPage(By.id("helloworld-form:logout"));

    assertThat(driver.getCurrentUrl()).isEqualTo(url("/login.xhtml?logout"));
    assertThat(driver.findElement(By.id("logged-out")).getText())
        .isEqualTo("You have been logged out.");

    // the page needs a login again
    driver.get(url("/helloworld.xhtml"));
    assertThat(driver.getCurrentUrl()).isEqualTo(url("/login.xhtml"));
  }

  private void login(String userName, String password) {
    driver.findElement(By.id("username")).sendKeys(userName);
    driver.findElement(By.id("password")).sendKeys(password);
    clickAndWaitForNextPage(By.id("login"));
  }

  /** Clicks a button that submits a form, and waits until the browser has loaded the next page. */
  private void clickAndWaitForNextPage(By button) {
    WebElement element = driver.findElement(button);
    element.click();
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    // the old page is gone...
    wait.until(ExpectedConditions.stalenessOf(element));
    // ...and the new one is loaded, with the scripts that set up the PrimeFaces components
    wait.until(d -> "complete".equals(
        ((JavascriptExecutor) d).executeScript("return document.readyState")));
  }

  private String url(String path) {
    return "http://localhost:" + port + path;
  }
}
