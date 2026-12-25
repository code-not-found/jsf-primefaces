# PrimeFaces Hello World Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jsf-primefaces-hello-world/)._

This guide walks you through the process of building a web page with [PrimeFaces](https://www.primefaces.org/) components for [Jakarta Faces](https://jakarta.ee/specifications/faces/4.1/), running on [Spring Boot](https://spring.io/projects/spring-boot) with [JoinFaces](https://github.com/joinfaces/joinfaces) and built with [Maven](https://maven.apache.org/). It is the starting point for the other tutorials in this repository, so it is a good place to begin if you are new to PrimeFaces.

## What You Will Build

You will build a page with two input fields and a button. When you click the button, a PrimeFaces dialog greets you with the name you entered. An automated test opens the page in a headless Chrome browser, fills in the form and checks the greeting.

## What You Need

* About 13 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Google Chrome, for the test. If it is not installed, Selenium downloads a Chrome for Testing build.
* Nothing else: the Maven wrapper downloads Maven for you, the application runs on an embedded Tomcat, and Selenium downloads the matching ChromeDriver, so you don't need to install Maven, a server or a driver.

> [!TIP]
> If you want to learn more about PrimeFaces, head over to the [PrimeFaces tutorials page](../README.md).

## What is PrimeFaces?

[Jakarta Faces](https://jakarta.ee/specifications/faces/4.1/) (formerly JavaServer Faces, JSF) is the component-based web framework of Jakarta EE. You build a page from components in a Facelets (`.xhtml`) file, and bind them to Java objects, called backing beans, with expressions such as `#{helloWorld.firstName}`.

PrimeFaces is an open source **component library** for Jakarta Faces. It adds more than 100 ready-made components, such as data tables, dialogs, charts and form inputs, with built-in Ajax support and themes. An overview of the components can be found in the [PrimeFaces showcase](https://www.primefaces.org/showcase/).

Jakarta Faces needs a servlet container and a Faces implementation. [JoinFaces](https://github.com/joinfaces/joinfaces) brings both to Spring Boot: it auto-configures Jakarta Faces, PrimeFaces and the embedded Tomcat, so that a Faces application runs as a normal Spring Boot jar.

## General Project Overview

Tools used:

* Maven 3.10 (provided by the Maven wrapper)
* Spring Boot 4.2
* JoinFaces 6.2
* PrimeFaces 16.0 (managed by JoinFaces)
* Java 25

Our project has the following directory structure:

```text
jsf-primefaces-hello-world
├── .mvn/wrapper/maven-wrapper.properties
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
            └── HelloWorldTest.java
```

## Maven Setup

We build and run our example using **Maven**. You do not need to install it: the project contains the [Maven wrapper](https://maven.apache.org/tools/wrapper/) (`mvnw` and `mvnw.cmd`) that downloads the right Maven version for you. The only thing you need is a **JDK**. This example uses **Java 25**, the current long-term support (LTS) release. You can download a free, open source build from [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=25).

> [!NOTE]
> Spring Boot 4 and JoinFaces 6 run on Java 17 and higher. If you are not on Java 25 yet, change the `java.version` property in the `pom.xml` to the version you have installed (for example `17` or `21`). The example builds and its test passes on Java 17 as well.

JoinFaces is not available on [Spring Initializr](https://start.spring.io/), so we write the `pom.xml` ourselves, following the [Maven setup in the JoinFaces documentation](https://docs.joinfaces.org/current/reference/#_maven):

* We inherit the defaults from the `spring-boot-starter-parent` parent POM, as in any Spring Boot application.
* We import the `joinfaces-platform` [bill of materials](https://docs.joinfaces.org/current/reference/#bom) (BOM) in the `dependencyManagement` section. It manages the versions of the Faces libraries that work with this JoinFaces release, so we don't specify them ourselves. JoinFaces 6.2 uses PrimeFaces 16.0.1 and Mojarra 4.1.20, the Eclipse implementation of Jakarta Faces 4.1.
* `primefaces-spring-boot-starter` brings in PrimeFaces and the `faces-spring-boot-starter`. That one pulls in the embedded Tomcat, Mojarra and the JoinFaces auto-configuration. See the [list of JoinFaces starters](https://docs.joinfaces.org/current/reference/#_starters) for the other component libraries and for using MyFaces instead of Mojarra.
* `spring-boot-starter-test` contains the libraries to test Spring Boot applications, such as [JUnit](https://junit.org/) and [AssertJ](https://docs.assertj.dev/). `selenium-chrome-driver` and `selenium-support` let our test drive a Chrome browser with [Selenium](https://www.selenium.dev/). Spring Boot manages their versions.

> [!TIP]
> The `joinfaces-platform` BOM also imports the Spring Boot BOM itself. This takes precedence over the parent, so overriding a version that Spring Boot manages through a property (for example `<tomcat.version>`) has no effect. If you need to do that, import `joinfaces-bom` and `joinfaces-dependencies` instead of `joinfaces-platform`, as the [JoinFaces documentation](https://docs.joinfaces.org/current/reference/#bom) explains.

In the plugins section, you'll find the [Spring Boot Maven Plugin](https://docs.spring.io/spring-boot/maven-plugin/): `spring-boot-maven-plugin`. It allows us to build a single, runnable "uber-jar" and to start the example via a Maven command.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.2.1</version>
    <relativePath /> <!-- lookup parent from repository -->
  </parent>

  <groupId>com.codenotfound</groupId>
  <artifactId>jsf-primefaces-hello-world</artifactId>
  <version>0.0.1-SNAPSHOT</version>

  <name>jsf-primefaces-hello-world</name>
  <description>PrimeFaces Hello World Example</description>
  <url>https://github.com/code-not-found/jsf-primefaces/tree/master/jsf-primefaces-hello-world</url>

  <properties>
    <java.version>25</java.version>
    <joinfaces.version>6.2.0</joinfaces.version>
  </properties>

  <dependencyManagement>
    <dependencies>
      <dependency>
        <groupId>org.joinfaces</groupId>
        <artifactId>joinfaces-platform</artifactId>
        <version>${joinfaces.version}</version>
        <type>pom</type>
        <scope>import</scope>
      </dependency>
    </dependencies>
  </dependencyManagement>

  <dependencies>
    <dependency>
      <groupId>org.joinfaces</groupId>
      <artifactId>primefaces-spring-boot-starter</artifactId>
    </dependency>

    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-test</artifactId>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.seleniumhq.selenium</groupId>
      <artifactId>selenium-chrome-driver</artifactId>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.seleniumhq.selenium</groupId>
      <artifactId>selenium-support</artifactId>
      <scope>test</scope>
    </dependency>
  </dependencies>

  <build>
    <plugins>
      <plugin>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-maven-plugin</artifactId>
      </plugin>
    </plugins>
  </build>

  <profiles>
    <profile>
      <!-- hides JVM warnings in the test output that are not caused by our code: the Mockito agent
        being loaded dynamically (and the class data sharing warning it causes) and the use of
        sun.misc.Unsafe by libraries (options exist as of Java 24) -->
      <id>quiet-tests</id>
      <activation>
        <jdk>[24,)</jdk>
      </activation>
      <properties>
        <argLine>-Xshare:off -XX:+EnableDynamicAgentLoading --sun-misc-unsafe-memory-access=allow</argLine>
      </properties>
    </profile>
  </profiles>

</project>
```

The `quiet-tests` profile at the bottom is not needed for PrimeFaces. On Java 24 and newer it passes a few JVM options to the tests, which hide warnings that are not caused by our code. The profile only activates on Java 24 and newer, as older versions don't know these options. All Spring Boot examples in this repository contain it.

## Spring Boot Setup

Create a `SpringPrimeFacesApplication` class. It contains the `main()` method that uses Spring Boot's `SpringApplication.run()` to launch the application. For more information on Spring Boot, check the [Spring Boot getting started guide](https://spring.io/guides/gs/spring-boot/).

```java
package com.codenotfound.primefaces;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringPrimeFacesApplication {

  public static void main(String[] args) {
    SpringApplication.run(SpringPrimeFacesApplication.class, args);
  }
}
```

A classic Faces application has a `web.xml` that registers the `FacesServlet` and sets the configuration as servlet context parameters. With JoinFaces there is no `web.xml`. Its auto-configuration starts Mojarra on the embedded Tomcat and creates these beans:

| Bean created by JoinFaces | Used by | Configured by |
| --- | --- | --- |
| `ServletRegistrationBean<FacesServlet>` | the embedded Tomcat, to send every request for a Faces page to the `FacesServlet` | `joinfaces.faces-servlet.*` |
| `ServletContextInitializer` for the init parameters | Mojarra and PrimeFaces, which read their settings from the servlet context | `joinfaces.faces.*`, `joinfaces.mojarra.*` and `joinfaces.primefaces.*` |
| `CustomScopeAnnotationConfigurer` | Spring, to give beans with a CDI scope annotation (such as our `@RequestScoped` bean) the matching Spring scope | nothing: the mapping is fixed |

We don't set any `joinfaces.*` properties, so everything uses its defaults. The `FacesServlet` handles the URLs `/faces/*`, `*.jsf`, `*.faces` and `*.xhtml`. The [JoinFaces documentation](https://docs.joinfaces.org/current/reference/#_servlet_context_init_parameters) explains how the properties map to the init parameters, and lists [all properties](https://docs.joinfaces.org/current/reference/#properties).

Create an `application.yml` [YAML](https://yaml.org/) properties file under `src/main/resources`. It only sets the log levels: warnings and errors for all libraries, and info messages for our own code.

```yaml
logging:
  level:
    root: WARN
    com.codenotfound: INFO
```

## Create the Backing Bean

The `HelloWorld` class provides the data for the page: the first and last name, with their getters and setters, and a `showGreeting()` method that builds the greeting.

We annotate the class with `@Named`, so it becomes a bean with the name `helloWorld` that the page can use in [Expression Language](https://jakarta.ee/specifications/expression-language/) (EL) expressions. With JoinFaces, the beans are managed by Spring: Spring picks up `@Named` [just like](https://docs.spring.io/spring-framework/reference/core/beans/standard-annotations.html#beans-standard-annotations-limitations) `@Component`.

```java
package com.codenotfound.primefaces;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

@Named
@RequestScoped
public class HelloWorld {

  private String firstName = "John";
  private String lastName = "Doe";

  public String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

  public String showGreeting() {
    return "Hello " + firstName + " " + lastName + "!";
  }
}
```

Don't leave out `@RequestScoped`. A Spring bean is a **singleton** by default, and that is also true for a bean with `@Named`. Every user would then share the same `HelloWorld` object: the name that one user submits shows up on the page of the next user. JoinFaces maps the [CDI scope annotations](https://docs.joinfaces.org/current/reference/#_cdi_annotations) to Spring scopes, so `@RequestScoped` gives us a new `HelloWorld` object for every HTTP request. That is all this page needs, as the submitted names and the greeting are handled in the same request. The second test below proves it.

> [!NOTE]
> Since Jakarta EE 9, all packages start with `jakarta.` instead of `javax.`, for example `jakarta.inject.Named`. Code written for JSF 2.x needs these imports changed to run on Jakarta Faces 4.

## Create the Page

The page is a Facelets file. In a Spring Boot jar there is no `src/main/webapp` folder, so we put it in `src/main/resources/META-INF/resources`. Files in that folder are served from the root of the web application, so this page is available at `/helloworld.xhtml`.

```xhtml
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml"
  xmlns:h="jakarta.faces.html"
  xmlns:p="primefaces">

<h:head>
  <title>PrimeFaces Hello World Example</title>
</h:head>

<h:body>
  <h:form id="helloworld-form">

    <p:panel header="PrimeFaces Hello World Example">
      <h:panelGrid columns="2">
        <p:outputLabel for="first-name" value="First name:" />
        <p:inputText id="first-name" value="#{helloWorld.firstName}" />

        <p:outputLabel for="last-name" value="Last name:" />
        <p:inputText id="last-name" value="#{helloWorld.lastName}" />

        <p:commandButton id="submit" value="Submit"
          update="greeting" oncomplete="PF('greetingDialog').show()" />
      </h:panelGrid>
    </p:panel>

    <p:dialog id="greeting-dialog" header="Greeting" widgetVar="greetingDialog"
      modal="true" resizable="false">
      <h:outputText id="greeting" value="#{helloWorld.showGreeting()}" />
    </p:dialog>

  </h:form>
</h:body>
</html>
```

The `xmlns` attributes declare the tag libraries we use:

* `jakarta.faces.html` contains the standard HTML components, with the `h:` prefix. Since Faces 4.0, the namespaces are short names like this one. The old `http://java.sun.com/jsf/html` and `http://xmlns.jcp.org/jsf/html` still work.
* `primefaces` contains the PrimeFaces components, with the `p:` prefix. This is the namespace the [PrimeFaces Hello World](https://primefaces.github.io/primefaces/16_0_0/#/gettingstarted/helloworld) uses. The long form `http://primefaces.org/ui` works too.

These are the PrimeFaces components on the page:

* A [`p:panel`](https://primefaces.github.io/primefaces/16_0_0/#/components/panel) with a header groups the form.
* Two [`p:inputText`](https://primefaces.github.io/primefaces/16_0_0/#/components/inputtext) fields are bound to the `firstName` and `lastName` properties of our bean. A `p:outputLabel` labels each one.
* The [`p:commandButton`](https://primefaces.github.io/primefaces/16_0_0/#/components/commandbutton) submits the form with an **Ajax** request, so the page is not reloaded. `update="greeting"` tells PrimeFaces to re-render the greeting text with the new names when the response comes in. When the request is complete, `oncomplete` runs a bit of JavaScript that shows the dialog. `PF('greetingDialog')` looks up a component on the page by its `widgetVar`.
* The [`p:dialog`](https://primefaces.github.io/primefaces/16_0_0/#/components/dialog) is hidden until it is shown. `modal="true"` greys out the rest of the page while it is open.

## Run the Application

To run the application, open a command prompt in the project root folder and execute the following command (on Windows, use `mvnw` instead of `./mvnw`):

```bash
./mvnw spring-boot:run
```

Maven compiles the code and starts the application on an embedded Tomcat on port 8080.

```text
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v4.2.1)

2026-12-15T08:28:24.822+01:00  INFO 22240 --- [           main] c.c.p.SpringPrimeFacesApplication        : Starting SpringPrimeFacesApplication using Java 25.0.5.1 with PID 22240 (D:\repos\jsf-primefaces\jsf-primefaces-hello-world\target\classes started by CodeNotFound in D:\repos\jsf-primefaces\jsf-primefaces-hello-world)
2026-12-15T08:28:24.824+01:00  INFO 22240 --- [           main] c.c.p.SpringPrimeFacesApplication        : No active profile set, falling back to 1 default profile: "default"
2026-12-15T08:28:28.260+01:00  INFO 22240 --- [           main] c.c.p.SpringPrimeFacesApplication        : Started SpringPrimeFacesApplication in 3.703 seconds (process running for 3.937)
```

Open a web browser and go to [http://localhost:8080/helloworld.xhtml](http://localhost:8080/helloworld.xhtml). The page shows the form with the default names:

![PrimeFaces Hello World page](images/hello-world-page.png)

Enter a first and last name and click `Submit`. The dialog shows the greeting:

![PrimeFaces Hello World greeting dialog](images/hello-world-greeting.png)

The page uses Saga, the default PrimeFaces theme. The [PrimeFaces Themes Example](../jsf-primefaces-themes/README.md) shows how to change it.

> [!NOTE]
> The root URL, [http://localhost:8080/](http://localhost:8080/), returns a `404 Not Found`: the embedded Tomcat doesn't know which page to show there. The [PrimeFaces Welcome Page Redirect Example](../jsf-primefaces-welcome-page-redirect/README.md) fixes that.

Stop the application with `Ctrl+C`.

## Test the Page in a Browser

The `HelloWorldTest` checks the page the way a user would: in a browser. It uses [Selenium WebDriver](https://www.selenium.dev/documentation/webdriver/) to control Chrome.

* `@SpringBootTest` with `webEnvironment = RANDOM_PORT` starts the [complete application on a free port](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html#testing.spring-boot-applications.with-running-server), so it doesn't clash with anything running on port 8080. `@LocalServerPort` gives us that port.
* Before each test, we start a new `ChromeDriver` and open the page. The `--headless` option runs Chrome [without a window](https://developer.chrome.com/docs/chromium/headless), so the test also runs on a build server. After each test, `quit()` closes the browser.
* `ChromeDriver` needs a driver binary that matches the installed Chrome version. [Selenium Manager](https://www.selenium.dev/documentation/selenium_manager/), which is part of Selenium, downloads it on the first run and caches it in `~/.cache/selenium`.
* We find the elements by their id. Faces prefixes the id of a component with the id of its form, so the first name field has the id `helloworld-form:first-name`.
* `testShowGreeting()` enters a name and clicks the button. As the greeting arrives through Ajax, a [`WebDriverWait`](https://www.selenium.dev/documentation/webdriver/waits/#explicit-waits) waits (at most 5 seconds) until the greeting is visible, before we check its text.
* `testNewRequestStartsWithDefaultNames()` submits a name and then reloads the page. The reload is a new request, so it gets a new `HelloWorld` bean with the default name `John`. Remove `@RequestScoped` from the bean and this test fails with `expected: "John" but was: "Jane"`.

The `properties` attribute raises the log level of `org.openqa.selenium.devtools`. When Selenium starts Chrome, it looks for its support for the Chrome DevTools Protocol of that Chrome version, and logs a warning when it finds none. That support comes in separate `selenium-devtools-v*` modules, which only `selenium-java` (all Selenium modules together) brings in. Our test doesn't use the DevTools Protocol, so we don't need them and hide the warning.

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
```

> [!NOTE]
> Older versions of this tutorial used [HtmlUnit](https://github.com/HtmlUnit/htmlunit), a browser written in Java, which needs no Chrome. It can't run PrimeFaces 16 anymore: the PrimeFaces JavaScript uses `class` declarations, which the JavaScript engine of HtmlUnit doesn't support. Every page with a PrimeFaces component then fails with `identifier is a reserved word: class`.

To run the tests, execute the following command:

```bash
./mvnw test
```

The result is a successful build, in which the test fills in the form in Chrome and checks the greeting.

```text
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v4.2.1)

2026-12-15T08:29:20.137+01:00  INFO 21164 --- [           main] c.c.primefaces.HelloWorldTest            : Starting HelloWorldTest using Java 25.0.5.1 with PID 21164 (started by CodeNotFound in D:\repos\jsf-primefaces\jsf-primefaces-hello-world)
2026-12-15T08:29:20.139+01:00  INFO 21164 --- [           main] c.c.primefaces.HelloWorldTest            : No active profile set, falling back to 1 default profile: "default"
2026-12-15T08:29:25.469+01:00  INFO 21164 --- [           main] c.c.primefaces.HelloWorldTest            : Started HelloWorldTest in 5.589 seconds (process running for 6.545)
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 9.368 s -- in com.codenotfound.primefaces.HelloWorldTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

In this getting started tutorial you learned how to build a page with PrimeFaces components, run it on Spring Boot with JoinFaces, and test it in a headless browser with Selenium.

The next tutorial, the [PrimeFaces Welcome Page Redirect Example](../jsf-primefaces-welcome-page-redirect/README.md), shows the page when a user opens the root URL.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jsf-primefaces/issues).
