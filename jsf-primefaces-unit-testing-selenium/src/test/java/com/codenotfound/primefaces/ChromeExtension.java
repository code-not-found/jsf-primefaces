package com.codenotfound.primefaces;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/** Starts a headless Chrome for each test, and saves a screenshot when the test fails. */
public class ChromeExtension
    implements BeforeEachCallback, AfterTestExecutionCallback, AfterEachCallback {

  private static final Path SCREENSHOTS = Path.of("target", "screenshots");

  private ChromeDriver driver;

  public WebDriver driver() {
    return driver;
  }

  @Override
  public void beforeEach(ExtensionContext context) {
    // Chrome without a window, so the test also runs on a build server, with a fixed size, so
    // that the page looks the same everywhere
    driver = new ChromeDriver(
        new ChromeOptions().addArguments("--headless", "--window-size=1280,800"));
  }

  @Override
  public void afterTestExecution(ExtensionContext context) throws IOException {
    // runs right after the test method, while the browser still shows the page
    if (context.getExecutionException().isPresent()) {
      Files.createDirectories(SCREENSHOTS);
      Path screenshot = SCREENSHOTS.resolve(
          context.getRequiredTestClass().getSimpleName() + "-"
              + context.getRequiredTestMethod().getName() + ".png");
      Files.copy(driver.getScreenshotAs(OutputType.FILE).toPath(), screenshot,
          StandardCopyOption.REPLACE_EXISTING);
    }
  }

  @Override
  public void afterEach(ExtensionContext context) {
    driver.quit();
  }
}
