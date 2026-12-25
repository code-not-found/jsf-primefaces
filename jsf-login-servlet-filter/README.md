# PrimeFaces Login Servlet Filter Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jsf-login-servlet-filter/)._

This guide walks you through the process of building a login for a [PrimeFaces](https://www.primefaces.org/) application with a [servlet filter](https://jakarta.ee/specifications/servlet/6.1/jakarta-servlet-spec-6.1#filtering) and the HTTP session, without a security framework. It is based on an [answer by BalusC on Stack Overflow](https://stackoverflow.com/a/3842060), and builds on the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md).

## What You Will Build

You will build an application with a login page, a home page that only logged-in users can see, a logout page and a page that everyone can see. A servlet filter guards the pages under `/secured`. An automated test logs in and out in a headless Chrome browser, and checks that the filter also handles the Ajax requests of PrimeFaces when the session is gone.

## What You Need

* About 13 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Google Chrome, for the test. If it is not installed, Selenium downloads a Chrome for Testing build.
* Nothing else: the Maven wrapper downloads Maven for you and the application runs on an embedded Tomcat.

> [!TIP]
> For a real application, use a security framework such as Spring Security, which also handles roles, password hashes and CSRF protection. See the [PrimeFaces Spring Security Example](../jsf-primefaces-spring-security/README.md). This example shows what such a framework does underneath, and works with any servlet container.

## What is a Servlet Filter?

A servlet filter sees a request before the servlet that handles it, here the `FacesServlet`. It can pass the request on to the next filter and the servlet, or answer it itself, for example with a redirect. A filter is mapped to URL patterns, just like a servlet. A login filter checks whether the session contains a logged-in user. If it does, the filter passes the request on. If it doesn't, it redirects the browser to the login page.

## General Project Overview

Tools used:

* Maven 3.10 (provided by the Maven wrapper)
* Spring Boot 4.2
* JoinFaces 6.2
* PrimeFaces 16.0 (managed by JoinFaces)
* Java 25

Our project has the following directory structure:

```text
jsf-login-servlet-filter
├── .mvn/wrapper/maven-wrapper.properties
├── images
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src
    ├── main
    │   ├── java/com/codenotfound/primefaces
    │   │   ├── LoginFilter.java
    │   │   ├── SpringPrimeFacesApplication.java
    │   │   ├── User.java
    │   │   ├── UserManager.java
    │   │   └── UserService.java
    │   └── resources
    │       ├── META-INF/resources
    │       │   ├── secured
    │       │   │   └── home.xhtml
    │       │   ├── login.xhtml
    │       │   ├── logout.xhtml
    │       │   └── unsecured.xhtml
    │       └── application.yml
    └── test
        └── java/com/codenotfound/primefaces
            └── LoginFilterTest.java
```

The `pom.xml` is the one of the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md#maven-setup), which explains it. We don't need any extra dependency: the servlet API comes with the embedded Tomcat.

## The User and the Login

A `User` is a record with the user name and the first and last name. It is `Serializable`, as it is stored in the HTTP session, and a servlet container may write the session to disk or send it to another server.

```java
package com.codenotfound.primefaces;

import java.io.Serializable;

public record User(String userName, String firstName, String lastName) implements Serializable {

  public String fullName() {
    return firstName + " " + lastName;
  }
}
```

The `UserService` checks a user name and password. It knows one user, `john.doe` with password `1234`. A real application looks the user up in a database, in which it only stores a hash of the password.

```java
package com.codenotfound.primefaces;

import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class UserService {

  private record Account(User user, String password) {
  }

  // a real application looks up its users in a database, which only stores password hashes
  private final Map<String, Account> accounts =
      Map.of("john.doe", new Account(new User("john.doe", "John", "Doe"), "1234"));

  public Optional<User> authenticate(String userName, String password) {
    return Optional.ofNullable(accounts.get(userName))
        .filter(account -> account.password().equals(password))
        .map(Account::user);
  }
}
```

The `UserManager` bean is the backing bean of the login form and the logout button:

```java
package com.codenotfound.primefaces;

import java.util.Optional;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named
@RequestScoped
public class UserManager {

  // the name of the session attribute that holds the logged-in user
  public static final String USER = "user";

  private static final Logger LOGGER = LoggerFactory.getLogger(UserManager.class);

  private final UserService userService;

  private String userName;
  private String password;

  public UserManager(UserService userService) {
    this.userService = userService;
  }

  public String login() {
    FacesContext facesContext = FacesContext.getCurrentInstance();
    Optional<User> user = userService.authenticate(userName, password);

    if (user.isEmpty()) {
      LOGGER.info("login failed for '{}'", userName);
      facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
          "Login failed", "Invalid or unknown credentials."));
      return null;
    }

    ExternalContext externalContext = facesContext.getExternalContext();
    // a new session id, so that a session id that an attacker knows doesn't get logged in
    ((HttpServletRequest) externalContext.getRequest()).changeSessionId();
    externalContext.getSessionMap().put(USER, user.get());

    LOGGER.info("login successful for '{}'", userName);
    return "/secured/home.xhtml?faces-redirect=true";
  }

  public String logout() {
    User user = getCurrentUser();
    FacesContext.getCurrentInstance().getExternalContext().invalidateSession();

    LOGGER.info("logout successful for '{}'", user.userName());
    return "/logout.xhtml?faces-redirect=true";
  }

  public User getCurrentUser() {
    return (User) FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
        .get(USER);
  }

  public String getUserName() {
    return userName;
  }

  public void setUserName(String userName) {
    this.userName = userName;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}
```

* `login()` asks the `UserService` to check the user name and password. When they are wrong, it adds a message for the login page, and returns `null` to stay on the page.
* When they are right, it puts the `User` in the session, under the name `user`. That session attribute is what makes the user logged in: the filter and the pages look for it. Then it navigates to the home page. `faces-redirect=true` makes the browser load the home page with a new request, so the URL in the browser is the URL of the home page.
* Before that, it gives the session a new id with [`changeSessionId()`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/http/HttpServletRequest.html#changeSessionId%28%29). That protects against [session fixation](https://community.owasp.org/attacks/Session_fixation): an attacker who managed to give the user a session id before the login, for example in a link, can't use it after the login. In the test, the session cookie changed from `C117AC96...` before the login to `AFEC3F5E...` after it.
* `logout()` invalidates the session, which removes the user, and navigates to the logout page.
* `getCurrentUser()` returns the logged-in user from the session, or `null`.

The bean is `@RequestScoped`: it only holds the user name and password of the login form during one request. The logged-in user lives in the session, not in the bean.

## Create the Login Filter

The `LoginFilter` guards all pages under `/secured`:

```java
package com.codenotfound.primefaces;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.boot.web.servlet.FilterRegistration;
import org.springframework.stereotype.Component;

@Component
@FilterRegistration(urlPatterns = "/secured/*")
public class LoginFilter extends HttpFilter {

  private static final String LOGIN_PAGE = "/login.xhtml";

  @Override
  protected void doFilter(HttpServletRequest request, HttpServletResponse response,
      FilterChain chain) throws IOException, ServletException {
    HttpSession session = request.getSession(false);

    if (session != null && session.getAttribute(UserManager.USER) != null) {
      // the user is logged in, continue with the request
      chain.doFilter(request, response);
    } else if ("partial/ajax".equals(request.getHeader("Faces-Request"))) {
      // an Ajax request of Faces expects an XML answer, also for a redirect
      response.setContentType("text/xml");
      response.setCharacterEncoding("UTF-8");
      response.getWriter().printf(
          "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
              + "<partial-response><redirect url=\"%s\"></redirect></partial-response>",
          request.getContextPath() + LOGIN_PAGE);
    } else {
      response.sendRedirect(request.getContextPath() + LOGIN_PAGE);
    }
  }
}
```

* It extends `HttpFilter`, a base class of the servlet API that gives the `doFilter()` method an `HttpServletRequest` and `HttpServletResponse`.
* `@Component` makes it a Spring bean. Spring Boot registers every `Filter` bean in the embedded Tomcat, for all URLs. [`@FilterRegistration`](https://docs.spring.io/spring-boot/api/java/org/springframework/boot/web/servlet/FilterRegistration.html) sets the URL patterns, so the filter only sees the requests for `/secured/*`.
* `getSession(false)` returns the session without creating one. When the session has a `user`, the filter calls `chain.doFilter()`, so the `FacesServlet` shows the page.
* Otherwise, the filter redirects to the login page.

> [!WARNING]
> Keep the login page outside the URL patterns of the filter. With `urlPatterns = "/*"`, the filter also guards `/login.xhtml`, and redirects the request for the login page to the login page again, endlessly. We tried it: Chrome gives up with `ERR_TOO_MANY_REDIRECTS`. The same goes for the CSS and JavaScript of PrimeFaces under `/jakarta.faces.resource/`, which the login page needs before anyone is logged in.

PrimeFaces sends Ajax requests, for example when you click the `Logout` button. The JavaScript of Faces expects an XML answer to an Ajax request, a `partial-response`. It doesn't follow a normal redirect, so after a session timeout, a click on a button would do nothing at all. We tried this by leaving out the Ajax part of the filter: the test of the Ajax request failed, as the browser stayed on the home page. An Ajax request of Faces has the header `Faces-Request: partial/ajax`. For those requests, the filter sends a `partial-response` with a `redirect`, which the JavaScript of Faces follows.

## Create the Pages

The `login.xhtml` page has a PrimeFaces form with a field for the user name and one for the password. Both are `required`, so Faces shows a message when you leave one empty. The `Login` button calls `userManager.login`.

```xhtml
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml"
  xmlns:f="jakarta.faces.core"
  xmlns:h="jakarta.faces.html"
  xmlns:p="primefaces">

<f:metadata>
  <!-- a user who is already logged in goes straight to the home page -->
  <f:viewAction action="/secured/home.xhtml?faces-redirect=true"
    if="#{userManager.currentUser != null}" />
</f:metadata>

<h:head>
  <title>Login</title>
</h:head>

<h:body>
  <h:form id="login-form">
    <p:messages id="messages" />

    <p:panel id="panel" header="Login">
      <h:panelGrid columns="2">
        <p:outputLabel for="user-name" value="User name:" />
        <p:inputText id="user-name" value="#{userManager.userName}" required="true" />

        <p:outputLabel for="password" value="Password:" />
        <p:password id="password" value="#{userManager.password}" required="true" />
      </h:panelGrid>

      <p:commandButton id="login" value="Login" action="#{userManager.login}"
        update="panel messages" />
    </p:panel>
  </h:form>

  <p><h:link outcome="/unsecured.xhtml" value="A page for everyone" /></p>
</h:body>
</html>
```

The `f:viewAction` in the `f:metadata` runs before the page is shown. When the user is already logged in (the `if` attribute), its action redirects to the home page, so a logged-in user doesn't see the login form again.

The `secured/home.xhtml` page greets the logged-in user and has a `Logout` button. Its URL starts with `/secured`, so the filter guards it. The `fullName()` method of the `User` record is called with parentheses in the expression, as it is a method and not a property:

```xhtml
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml"
  xmlns:h="jakarta.faces.html"
  xmlns:p="primefaces">

<h:head>
  <title>Home</title>
</h:head>

<h:body>
  <h:form id="home-form">
    <p:panel header="Home">
      <p>
        <h:outputText id="welcome-message"
          value="Welcome, #{userManager.currentUser.fullName()}!" />
      </p>

      <p:commandButton id="logout" value="Logout" action="#{userManager.logout}" />
    </p:panel>
  </h:form>
</h:body>
</html>
```

The `logout.xhtml` and `unsecured.xhtml` pages are not under `/secured`, so everyone can see them.

## Run the Application

To run the application, open a command prompt in the project root folder and execute the following command (on Windows, use `mvnw` instead of `./mvnw`):

```bash
./mvnw spring-boot:run
```

Open a web browser and go to [http://localhost:8080/secured/home.xhtml](http://localhost:8080/secured/home.xhtml). You are not logged in, so the filter redirects you to the login page. Log in with a wrong password first:

![Login page with an error](images/login-failed.png)

Then log in with user name `john.doe` and password `1234`. You see the home page:

![Home page of the logged-in user](images/home.png)

The log shows both logins:

```text
2026-12-15T12:04:25.646+01:00  INFO 27016 --- [nio-8081-exec-1] c.codenotfound.primefaces.UserManager    : login failed for 'john.doe'
2026-12-15T12:04:27.227+01:00  INFO 27016 --- [nio-8081-exec-1] c.codenotfound.primefaces.UserManager    : login successful for 'john.doe'
```

Click `Logout` to log out. Stop the application with `Ctrl+C`.

## Test the Login Filter

The `LoginFilterTest` starts the application on a free port and uses a headless Chrome browser, in the same way as the test of the [Hello World example](../jsf-primefaces-hello-world/README.md#test-the-page-in-a-browser):

* `testSecuredPageRedirectsToLoginPage()` checks that the home page needs a login.
* `testLogin()` logs in and checks the welcome message.
* `testLoginFailed()` logs in with a wrong password and checks the message.
* `testLoginPageSendsLoggedInUserHome()` checks the `f:viewAction` of the login page.
* `testUnsecuredPageNeedsNoLogin()` opens the page for everyone.
* `testLogout()` logs out and checks that the home page needs a login again.
* `testAjaxRequestWithoutSessionRedirectsToLoginPage()` deletes the session cookie after the login, as if the session timed out, and clicks the `Logout` button. Its Ajax request reaches the filter without a session, and the browser must end up on the login page.

The login and logout buttons send Ajax requests, after which Faces redirects the browser. The test waits (at most 5 seconds) until the browser shows the URL of the next page.

Chrome checks the passwords that you log in with against the passwords that are known from data breaches. After a login with such a password, like `1234`, it shows a "Change your password" dialog, which blocks all clicks on the page, also in headless mode. Clicks on `Logout` then do nothing. The `profile.password_manager_leak_detection` preference turns that check off.

```java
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
2026-12-15T12:06:00.423+01:00  INFO 10980 --- [           main] c.c.primefaces.LoginFilterTest           : Starting LoginFilterTest using Java 25.0.5.1 with PID 10980 (started by CodeNotFound in D:\repos\jsf-primefaces\jsf-login-servlet-filter)
2026-12-15T12:06:00.424+01:00  INFO 10980 --- [           main] c.c.primefaces.LoginFilterTest           : No active profile set, falling back to 1 default profile: "default"
2026-12-15T12:06:05.274+01:00  INFO 10980 --- [           main] c.c.primefaces.LoginFilterTest           : Started LoginFilterTest in 5.066 seconds (process running for 5.882)
2026-12-15T12:06:06.858+01:00  INFO 10980 --- [o-auto-1-exec-1] c.codenotfound.primefaces.UserManager    : login successful for 'john.doe'
2026-12-15T12:06:09.209+01:00  INFO 10980 --- [o-auto-1-exec-8] c.codenotfound.primefaces.UserManager    : login successful for 'john.doe'
2026-12-15T12:06:10.359+01:00  INFO 10980 --- [o-auto-1-exec-3] c.codenotfound.primefaces.UserManager    : login failed for 'john.doe'
2026-12-15T12:06:11.596+01:00  INFO 10980 --- [o-auto-1-exec-7] c.codenotfound.primefaces.UserManager    : login successful for 'john.doe'
2026-12-15T12:06:12.791+01:00  INFO 10980 --- [o-auto-1-exec-9] c.codenotfound.primefaces.UserManager    : login successful for 'john.doe'
2026-12-15T12:06:13.351+01:00  INFO 10980 --- [o-auto-1-exec-8] c.codenotfound.primefaces.UserManager    : logout successful for 'john.doe'
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 13.67 s -- in com.codenotfound.primefaces.LoginFilterTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

In this tutorial you learned how to build a login with a servlet filter and the HTTP session, how to register the filter for some URLs with Spring Boot, how to protect against session fixation and how to redirect the Ajax requests of PrimeFaces.

The next tutorial, the [PrimeFaces Selenium Testing Example](../jsf-primefaces-unit-testing-selenium/README.md), shows how to keep Selenium tests of PrimeFaces pages readable with page objects.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jsf-primefaces/issues).
