# PrimeFaces Themes Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jsf-primefaces-themes/)._

This guide walks you through the process of changing the look of all [PrimeFaces](https://www.primefaces.org/) components with a **theme**, in a Spring Boot application that uses [JoinFaces](https://github.com/joinfaces/joinfaces). It builds on the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md).

## What You Will Build

You will give the Hello World page the PrimeFaces Bootstrap theme, with a single property. An automated test opens the page in a headless Chrome browser and checks that the theme is loaded and that the button has the Bootstrap blue color.

## What You Need

* About 6 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Google Chrome, for the test. If it is not installed, Selenium downloads a Chrome for Testing build.
* Nothing else: the Maven wrapper downloads Maven for you and the application runs on an embedded Tomcat.

> [!TIP]
> If you want to learn more about PrimeFaces, head over to the [PrimeFaces tutorials page](../README.md).

## What are PrimeFaces Themes?

All PrimeFaces components get their colors, fonts, borders and spacing from a single stylesheet: the theme. Switch the theme and every component on every page changes with it, without touching the pages.

PrimeFaces itself only contains the [Saga](../jsf-primefaces-hello-world/README.md#run-the-application) theme (`saga-blue`), which is the default. The other free themes come in the separate `primefaces-themes` jar. With JoinFaces you already have it: the `primefaces-spring-boot-starter` brings it in, so there is no extra dependency to add. These are the themes in it, as listed in the [PrimeFaces documentation](https://primefaces.github.io/primefaces/16_0_0/#/core/themes):

| Theme family | Theme names |
| --- | --- |
| Saga, Vela and Arya | `saga-blue` (light), `vela-blue` (dark blue), `arya-blue` (dark) |
| Aura | `aura-light-emerald`, `aura-dark-emerald` |
| Bootstrap 4 | `bootstrap4-blue-light`, `bootstrap4-blue-dark`, `bootstrap4-purple-light`, `bootstrap4-purple-dark` |
| Luna | `luna-amber`, `luna-blue`, `luna-green`, `luna-pink` |
| Material | `material-indigo-light`, `material-indigo-dark`, `material-deeppurple-light`, `material-deeppurple-dark` |
| Material Compact | `material-compact-indigo-light`, `material-compact-indigo-dark`, `material-compact-deeppurple-light`, `material-compact-deeppurple-dark` |
| Nova | `nova-light`, `nova-dark`, `nova-colored` |

The Bootstrap 4 themes make the PrimeFaces components look like [Bootstrap](https://getbootstrap.com/docs/4.6/getting-started/introduction/) components. They are PrimeFaces themes, not Bootstrap itself: the page doesn't load any Bootstrap CSS or JavaScript.

> [!NOTE]
> Older versions of this tutorial used the `bootstrap` theme from the `all-themes` jar, a set of community themes for PrimeFaces 6 in a separate PrimeFaces Maven repository. PrimeFaces 16 comes with the themes above instead. If none of them fits, you can create your own: the theme sources are in the [`primefaces-themes`](https://github.com/primefaces/primefaces/tree/16.X/primefaces-themes) module of PrimeFaces, and the [PrimeFaces Theme template](https://github.com/jungm/primefaces-theme-template) is a community project to start your own theme from.

## General Project Overview

Tools used:

* Maven 3.10 (provided by the Maven wrapper)
* Spring Boot 4.2
* JoinFaces 6.2
* PrimeFaces 16.0 (managed by JoinFaces)
* Java 25

Our project has the following directory structure. It is a copy of the Hello World example, with a theme in the `application.yml` and a different test.

```text
jsf-primefaces-themes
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
            └── ThemeTest.java
```

The `pom.xml`, the `HelloWorld` bean and the `helloworld.xhtml` page are the same as in the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md), which explains them.

## Configure the Theme

PrimeFaces reads its theme from the `primefaces.THEME` context parameter. In a classic web application, you set it in the `web.xml`. As explained in the [Hello World example](../jsf-primefaces-hello-world/README.md#spring-boot-setup), JoinFaces sets the PrimeFaces context parameters from the `joinfaces.primefaces.*` properties instead. So we set the theme with the `joinfaces.primefaces.theme` property in the `application.yml`:

```yaml
joinfaces:
  primefaces:
    # the theme of all PrimeFaces components, see the list of themes in the README
    theme: bootstrap4-blue-light

logging:
  level:
    root: WARN
    com.codenotfound: INFO
```

The value is the name of the theme, without the `primefaces-` prefix of its resource library. When the page is rendered, PrimeFaces adds a link to the stylesheet of that theme to the `<head>`, for example:

<!-- readme-check: skip -->
```html
<link rel="stylesheet" href="/jakarta.faces.resource/theme.css.xhtml?ln=primefaces-bootstrap4-blue-light&amp;v=16.0.1&amp;e=16.0.2" />
```

## Run the Application

To run the application, open a command prompt in the project root folder and execute the following command (on Windows, use `mvnw` instead of `./mvnw`):

```bash
./mvnw spring-boot:run
```

Open a web browser and go to [http://localhost:8080/helloworld.xhtml](http://localhost:8080/helloworld.xhtml). The page now has the Bootstrap look, with the typical Bootstrap blue button:

![PrimeFaces Bootstrap 4 theme](images/themes-bootstrap4-blue-light.png)

Compare it with the [Saga theme of the Hello World example](../jsf-primefaces-hello-world/README.md#run-the-application). Stop the application with `Ctrl+C`.

To try another theme without changing the `application.yml`, pass the property as a [command line argument](https://docs.spring.io/spring-boot/reference/features/external-config.html#features.external-config.command-line-args), which takes precedence over the file. With the Spring Boot Maven plugin, you pass [application arguments](https://docs.spring.io/spring-boot/maven-plugin/run.html#run.examples.using-application-arguments) with `spring-boot.run.arguments`. For example, for the dark `arya-blue` theme:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--joinfaces.primefaces.theme=arya-blue
```

![PrimeFaces Arya theme](images/themes-arya-blue.png)

## Test the Theme

The `ThemeTest` starts the application on a free port and opens the page in a headless Chrome browser, in the same way as the test of the [Hello World example](../jsf-primefaces-hello-world/README.md#test-the-page-in-a-browser):

* `testThemeStylesheetIsLoaded()` checks that the page links to the `theme.css` of the `primefaces-bootstrap4-blue-light` library.
* `testButtonHasBootstrapColor()` checks the color the browser really uses for the button. `getCssValue()` returns the computed style of an element, here the background color `#007bff`, the primary color of Bootstrap 4, written as `rgba(0, 123, 255, 1)`.

Both tests fail with another theme. With the default Saga theme, for example, the button is `rgba(33, 150, 243, 1)`.

```java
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
```

To run the tests, execute the following command:

```bash
./mvnw test
```

The result is a successful build:

```text
2026-12-15T08:49:04.569+01:00  INFO 18632 --- [           main] com.codenotfound.primefaces.ThemeTest    : Starting ThemeTest using Java 25.0.5.1 with PID 18632 (started by CodeNotFound in D:\repos\jsf-primefaces\jsf-primefaces-themes)
2026-12-15T08:49:04.571+01:00  INFO 18632 --- [           main] com.codenotfound.primefaces.ThemeTest    : No active profile set, falling back to 1 default profile: "default"
2026-12-15T08:49:10.558+01:00  INFO 18632 --- [           main] com.codenotfound.primefaces.ThemeTest    : Started ThemeTest in 6.206 seconds (process running for 7.037)
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 8.881 s -- in com.codenotfound.primefaces.ThemeTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

In this tutorial you learned which themes PrimeFaces offers, how to select one with a JoinFaces property, and how to check the result in a browser test.

The next tutorial, the [PrimeFaces DataTable Example](../jsf-primefaces-datatable/README.md), shows rows from a database in a sortable, filterable PrimeFaces table.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jsf-primefaces/issues).
