package com.codenotfound.primefaces;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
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
class LoginFilterTest {

  @LocalServerPort
  private int port;

  private WebDriver driver;

  private WebDriverWait wait;

  @BeforeEach
  void setUp() {
    // Chrome without a window, so the test also runs on a build server
    ChromeOptions options = new ChromeOptions().addArguments("--headless");
    // after a login with a password that is known from data breaches, such as 1234, Chrome
    // shows a "Change your password" dialog, which blocks all clicks on the page
    options.setExperimentalOption("prefs",
        Map.of("profile.password_manager_leak_detection", false));
    driver = new ChromeDriver(options);
    wait = new WebDriverWait(driver, Duration.ofSeconds(5));
  }

  @AfterEach
  void tearDown() {
    driver.quit();
  }

  @Test
  void testSecuredPageRedirectsToLoginPage() {
    driver.get(url("/secured/home.xhtml"));

    assertThat(driver.getCurrentUrl()).isEqualTo(url("/login.xhtml"));
  }

  @Test
  void testLogin() {
    login("john.doe", "1234");
    wait.until(ExpectedConditions.urlToBe(url("/secured/home.xhtml")));

    assertThat(driver.findElement(By.id("home-form:welcome-message")).getText())
        .isEqualTo("Welcome, John Doe!");
  }

  @Test
  void testLoginFailed() {
    login("john.doe", "wrong");

    By summary = By.className("ui-messages-warn-summary");
    wait.until(ExpectedConditions.visibilityOfElementLocated(summary));
    assertThat(driver.findElement(summary).getText()).isEqualTo("Login failed");
    assertThat(driver.getCurrentUrl()).isEqualTo(url("/login.xhtml"));
  }

  @Test
  void testLoginPageSendsLoggedInUserHome() {
    login("john.doe", "1234");
    wait.until(ExpectedConditions.urlToBe(url("/secured/home.xhtml")));

    driver.get(url("/login.xhtml"));

    assertThat(driver.getCurrentUrl()).isEqualTo(url("/secured/home.xhtml"));
  }

  @Test
  void testUnsecuredPageNeedsNoLogin() {
    driver.get(url("/unsecured.xhtml"));

    assertThat(driver.findElement(By.id("unsecured")).getText())
        .contains("This page is not secured");
  }

  @Test
  void testLogout() {
    login("john.doe", "1234");
    wait.until(ExpectedConditions.urlToBe(url("/secured/home.xhtml")));

    driver.findElement(By.id("home-form:logout")).click();
    wait.until(ExpectedConditions.urlToBe(url("/logout.xhtml")));

    // the home page needs a login again
    driver.get(url("/secured/home.xhtml"));
    assertThat(driver.getCurrentUrl()).isEqualTo(url("/login.xhtml"));
  }

  @Test
  void testAjaxRequestWithoutSessionRedirectsToLoginPage() {
    login("john.doe", "1234");
    wait.until(ExpectedConditions.urlToBe(url("/secured/home.xhtml")));

    // without the session cookie, the server no longer knows the user, as after a session timeout
    driver.manage().deleteAllCookies();
    driver.findElement(By.id("home-form:logout")).click();

    wait.until(ExpectedConditions.urlToBe(url("/login.xhtml")));
    assertThat(driver.getTitle()).isEqualTo("Login");
  }

  private void login(String userName, String password) {
    driver.get(url("/login.xhtml"));
    driver.findElement(By.id("login-form:user-name")).sendKeys(userName);
    driver.findElement(By.id("login-form:password")).sendKeys(password);
    driver.findElement(By.id("login-form:login")).click();
  }

  private String url(String path) {
    return "http://localhost:" + port + path;
  }
}
