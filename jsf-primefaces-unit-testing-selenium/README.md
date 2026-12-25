# PrimeFaces Selenium Testing Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jsf-primefaces-unit-testing-selenium/)._

This guide walks you through the process of testing [PrimeFaces](https://www.primefaces.org/) pages with [Selenium](https://www.selenium.dev/), in a way that stays readable when the number of tests grows: a page object that hides the details of the page, and a JUnit extension that starts the browser and saves a screenshot when a test fails. It builds on the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md), whose test explains the basics of Selenium.

## What You Will Build

You will build tests for the Hello World page that only talk about what a user does and sees: open the page, enter a name, submit it and read the greeting. The details, such as the ids of the elements and the wait for the Ajax update, are in one page object class.

## What You Need

* About 8 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Google Chrome. If it is not installed, Selenium downloads a Chrome for Testing build.
* Nothing else: the Maven wrapper downloads Maven for you and the application runs on an embedded Tomcat.

> [!TIP]
> If you want to learn more about PrimeFaces, head over to the [PrimeFaces tutorials page](../README.md).

## What is a Page Object?

A [page object](https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/) is a class that represents a page of the application in the tests. It offers the things a user can do on the page as methods, such as `enterName()` and `submit()`, and it is the only place that knows how the page is built: the ids of the elements, and how long to wait for an Ajax update.

The tests then use these methods instead of Selenium calls. When the page changes, for example when an id changes, you only change the page object, not every test. As the Selenium documentation advises, the page object [doesn't make assertions](https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/#assertions-in-page-objects): it returns what the page shows, and the test checks it.

## General Project Overview

Tools used:

* Maven 3.10 (provided by the Maven wrapper)
* Spring Boot 4.2
* JoinFaces 6.2
* PrimeFaces 16.0 (managed by JoinFaces)
* Selenium 4.51 (managed by Spring Boot)
* Java 25

Our project has the following directory structure:

```text
jsf-primefaces-unit-testing-selenium
├── .mvn/wrapper/maven-wrapper.properties
├── images
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src
    ├── main
    │   ├── java/com/codenotfound/primefaces
    │   │   ├── HelloWorld.java
    │   │   └── SpringPrimeFacesApplication.java
    │   └── resources
    │       ├── META-INF/resources
    │       │   └── helloworld.xhtml
    │       └── application.yml
    └── test
        └── java/com/codenotfound/primefaces
            ├── ChromeExtension.java
            ├── HelloWorldPage.java
            └── HelloWorldTest.java
```

The application, the `pom.xml` and the `src/main` folder are the ones of the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md), which explains them. The page has a form with a first name and a last name, which start as `John` and `Doe`, and a `Submit` button that shows a greeting in a dialog. Only the tests are new.

## Create the Page Object

The `HelloWorldPage` class represents the Hello World page:

```java
package com.codenotfound.primefaces;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** The Hello World page, as the tests see it. Only this class knows the ids of the elements. */
public class HelloWorldPage {

  private static final By FIRST_NAME = By.id("helloworld-form:first-name");
  private static final By LAST_NAME = By.id("helloworld-form:last-name");
  private static final By SUBMIT = By.id("helloworld-form:submit");
  private static final By GREETING = By.id("helloworld-form:greeting");

  private final WebDriver driver;

  private HelloWorldPage(WebDriver driver) {
    this.driver = driver;
  }

  public static HelloWorldPage open(WebDriver driver, String baseUrl) {
    driver.get(baseUrl + "/helloworld.xhtml");
    return new HelloWorldPage(driver);
  }

  public String getFirstName() {
    return driver.findElement(FIRST_NAME).getDomProperty("value");
  }

  public String getLastName() {
    return driver.findElement(LAST_NAME).getDomProperty("value");
  }

  public HelloWorldPage enterName(String firstName, String lastName) {
    type(FIRST_NAME, firstName);
    type(LAST_NAME, lastName);
    return this;
  }

  /** Clicks Submit and returns the greeting, as soon as the dialog shows it. */
  public String submit() {
    driver.findElement(SUBMIT).click();
    return new WebDriverWait(driver, Duration.ofSeconds(5))
        .until(ExpectedConditions.visibilityOfElementLocated(GREETING))
        .getText();
  }

  private void type(By field, String text) {
    WebElement input = driver.findElement(field);
    input.clear();
    input.sendKeys(text);
  }
}
```

* The `By` constants are the [locators](https://www.selenium.dev/documentation/webdriver/elements/locators/) of the elements. They are the only place in the tests with the ids of the page.
* The constructor is private. A test gets a page object from `open()`, which loads the page in the browser. That way, a `HelloWorldPage` always belongs to a page that the browser shows.
* `getFirstName()` and `getLastName()` return the value of the input fields. `getDomProperty("value")` reads what the field contains now, also after the user typed in it.
* `enterName()` types a name in both fields. It returns the page object itself, so the test can chain it: `page.enterName("Jane", "Roe").submit()`.
* `submit()` clicks the button and waits until the dialog shows the greeting. The greeting is updated with an Ajax request, so the test would read the text too early without the wait. The tests don't need to know that.

> [!NOTE]
> Older Selenium tutorials, also the previous version of this one, use `PageFactory` and `@FindBy` fields to create page objects. The Selenium documentation lists [`PageFactory`](https://www.selenium.dev/documentation/legacy/selenium_2/page_factory/) under its legacy APIs. Plain `By` locators are simpler: there are no fields to initialize again after the page changed.

## Start the Browser with a JUnit Extension

Every test needs a browser, and a [fresh browser for each test](https://www.selenium.dev/documentation/test_practices/encouraged/fresh_browser_per_test/) keeps the tests independent of each other. The `ChromeExtension` is a [JUnit extension](https://docs.junit.org/current/extensions/registering-extensions.html#registration-programmatic) that does this, so the test classes don't need any setup code for the browser:

```java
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
```

* `beforeEach()` starts a headless Chrome before each test. The fixed window size makes the page, and the screenshots, look the same on every machine.
* `afterTestExecution()` runs right after the test method, while the browser still shows the page on which the test ended. When the test failed, `getExecutionException()` contains the error, and the extension saves a screenshot in `target/screenshots`, named after the test class and method.
* `afterEach()` quits the browser after the `@AfterEach` methods of the test.

The JUnit documentation shows the [order of the callbacks](https://docs.junit.org/current/extensions/relative-execution-order-of-user-code-and-extensions.html). `afterTestExecution()` is the last one before the `@AfterEach` methods, which is why the screenshot is taken there. A `TestWatcher`, the other extension that knows whether a test failed, is too late: when we tried it, its `testSuccessful()` ran after `afterEach()`, when the browser was already closed.

## Write the Tests

The `HelloWorldTest` registers the extension with `@RegisterExtension`, opens the page before each test, and then only uses the page object:

```java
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
```

* `@RegisterExtension` on a field registers an extension object that the test can use, here to get the browser with `chrome.driver()`. JUnit creates a new test instance, and so a new extension, for each test.
* The extension starts the browser before the `@BeforeEach` methods, so `openPage()` can use it.
* Each test reads as what a user does and sees. There are no ids or waits in the test class.

To see the screenshot on failure, we made `testGreetingWithOtherNames()` fail by expecting `Hello Jane Doe!`. The test failed with `expected: "Hello Jane Doe!" but was: "Hello Jane Roe!"`, and the extension saved `target/screenshots/HelloWorldTest-testGreetingWithOtherNames.png`:

![Screenshot of the failed test](images/failed-test-screenshot.png)

To run the tests, execute the following command (on Windows, use `mvnw` instead of `./mvnw`):

```bash
./mvnw test
```

The result is a successful build:

```text
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v4.2.1)
2026-12-15T12:11:11.104+01:00  INFO 20040 --- [           main] c.c.primefaces.HelloWorldTest            : Starting HelloWorldTest using Java 25.0.5.1 with PID 20040 (started by CodeNotFound in D:\repos\jsf-primefaces\jsf-primefaces-unit-testing-selenium)
2026-12-15T12:11:11.106+01:00  INFO 20040 --- [           main] c.c.primefaces.HelloWorldTest            : No active profile set, falling back to 1 default profile: "default"
2026-12-15T12:11:16.571+01:00  INFO 20040 --- [           main] c.c.primefaces.HelloWorldTest            : Started HelloWorldTest in 5.679 seconds (process running for 6.498)
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 10.04 s -- in com.codenotfound.primefaces.HelloWorldTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

> [!TIP]
> To watch the browser while a test runs, remove the `--headless` argument in the `ChromeExtension`. Chrome then opens a window for each test.

In this tutorial you learned how to write readable Selenium tests for PrimeFaces pages with a page object, and how a JUnit extension starts the browser for each test and saves a screenshot when a test fails.

The next tutorial, the [PrimeFaces Spring Boot WAR on Apache Tomcat Example](../jsf-primefaces-standalone-tomcat/README.md), shows how to deploy a PrimeFaces Spring Boot application as a WAR file on an external Apache Tomcat.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jsf-primefaces/issues).
