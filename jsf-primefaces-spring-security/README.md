# PrimeFaces Spring Security Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jsf-primefaces-spring-security/)._

This guide walks you through the process of securing a [PrimeFaces](https://www.primefaces.org/) application with [Spring Security](https://spring.io/projects/spring-security): a login page built with PrimeFaces components, users with different roles, page content that depends on the role, and a logout button. It builds on the [PrimeFaces Welcome Page Redirect Example](../jsf-primefaces-welcome-page-redirect/README.md).

## What You Will Build

You will build an application in which every page needs a logged-in user. A PrimeFaces login page asks for a user name and password. After the login, the Hello World page shows the role of the user and greets them by their user name. An automated test logs in and out in a headless Chrome browser and checks what each user sees.

## What You Need

* About 14 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Google Chrome, for the test. If it is not installed, Selenium downloads a Chrome for Testing build.
* Nothing else: the Maven wrapper downloads Maven for you and the application runs on an embedded Tomcat.

> [!TIP]
> If you want to learn more about PrimeFaces, head over to the [PrimeFaces tutorials page](../README.md).

## What is Spring Security?

Spring Security is a framework that provides [authentication](https://docs.spring.io/spring-security/reference/servlet/authentication/index.html) (who are you?) and [authorization](https://docs.spring.io/spring-security/reference/servlet/authorization/index.html) (what may you do?) for Java applications, and protects them against common attacks such as cross-site request forgery (CSRF). In a web application, it is a chain of servlet filters that looks at every request before the application gets it: it redirects to the login page when nobody is logged in, handles the login and logout requests itself and checks the CSRF token of every `POST`.

## General Project Overview

Tools used:

* Maven 3.10 (provided by the Maven wrapper)
* Spring Boot 4.2
* Spring Security 7.2 (managed by Spring Boot)
* JoinFaces 6.2
* PrimeFaces 16.0 (managed by JoinFaces)
* Java 25

Our project has the following directory structure:

```text
jsf-primefaces-spring-security
├── .mvn/wrapper/maven-wrapper.properties
├── images
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src
    ├── main
    │   ├── java/com/codenotfound/primefaces
    │   │   ├── HelloWorld.java
    │   │   ├── SecurityConfig.java
    │   │   ├── SpringPrimeFacesApplication.java
    │   │   └── WelcomePageConfig.java
    │   └── resources
    │       ├── META-INF/resources
    │       │   ├── helloworld.xhtml
    │       │   └── login.xhtml
    │       └── application.yml
    └── test
        └── java/com/codenotfound/primefaces
            └── SecurityTest.java
```

## Maven Setup

The `pom.xml` is the one of the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md#maven-setup), which explains it, with one extra dependency: the [security starter of JoinFaces](https://docs.joinfaces.org/current/reference/#_starters). It brings in `spring-boot-starter-security`, which adds Spring Security and its Spring Boot auto-configuration, and the JoinFaces Facelet tags for Spring Security, which we use on the Hello World page.

```xml
    <dependency>
      <groupId>org.joinfaces</groupId>
      <artifactId>primefaces-spring-boot-starter</artifactId>
    </dependency>
    <dependency>
      <groupId>org.joinfaces</groupId>
      <artifactId>security-spring-boot-starter</artifactId>
    </dependency>
```

The `WelcomePageConfig` class is the one of the [Welcome Page Redirect Example](../jsf-primefaces-welcome-page-redirect/README.md), so the root URL `/` shows the Hello World page.

## Configure Spring Security

As soon as Spring Security is on the classpath, Spring Boot [secures the whole application](https://docs.spring.io/spring-boot/reference/web/spring-security.html): every page needs a login, with a generated login page and one user called `user`, whose password is printed in the log at startup. We replace both with our own configuration, in the `SecurityConfig` class:

```java
package com.codenotfound.primefaces;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) {
    return http
        // every page needs a logged-in user, except the resources (CSS, JavaScript) of Faces
        .authorizeHttpRequests(authorize -> authorize
            .requestMatchers("/jakarta.faces.resource/**").permitAll()
            .anyRequest().authenticated())
        // our own login page, which anyone may see
        .formLogin(form -> form
            .loginPage("/login.xhtml")
            .failureUrl("/login.xhtml?error")
            .permitAll())
        .logout(logout -> logout
            .logoutSuccessUrl("/login.xhtml?logout")
            .permitAll())
        .build();
  }

  @Bean
  public UserDetailsService userDetailsService() {
    // the passwords are 1234 and 5678, stored as BCrypt hashes
    return new InMemoryUserDetailsManager(
        User.withUsername("john.doe")
            .password("{bcrypt}$2a$10$EvnfdX/XQUae4pPyKbXQveIq9AdQ79AMuTsMThnbRAoqvbxy6GmYq")
            .roles("USER")
            .build(),
        User.withUsername("jane.doe")
            .password("{bcrypt}$2a$10$Ffxqr2rX7MBePK3Bn/jBuuL/GFMmJTAnaUaJs1MfKO4VaQMltzQa2")
            .roles("ADMIN")
            .build());
  }
}
```

The `SecurityFilterChain` bean defines which requests need a login, and how users log in and out. Each part is configured with a lambda:

* `authorizeHttpRequests()` [authorizes the requests](https://docs.spring.io/spring-security/reference/servlet/authorization/authorize-http-requests.html). The rules are checked in order. The first one lets anyone load the resources of Faces, such as the CSS and JavaScript of PrimeFaces: Faces serves them under `/jakarta.faces.resource/`. Without it, the login page would show without its styling, as a browser that isn't logged in can't load them. Every other request needs a logged-in user.
* `formLogin()` configures a [login form](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/form.html). `loginPage()` is our own login page, to which Spring Security redirects a user who isn't logged in. Spring Security also handles the `POST` of the login form to that same URL: it checks the user name and password, and redirects to the page the user asked for, or to `failureUrl()` when the login fails. `permitAll()` lets anyone see the login page and the failure URL, otherwise the login page itself would need a login.
* `logout()` configures the [logout](https://docs.spring.io/spring-security/reference/servlet/authentication/logout.html). A `POST` to `/logout` logs the user out and redirects to `logoutSuccessUrl()`. Here `permitAll()` lets anyone see that URL.

> [!NOTE]
> `permitAll()` permits the exact URLs, including the query string. `formLogin().permitAll()` permits `/login.xhtml` and `/login.xhtml?error`, but not `/login.xhtml?logout`. Without the `permitAll()` on the logout, the user ends up on `/login.xhtml?logout`, which needs a login, so Spring Security redirects once more, to the plain login page, and the "logged out" message is gone.

The `UserDetailsService` bean provides the users. The `InMemoryUserDetailsManager` keeps two users in memory: `john.doe` with the `USER` role and `jane.doe` with the `ADMIN` role. When we define this bean, Spring Boot doesn't create its default `user` anymore.

We don't store the passwords themselves, but a [BCrypt hash](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html#authentication-password-storage-bcrypt) of them. The `{bcrypt}` prefix tells the `DelegatingPasswordEncoder` of Spring Security which algorithm created the hash. At login, it hashes the password that the user typed and compares the result with the stored hash. We created the hashes with `new BCryptPasswordEncoder().encode("1234")`. Every call gives a different hash, as BCrypt adds a random salt, and every one of them matches the password.

> [!NOTE]
> In-memory users with passwords in the code are fine for an example. A real application keeps its users in a database or an identity provider, for example with [`JdbcUserDetailsManager`](https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/jdbc.html) or an [OAuth 2.0 login](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/index.html).

There is one more setting, in the `application.yml`:

```yaml
server:
  servlet:
    # Tomcat only passes a request through the filters when a servlet handles it. The default
    # servlet handles the URLs that the FacesServlet doesn't, such as /logout, so that Spring
    # Security also sees these requests.
    register-default-servlet: true

logging:
  level:
    root: WARN
    com.codenotfound: INFO
```

Tomcat only passes a request through the filters, and so through Spring Security, when a servlet handles the request. The only servlet of our application is the `FacesServlet`, which handles the URLs that end with `.xhtml` (and a few other patterns). For `/logout`, there is no servlet, and Tomcat answers with a `404 Not Found` without calling Spring Security. A Spring MVC application doesn't have this problem, as its `DispatcherServlet` handles all URLs. [`server.servlet.register-default-servlet`](https://docs.spring.io/spring-boot/appendix/application-properties/index.html#application-properties.server.server.servlet.register-default-servlet) registers the default servlet of Tomcat, which handles all URLs that no other servlet handles. Spring Security then sees the `POST` to `/logout` and handles it before it reaches the default servlet.

## Create the Login Page

The `login.xhtml` page contains a PrimeFaces form with a field for the user name and one for the password:

```xhtml
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml"
  xmlns:h="jakarta.faces.html"
  xmlns:p="primefaces">

<h:head>
  <title>Login</title>
</h:head>

<h:body>
  <!-- prependId="false" keeps the names of the fields username and password, as Spring Security
    expects them, instead of login-form:username and login-form:password -->
  <h:form id="login-form" prependId="false">
    <input type="hidden" name="#{_csrf.parameterName}" value="#{_csrf.token}" />

    <p:panel header="Please log in">
      <h:panelGrid columns="1">
        <p:staticMessage id="error" severity="error" summary="Login failed!"
          rendered="#{param.error != null}" />
        <p:staticMessage id="logged-out" severity="info" summary="You have been logged out."
          rendered="#{param.logout != null}" />

        <p:inputText id="username" placeholder="User name" />
        <p:password id="password" placeholder="Password" />

        <p:commandButton id="login" value="Login" ajax="false" />
      </h:panelGrid>
    </p:panel>

  </h:form>
</h:body>
</html>
```

* Spring Security reads the user name and password from the request parameters `username` and `password`. Faces normally prefixes the names of the fields with the id of their form, `login-form:username`. With `prependId="false"`, the names are just `username` and `password`.
* The form posts to the URL of the page itself, `/login.xhtml`, which is the URL on which Spring Security expects the login. The `Login` button has `ajax="false"`, so it submits the form as a normal `POST` and the browser follows the redirect that Spring Security sends back.
* The hidden `_csrf` field contains the [CSRF token](#protect-against-csrf).
* The `p:staticMessage` components show a message when the URL has an `error` or a `logout` parameter. The parameters have no value, so `param.error` is an empty string, and `not empty param.error` would be `false`. That's why we check `param.error != null`.

![PrimeFaces login page](images/spring-security-login.png)

## Show Content Based on the Role

The `helloworld.xhtml` page shows a different text for each role, a button that opens a greeting dialog and a logout button:

```xhtml
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml"
  xmlns:h="jakarta.faces.html"
  xmlns:p="primefaces"
  xmlns:sec="https://joinfaces.org/security">

<h:head>
  <title>PrimeFaces Spring Security Example</title>
</h:head>

<h:body>
  <h:form id="helloworld-form">
    <input type="hidden" name="#{_csrf.parameterName}" value="#{_csrf.token}" />

    <p:panel header="PrimeFaces Spring Security Example">
      <sec:authorize access="hasRole('USER')">
        <p id="role">You have the USER role</p>
      </sec:authorize>
      <sec:authorize access="hasRole('ADMIN')">
        <p id="role">You have the ADMIN role</p>
      </sec:authorize>

      <p:commandButton id="greet" value="Greet me" type="button" style="margin-right: 0.5rem"
        onclick="PF('greetingDialog').show()" />
      <p:commandButton id="logout" value="Logout" type="button"
        onclick="document.getElementById('logout-form').submit()" />
    </p:panel>

    <!-- dynamic="true" loads the greeting with an Ajax request when the dialog opens -->
    <p:dialog id="greeting-dialog" header="Greeting" widgetVar="greetingDialog"
      modal="true" resizable="false" dynamic="true">
      <h:outputText id="greeting" value="#{helloWorld.showGreeting()}" />
    </p:dialog>

  </h:form>

  <!-- Spring Security logs out on a POST to /logout -->
  <form id="logout-form" action="#{request.contextPath}/logout" method="post">
    <input type="hidden" name="#{_csrf.parameterName}" value="#{_csrf.token}" />
  </form>
</h:body>
</html>
```

* The `sec:authorize` tag of the [JoinFaces Spring Security tags](https://docs.joinfaces.org/current/reference/#_spring_security_jsf_facelet_tag_support) only renders its content when the expression in `access` is true. `hasRole('USER')` is true for a user with the `USER` role. The tags come with the security starter. Their namespace is `https://joinfaces.org/security`.
* The greeting dialog is `dynamic`, so it loads its content with an Ajax request when it opens. That request is a `POST` of the form, so the form needs the CSRF token too.
* Spring Security logs out on a `POST` to `/logout`, with the CSRF token. That's a different URL than the one the Faces form posts to, so the logout uses a plain HTML form, `logout-form`. The `Logout` button is a client-side button (`type="button"`) that submits that form.

The `HelloWorld` bean creates the greeting. It gets the name of the logged-in user from the `SecurityContextHolder`, in which Spring Security keeps the `Authentication` of the current request:

```java
package com.codenotfound.primefaces;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import org.springframework.security.core.context.SecurityContextHolder;

@Named
@RequestScoped
public class HelloWorld {

  public String showGreeting() {
    // the user who is logged in, as Spring Security keeps it for the current request
    String userName = SecurityContextHolder.getContext().getAuthentication().getName();
    return "Hello " + userName + "!";
  }
}
```

## Protect Against CSRF

In a [cross-site request forgery](https://docs.spring.io/spring-security/reference/features/exploits/csrf.html) (CSRF) attack, another website makes the browser of a logged-in user send a request to our application, for example by submitting a hidden form. The browser sends the session cookie along, so without protection our application can't tell the difference. Spring Security protects against it with a token: every `POST` must contain the token of the session, which the other website doesn't know.

The token is available in the page as the request attribute `_csrf`. Each form puts it in a hidden field:

```xhtml
    <input type="hidden" name="#{_csrf.parameterName}" value="#{_csrf.token}" />
```

When a form doesn't send the token, Spring Security rejects the request. We tried this by removing the field from the Hello World form: the Ajax request of the greeting dialog was rejected with a `403 Forbidden`, and with `DEBUG` logging for `org.springframework.security` the log said `Invalid CSRF token found for http://localhost:50695/helloworld.xhtml`.

> [!NOTE]
> The previous version of this example turned the CSRF protection of Spring Security off, as Faces protects its own forms with the view state. That doesn't cover the login and logout: Spring Security handles these requests before Faces sees them, so the view state isn't checked. With the token in every form, all requests are protected.

## Run the Application

To run the application, open a command prompt in the project root folder and execute the following command (on Windows, use `mvnw` instead of `./mvnw`):

```bash
./mvnw spring-boot:run
```

Open a web browser and go to [http://localhost:8080](http://localhost:8080). You are not logged in, so Spring Security redirects you to the login page. Log in with user name `john.doe` and password `1234`. After the login, Spring Security redirects you to the page you asked for, the Hello World page, which shows your role. Click `Greet me` to see your user name:

![Hello World page of a user with the USER role](images/spring-security-greeting.png)

Click `Logout` to log out. If you then log in with a wrong password, the login page shows an error:

![Login page with an error](images/spring-security-login-failed.png)

Log in as `jane.doe` with password `5678` to see the text for the `ADMIN` role:

![Hello World page of a user with the ADMIN role](images/spring-security-admin.png)

Stop the application with `Ctrl+C`.

## Test the Security

The `SecurityTest` starts the application on a free port and uses a headless Chrome browser, in the same way as the test of the [Hello World example](../jsf-primefaces-hello-world/README.md#test-the-page-in-a-browser):

* `testPageRedirectsToLoginPage()` checks that a page needs a login.
* `testUserSeesUserRoleAndGreeting()` logs in as `john.doe`, checks the role text and the greeting.
* `testAdminSeesAdminRole()` opens the root URL and logs in as `jane.doe`, which shows the welcome page with the text for the `ADMIN` role.
* `testWrongPasswordShowsError()` logs in with a wrong password.
* `testLogout()` logs out and checks that the page needs a login again.

A click on `Login` or `Logout` sends a form and loads the next page. `click()` can return before the browser has loaded the next page, so `clickAndWaitForNextPage()` waits until the button of the old page is gone, and then until the new page is loaded (`document.readyState` is `complete`). The second wait matters for the `Greet me` button: PrimeFaces sets up the dialog with a script that runs when the HTML of the page is loaded, and a click before that does nothing.

Chrome checks the passwords that you log in with against the passwords that are known from data breaches. After a login with such a password, like `1234`, it shows a "Change your password" dialog, which blocks all clicks on the page, also in headless mode. Clicks on `Greet me` and `Logout` then do nothing. The `profile.password_manager_leak_detection` preference turns that check off.

```java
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
2026-12-15T11:59:32.604+01:00  INFO 29596 --- [           main] c.codenotfound.primefaces.SecurityTest   : Starting SecurityTest using Java 25.0.5.1 with PID 29596 (started by CodeNotFound in D:\repos\jsf-primefaces\jsf-primefaces-spring-security)
2026-12-15T11:59:32.606+01:00  INFO 29596 --- [           main] c.codenotfound.primefaces.SecurityTest   : No active profile set, falling back to 1 default profile: "default"
2026-12-15T11:59:37.990+01:00  INFO 29596 --- [           main] c.codenotfound.primefaces.SecurityTest   : Started SecurityTest in 5.601 seconds (process running for 6.415)
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 12.58 s -- in com.codenotfound.primefaces.SecurityTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

In this tutorial you learned how to secure a PrimeFaces application with Spring Security: a PrimeFaces login page, users with roles, content that depends on the role, a logout button and CSRF protection on every form.

The next tutorial, the [PrimeFaces Login Servlet Filter Example](../jsf-login-servlet-filter/README.md), shows how to build a login without Spring Security, with a servlet filter.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jsf-primefaces/issues).
