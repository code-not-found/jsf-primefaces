package com.codenotfound.primefaces;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;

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
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

// the test doesn't use the Chrome DevTools Protocol, so hide the warning that Selenium has no
// DevTools support for the installed Chrome version
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
    properties = "logging.level.org.openqa.selenium.devtools=ERROR")
// skip the test instead of failing it when Docker isn't available
@Testcontainers(disabledWithoutDocker = true)
class CarsViewTest {

  // a new MySQL database in Docker, started before the application context
  @Container
  @ServiceConnection
  static MySQLContainer mysql = new MySQLContainer("mysql:9.7");

  private static final String ROWS = "[id='cars-form:cars_data'] > tr";
  private static final int YEAR = 2;
  private static final int BRAND = 3;

  @LocalServerPort
  private int port;

  private WebDriver driver;

  @BeforeEach
  void setUp() {
    // Chrome without a window, so the test also runs on a build server
    driver = new ChromeDriver(new ChromeOptions().addArguments("--headless"));
    driver.get("http://localhost:" + port + "/cars.xhtml");
  }

  @AfterEach
  void tearDown() {
    driver.quit();
  }

  @Test
  void testFirstPageShowsFiveCars() {
    assertThat(column(BRAND)).containsExactly("Audi", "Fiat", "Mercedes", "Fiat", "Renault");
  }

  @Test
  void testNextPageShowsTheOtherCars() {
    updateTable(() -> driver.findElement(By.cssSelector(".ui-paginator-next")).click());

    assertThat(column(BRAND)).containsExactly("Renault", "Renault", "BMW", "Fiat", "Renault");
  }

  @Test
  void testFilterByBrand() {
    updateTable(() -> driver.findElement(By.id("cars-form:cars:brand:filter")).sendKeys("Renault"));

    assertThat(column(BRAND)).containsOnly("Renault");
    assertThat(column(YEAR)).containsExactly("1997", "1967", "1986", "1972");
  }

  @Test
  void testSortByYear() {
    updateTable(() -> driver.findElement(By.id("cars-form:cars:year")).click());

    assertThat(column(YEAR)).containsExactly("1962", "1967", "1970", "1972", "1986");
  }

  /** The texts of a column of the rows on the current page (1 is the first column). */
  private List<String> column(int index) {
    return driver.findElements(By.cssSelector(ROWS + " > td:nth-child(" + index + ")")).stream()
        .map(WebElement::getText).toList();
  }

  /** Runs the action and waits until the table rows are replaced by the Ajax update. */
  private void updateTable(Runnable action) {
    WebElement firstRow = driver.findElement(By.cssSelector(ROWS));
    action.run();
    new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(firstRow));
  }
}
