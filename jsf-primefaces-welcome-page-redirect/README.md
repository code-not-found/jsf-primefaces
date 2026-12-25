# PrimeFaces Welcome Page Redirect Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jsf-primefaces-welcome-page-redirect/)._

This guide walks you through the process of showing a [PrimeFaces](https://www.primefaces.org/) page when a user opens the root URL of a Spring Boot application, such as `http://localhost:8080/`. It builds on the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md).

## What You Will Build

You will take the Hello World application and make its page the **welcome page**, so that the root URL shows the greeting form instead of a `404 Not Found` error. An automated test opens the root URL in a headless Chrome browser and checks that the form is shown and works.

## What You Need

* About 6 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Google Chrome, for the test. If it is not installed, Selenium downloads a Chrome for Testing build.
* Nothing else: the Maven wrapper downloads Maven for you and the application runs on an embedded Tomcat.

> [!TIP]
> If you want to learn more about PrimeFaces, head over to the [PrimeFaces tutorials page](../README.md).

## What is a Welcome File?

When a request comes in for a directory, such as the root `/`, a servlet container looks for a **welcome file** in that directory and serves it. This is defined in the [Jakarta Servlet specification](https://jakarta.ee/specifications/servlet/6.1/jakarta-servlet-spec-6.1#welcome-files). A classic web application lists its welcome files in the `web.xml`:

<!-- readme-check: skip -->
```xml
<welcome-file-list>
  <welcome-file>helloworld.xhtml</welcome-file>
</welcome-file-list>
```

A Spring Boot application that runs on an embedded server has no `web.xml`. Spring Boot itself has a [welcome page feature](https://docs.spring.io/spring-boot/reference/web/servlet.html#web.servlet.spring-mvc.welcome-page), but it is part of Spring MVC and only looks for an `index.html` file or an `index` template. It doesn't know about Faces pages. And even a page called `index.xhtml` isn't shown at the root URL, as the embedded Tomcat has no Faces pages in its list of welcome files. So we add the welcome file to the embedded Tomcat ourselves.

## General Project Overview

Tools used:

* Maven 3.10 (provided by the Maven wrapper)
* Spring Boot 4.2
* JoinFaces 6.2
* PrimeFaces 16.0 (managed by JoinFaces)
* Java 25

Our project has the following directory structure. It is a copy of the Hello World example, with an extra `WelcomePageConfig` class and a different test.

```text
jsf-primefaces-welcome-page-redirect
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src
    ├── main
    │   ├── java/com/codenotfound/primefaces
    │   │   ├── HelloWorld.java
    │   │   ├── SpringPrimeFacesApplication.java
    │   │   └── WelcomePageConfig.java
    │   └── resources
    │       ├── META-INF/resources
    │       │   └── helloworld.xhtml
    │       └── application.yml
    └── test
        └── java/com/codenotfound/primefaces
            └── WelcomePageTest.java
```

The `pom.xml`, the `HelloWorld` bean, the `helloworld.xhtml` page and the `application.yml` are the same as in the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md), which explains them.

## Add the Welcome File to the Embedded Tomcat

Spring Boot creates the embedded Tomcat with a `TomcatServletWebServerFactory`. Before the server starts, Spring Boot passes the factory to every [`WebServerFactoryCustomizer`](https://docs.spring.io/spring-boot/reference/web/servlet.html#web.servlet.embedded-container.customizing.programmatic) bean, so we can change the server in code.

Create a `WelcomePageConfig` class, annotated with `@Configuration`, with a `welcomePage()` bean method that returns such a customizer. It registers a context customizer on the [`TomcatServletWebServerFactory`](https://docs.spring.io/spring-boot/api/java/org/springframework/boot/tomcat/servlet/TomcatServletWebServerFactory.html). Tomcat calls it with the `Context` of our web application, and we [add `helloworld.xhtml` as a welcome file](https://tomcat.apache.org/tomcat-11.0-doc/api/org/apache/catalina/Context.html#addWelcomeFile(java.lang.String)). This is exactly what the `<welcome-file-list>` in a `web.xml` does.

```java
package com.codenotfound.primefaces;

import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WelcomePageConfig {

  @Bean
  public WebServerFactoryCustomizer<TomcatServletWebServerFactory> welcomePage() {
    return factory -> factory
        .addContextCustomizers(context -> context.addWelcomeFile("helloworld.xhtml"));
  }
}
```

When a request for `/` comes in, Tomcat finds `helloworld.xhtml` in the root of the web application (our `META-INF/resources` folder) and hands the request to the servlet that is mapped to it: the `FacesServlet`, which handles all `*.xhtml` URLs. The browser is not redirected: the address bar keeps showing `/`.

The customizer is specific to Tomcat, the server that JoinFaces uses by default. It works the same way when you run the application with `./mvnw spring-boot:run` and when you run the packaged jar with `java -jar`.

> [!NOTE]
> If your application also uses Spring MVC (the `spring-boot-starter-webmvc` starter), you can use a [view controller](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-config/view-controller.html) instead, as older versions of this tutorial did. It sends a real redirect, so the address bar changes to `/helloworld.xhtml`:
>
> <!-- readme-check: skip -->
> ```java
> @Configuration
> public class WelcomePageRedirect implements WebMvcConfigurer {
>
>   @Override
>   public void addViewControllers(ViewControllerRegistry registry) {
>     registry.addRedirectViewController("/", "/helloworld.xhtml");
>   }
> }
> ```
>
> Don't add Spring MVC only for this: its `DispatcherServlet` is then mapped to `/` and handles every request that is not a Faces page.

## Run the Application

To run the application, open a command prompt in the project root folder and execute the following command (on Windows, use `mvnw` instead of `./mvnw`):

```bash
./mvnw spring-boot:run
```

Open a web browser and go to [http://localhost:8080/](http://localhost:8080/). Instead of a `404 Not Found` error, you now see the greeting form of the Hello World example. Stop the application with `Ctrl+C`.

## Test the Welcome Page

The `WelcomePageTest` starts the application on a free port and opens the root URL in a headless Chrome browser, in the same way as the test of the [Hello World example](../jsf-primefaces-hello-world/README.md#test-the-page-in-a-browser):

* `testRootUrlShowsWelcomePage()` checks that the root URL shows the page with the title `PrimeFaces Hello World Example`, and that the address is still the root URL, as there is no redirect.
* `testWelcomePageWorks()` clicks the `Submit` button on the page that was opened through the root URL, and checks the greeting with the default names. This shows that the Ajax request of the button works too, even though the page was opened as `/`.

```java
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
class WelcomePageTest {

  @LocalServerPort
  private int port;

  private WebDriver driver;

  @BeforeEach
  void setUp() {
    // Chrome without a window, so the test also runs on a build server
    driver = new ChromeDriver(new ChromeOptions().addArguments("--headless"));
  }

  @AfterEach
  void tearDown() {
    driver.quit();
  }

  @Test
  void testRootUrlShowsWelcomePage() {
    driver.get("http://localhost:" + port + "/");

    assertThat(driver.getTitle()).isEqualTo("PrimeFaces Hello World Example");
    assertThat(driver.getCurrentUrl()).isEqualTo("http://localhost:" + port + "/");
  }

  @Test
  void testWelcomePageWorks() {
    driver.get("http://localhost:" + port + "/");

    driver.findElement(By.id("helloworld-form:submit")).click();

    WebElement greeting = new WebDriverWait(driver, Duration.ofSeconds(5))
        .until(ExpectedConditions.visibilityOfElementLocated(By.id("helloworld-form:greeting")));
    assertThat(greeting.getText()).isEqualTo("Hello John Doe!");
  }
}
```

To run the tests, execute the following command:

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

2026-12-15T08:41:56.574+01:00  INFO 6304 --- [           main] c.c.primefaces.WelcomePageTest           : Starting WelcomePageTest using Java 25.0.5.1 with PID 6304 (started by CodeNotFound in D:\repos\jsf-primefaces\jsf-primefaces-welcome-page-redirect)
2026-12-15T08:41:56.576+01:00  INFO 6304 --- [           main] c.c.primefaces.WelcomePageTest           : No active profile set, falling back to 1 default profile: "default"
2026-12-15T08:42:01.657+01:00  INFO 6304 --- [           main] c.c.primefaces.WelcomePageTest           : Started WelcomePageTest in 5.295 seconds (process running for 6.101)
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 8.295 s -- in com.codenotfound.primefaces.WelcomePageTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

In this tutorial you learned how to make a Faces page the welcome page of a Spring Boot application, by adding a welcome file to the embedded Tomcat.

The next tutorial, the [PrimeFaces Themes Example](../jsf-primefaces-themes/README.md), shows how to change the look of all PrimeFaces components with a theme.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jsf-primefaces/issues).
