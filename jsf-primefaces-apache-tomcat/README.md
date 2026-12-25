# PrimeFaces on Apache Tomcat Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jsf-primefaces-apache-tomcat/)._

This guide walks you through the process of building a [PrimeFaces](https://www.primefaces.org/) application for [Jakarta Faces](https://jakarta.ee/specifications/faces/4.1/) without Spring Boot, as a WAR file that runs on [Apache Tomcat](https://tomcat.apache.org/). It shows what Spring Boot and JoinFaces did for us in the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md): adding a Faces implementation and a dependency injection container to the application.

## What You Will Build

You will build the Hello World page as a plain Jakarta EE web application, with Mojarra as the Faces implementation and Weld for CDI. An integration test installs Tomcat, deploys the WAR on it and checks the page in a headless Chrome browser.

## What You Need

* About 11 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Google Chrome, for the test. If it is not installed, Selenium downloads a Chrome for Testing build.
* Nothing else: the Maven wrapper downloads Maven for you, and the Cargo Maven plugin downloads Tomcat.

> [!TIP]
> If you want to learn more about PrimeFaces, head over to the [PrimeFaces tutorials page](../README.md).

## What Does Tomcat Provide?

Apache Tomcat is not a full Jakarta EE application server. It is a **servlet container**: it implements [a few of the Jakarta EE specifications](https://tomcat.apache.org/whichversion.html), such as Servlet, Expression Language (EL) and WebSocket. Jakarta Faces and CDI (Contexts and Dependency Injection, which Faces 4 needs to find its beans) are not among them. A Faces application on Tomcat therefore brings them along, as libraries in its WAR file:

* [Mojarra](https://github.com/eclipse-ee4j/mojarra), the Eclipse implementation of Jakarta Faces. The other implementation is [Apache MyFaces](https://myfaces.apache.org/).
* [Weld](https://weld.cdi-spec.org/), the reference implementation of CDI, in its version for servlet containers.
* PrimeFaces.

In the Spring Boot examples, the JoinFaces starter brings Mojarra along, and Spring manages the beans instead of a CDI container. Full application servers such as [WildFly](../jsf-primefaces-wildfly/README.md) provide Faces and CDI themselves.

## General Project Overview

Tools used:

* Maven 3.10 (provided by the Maven wrapper)
* Mojarra 4.1 (Jakarta Faces 4.1)
* Weld 6.0 (CDI 4.1)
* PrimeFaces 16.0
* Apache Tomcat 11.0
* Java 25

Our project has the following directory structure:

```text
jsf-primefaces-apache-tomcat
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src
    ├── main
    │   ├── java/com/codenotfound/primefaces
    │   │   └── HelloWorld.java
    │   └── webapp
    │       ├── WEB-INF
    │       │   ├── beans.xml
    │       │   └── web.xml
    │       └── helloworld.xhtml
    └── test
        └── java/com/codenotfound/primefaces
            └── HelloWorldIT.java
```

## Maven Setup

Without Spring Boot, there is no parent POM that manages the versions for us, so the `pom.xml` sets them all in its `properties`:

* `<packaging>war</packaging>` makes Maven build a WAR file. `<finalName>` drops the version from its name, so Tomcat deploys it at `/jsf-primefaces-apache-tomcat`.
* `maven.compiler.release` makes the compiler produce code for the Java version in `java.version`.
* `jakarta.faces` is Mojarra: it contains both the Jakarta Faces API and its implementation. `weld-servlet-shaded` is Weld for servlet containers, in one jar with the CDI API. Both have the default `compile` scope, so they end up in `WEB-INF/lib` of the WAR, next to PrimeFaces. The Servlet, EL and WebSocket APIs that Mojarra needs come from Tomcat.
* [JUnit](https://junit.org/), [AssertJ](https://docs.assertj.dev/) and [Selenium](https://www.selenium.dev/) are the test libraries. The `junit-bom` and `selenium-bom` manage the versions of their modules.
* The compiler, WAR and Surefire plugins get a version too. Maven has default versions for them, but these depend on the Maven version.

The rest of the build is the same as in the [PrimeFaces on a Standalone Tomcat Example](../jsf-primefaces-standalone-tomcat/README.md#test-on-tomcat), which explains it: the `build-helper-maven-plugin` reserves free ports, the [Cargo](https://codehaus-cargo.github.io/cargo/Maven+3+Plugin.html) plugin installs Tomcat (in the version of the `tomcat.version` property), deploys the WAR and starts Tomcat before the integration test and stops it afterwards, and the `maven-failsafe-plugin` runs the integration test.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>com.codenotfound</groupId>
  <artifactId>jsf-primefaces-apache-tomcat</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>war</packaging>

  <name>jsf-primefaces-apache-tomcat</name>
  <description>PrimeFaces on Apache Tomcat Example</description>
  <url>https://github.com/code-not-found/jsf-primefaces/tree/master/jsf-primefaces-apache-tomcat</url>

  <properties>
    <java.version>25</java.version>
    <maven.compiler.release>${java.version}</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>

    <mojarra.version>4.1.23</mojarra.version>
    <weld.version>6.0.5.Final</weld.version>
    <primefaces.version>16.0.5</primefaces.version>
    <tomcat.version>11.0.30</tomcat.version>

    <junit.version>6.1.3</junit.version>
    <assertj.version>3.27.7</assertj.version>
    <selenium.version>4.55.0</selenium.version>

    <maven-compiler-plugin.version>3.16.0</maven-compiler-plugin.version>
    <maven-war-plugin.version>3.5.1</maven-war-plugin.version>
    <maven-surefire-plugin.version>3.7.0</maven-surefire-plugin.version>
    <maven-failsafe-plugin.version>3.7.0</maven-failsafe-plugin.version>
    <build-helper-maven-plugin.version>3.9.0</build-helper-maven-plugin.version>
    <cargo-maven3-plugin.version>1.10.30</cargo-maven3-plugin.version>
  </properties>

  <dependencyManagement>
    <dependencies>
      <dependency>
        <groupId>org.junit</groupId>
        <artifactId>junit-bom</artifactId>
        <version>${junit.version}</version>
        <type>pom</type>
        <scope>import</scope>
      </dependency>
      <dependency>
        <groupId>org.seleniumhq.selenium</groupId>
        <artifactId>selenium-bom</artifactId>
        <version>${selenium.version}</version>
        <type>pom</type>
        <scope>import</scope>
      </dependency>
    </dependencies>
  </dependencyManagement>

  <dependencies>
    <!-- Tomcat is a servlet container: it doesn't provide Jakarta Faces and CDI, so the WAR
      contains them -->
    <dependency>
      <groupId>org.glassfish</groupId>
      <artifactId>jakarta.faces</artifactId>
      <version>${mojarra.version}</version>
    </dependency>
    <dependency>
      <groupId>org.jboss.weld.servlet</groupId>
      <artifactId>weld-servlet-shaded</artifactId>
      <version>${weld.version}</version>
    </dependency>
    <dependency>
      <groupId>org.primefaces</groupId>
      <artifactId>primefaces</artifactId>
      <version>${primefaces.version}</version>
    </dependency>

    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.assertj</groupId>
      <artifactId>assertj-core</artifactId>
      <version>${assertj.version}</version>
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
    <!-- the name of the WAR file, and so the context path on Tomcat -->
    <finalName>${project.artifactId}</finalName>
    <plugins>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-compiler-plugin</artifactId>
        <version>${maven-compiler-plugin.version}</version>
      </plugin>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-war-plugin</artifactId>
        <version>${maven-war-plugin.version}</version>
      </plugin>
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-surefire-plugin</artifactId>
        <version>${maven-surefire-plugin.version}</version>
      </plugin>
      <!-- picks free ports for the Tomcat of the integration test -->
      <plugin>
        <groupId>org.codehaus.mojo</groupId>
        <artifactId>build-helper-maven-plugin</artifactId>
        <version>${build-helper-maven-plugin.version}</version>
        <executions>
          <execution>
            <id>reserve-ports</id>
            <phase>pre-integration-test</phase>
            <goals>
              <goal>reserve-network-port</goal>
            </goals>
            <configuration>
              <portNames>
                <portName>tomcat.http.port</portName>
                <portName>tomcat.shutdown.port</portName>
                <portName>tomcat.ajp.port</portName>
              </portNames>
            </configuration>
          </execution>
        </executions>
      </plugin>
      <!-- installs Apache Tomcat, deploys the WAR on it and starts it before the integration test,
        and stops it afterwards -->
      <plugin>
        <groupId>org.codehaus.cargo</groupId>
        <artifactId>cargo-maven3-plugin</artifactId>
        <version>${cargo-maven3-plugin.version}</version>
        <configuration>
          <container>
            <containerId>tomcat11x</containerId>
            <artifactInstaller>
              <groupId>org.apache.tomcat</groupId>
              <artifactId>tomcat</artifactId>
              <version>${tomcat.version}</version>
            </artifactInstaller>
            <!-- the log of Tomcat and the application, instead of the Maven output -->
            <output>${project.build.directory}/cargo/tomcat.log</output>
          </container>
          <configuration>
            <properties>
              <cargo.servlet.port>${tomcat.http.port}</cargo.servlet.port>
              <cargo.rmi.port>${tomcat.shutdown.port}</cargo.rmi.port>
              <cargo.tomcat.ajp.port>${tomcat.ajp.port}</cargo.tomcat.ajp.port>
              <!-- the options that the startup scripts of Tomcat (catalina.sh, catalina.bat) set,
                which Cargo doesn't use: for the memory leak detection and the native library -->
              <cargo.jvmargs>
                --add-opens=java.base/java.lang=ALL-UNNAMED
                --add-opens=java.base/java.lang.reflect=ALL-UNNAMED
                --add-opens=java.base/java.io=ALL-UNNAMED
                --add-opens=java.base/java.util=ALL-UNNAMED
                --add-opens=java.base/java.util.concurrent=ALL-UNNAMED
                --add-opens=java.rmi/sun.rmi.transport=ALL-UNNAMED
                --enable-native-access=ALL-UNNAMED
              </cargo.jvmargs>
            </properties>
          </configuration>
        </configuration>
        <executions>
          <execution>
            <id>start-tomcat</id>
            <phase>pre-integration-test</phase>
            <goals>
              <goal>start</goal>
            </goals>
          </execution>
          <execution>
            <id>stop-tomcat</id>
            <phase>post-integration-test</phase>
            <goals>
              <goal>stop</goal>
            </goals>
          </execution>
          <!-- ./mvnw package cargo:run uses the default ports of Tomcat instead -->
          <execution>
            <id>default-cli</id>
            <configuration>
              <configuration>
                <properties>
                  <cargo.servlet.port>8080</cargo.servlet.port>
                  <cargo.rmi.port>8005</cargo.rmi.port>
                  <cargo.tomcat.ajp.port>8009</cargo.tomcat.ajp.port>
                </properties>
              </configuration>
            </configuration>
          </execution>
        </executions>
      </plugin>
      <!-- runs the integration tests (*IT classes) against the application on Tomcat -->
      <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-failsafe-plugin</artifactId>
        <version>${maven-failsafe-plugin.version}</version>
        <executions>
          <execution>
            <goals>
              <goal>integration-test</goal>
              <goal>verify</goal>
            </goals>
          </execution>
        </executions>
        <configuration>
          <systemPropertyVariables>
            <app.url>http://localhost:${tomcat.http.port}/${project.build.finalName}</app.url>
          </systemPropertyVariables>
        </configuration>
      </plugin>
    </plugins>
  </build>

</project>
```

> [!NOTE]
> The previous version of this example used the `tomcat7-maven-plugin` to run Tomcat. Its last release dates from 2013 and only supports Tomcat 7, which doesn't run Jakarta EE applications. Cargo supports all Tomcat versions, as well as other servers such as Jetty and WildFly.

## Create the Backing Bean

The `HelloWorld` bean is the same as in the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md#create-the-backing-bean). This time, it is a real CDI bean. Weld finds it because of its scope annotation, `@RequestScoped`, and creates a new one for every request. `@Named` gives it the name `helloWorld`, which the page uses.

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

> [!NOTE]
> Older JSF versions had their own beans, with `@ManagedBean` from the `javax.faces.bean` package. The previous version of this example used them. They were deprecated in favor of CDI and removed in Jakarta Faces 4.0.

Weld only looks for beans in our classes when they have a `beans.xml` file, which makes them a [bean archive](https://jakarta.ee/specifications/cdi/4.1/jakarta-cdi-spec-4.1#bean_archive). In a WAR it goes in `WEB-INF`. With `bean-discovery-mode="annotated"`, only classes with a bean defining annotation, such as a scope annotation like `@RequestScoped`, become beans. Without the file, Weld doesn't know our bean, and the page fails with `Target Unreachable, identifier [helloWorld] resolved to null`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="https://jakarta.ee/xml/ns/jakartaee"
  xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee https://jakarta.ee/xml/ns/jakartaee/beans_4_1.xsd"
  version="4.1" bean-discovery-mode="annotated">
</beans>
```

## Configure the Web Application

The page is the same `helloworld.xhtml` as in the Hello World example, in `src/main/webapp`, the root of the web application.

A classic JSF application registers the `FacesServlet` in its `web.xml`, as the previous version of this example did. That is no longer needed: when Tomcat starts the application, Mojarra registers the `FacesServlet` itself, for the URLs `/faces/*`, `*.jsf`, `*.faces` and `*.xhtml`. Weld starts itself in the same way. Both have a `ServletContainerInitializer`, which Tomcat calls for every library in `WEB-INF/lib` that has one.

We only need a `web.xml` for the welcome page: the root URL of the application shows `helloworld.xhtml`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee"
  xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="https://jakarta.ee/xml/ns/jakartaee https://jakarta.ee/xml/ns/jakartaee/web-app_6_1.xsd"
  version="6.1">

  <!-- the page that the root URL of the application shows -->
  <welcome-file-list>
    <welcome-file>helloworld.xhtml</welcome-file>
  </welcome-file-list>
</web-app>
```

## Run the Application

To run the application, open a command prompt in the project folder and execute the following command (on Windows, use `mvnw` instead of `./mvnw`):

```bash
./mvnw package cargo:run
```

Maven builds the WAR, and Cargo downloads Tomcat, deploys the WAR on it and starts Tomcat on port 8080. The execution with the id `default-cli` in the `pom.xml` gives the Tomcat that you start from the command line the usual ports.

```text
[INFO] --- cargo:1.10.30:run (default-cli) @ jsf-primefaces-apache-tomcat ---
[INFO] Resolved container artifact org.codehaus.cargo:cargo-core-container-tomcat:jar:1.10.30 for container tomcat11x
[INFO] Tomcat 11.0.30 starting...
[WARNING] The Tomcat embedded container does not support changing any of the logging-related properties. Please set these in the host JVM, or use an installed local container instead.
[INFO] Deploying [D:\repos\jsf-primefaces\jsf-primefaces-apache-tomcat\target\jsf-primefaces-apache-tomcat.war] to [D:\repos\jsf-primefaces\jsf-primefaces-apache-tomcat\target\cargo\configurations\tomcat11x\webapps]...
[INFO] Tomcat 11.0.30 started on port [8080]
[INFO] The cargo:run mojo will wait until a TERM signal is received, container will also be stopped at that point.
```

Tomcat writes its log, with the log of Weld, Mojarra and PrimeFaces, to `target/cargo/tomcat.log`:

```text
Dec 15, 2026 12:50:47 PM org.apache.catalina.startup.VersionLoggerListener log
INFO: Server version name:   Apache Tomcat/11.0.30
Dec 15, 2026 12:50:48 PM org.apache.catalina.startup.HostConfig deployWAR
INFO: Deploying web application archive [D:\repos\jsf-primefaces\jsf-primefaces-apache-tomcat\target\cargo\configurations\tomcat11x\webapps\jsf-primefaces-apache-tomcat.war]
Dec 15, 2026 12:50:50 PM org.jboss.weld.environment.servlet.EnhancedListener onStartup
INFO: WELD-ENV-001008: Initialize Weld using ServletContainerInitializer
Dec 15, 2026 12:50:50 PM org.jboss.weld.bootstrap.WeldStartup <clinit>
INFO: WELD-000900: 6.0.5 (Final)
Dec 15, 2026 12:50:53 PM com.sun.faces.config.ConfigureListener contextInitialized
INFO: Initializing Mojarra 4.1.23 for context '/jsf-primefaces-apache-tomcat'
Dec 15, 2026 12:50:54 PM org.primefaces.webapp.PostConstructApplicationEventListener processEvent
INFO: Running on PrimeFaces 16.0.5
Dec 15, 2026 12:50:54 PM org.apache.catalina.startup.HostConfig deployWAR
INFO: Deployment of web application archive [D:\repos\jsf-primefaces\jsf-primefaces-apache-tomcat\target\cargo\configurations\tomcat11x\webapps\jsf-primefaces-apache-tomcat.war] has finished in [6,227] ms
Dec 15, 2026 12:50:54 PM org.apache.coyote.AbstractProtocol start
INFO: Starting ProtocolHandler ["http-nio-8080"]
Dec 15, 2026 12:50:54 PM org.apache.catalina.startup.Catalina start
INFO: Server startup in [6587] milliseconds
```

Open a web browser and go to [http://localhost:8080/jsf-primefaces-apache-tomcat/](http://localhost:8080/jsf-primefaces-apache-tomcat/). The welcome page shows the form with the default names:

![PrimeFaces Hello World page](../jsf-primefaces-hello-world/images/hello-world-page.png)

Enter a first and last name and click `Submit`. The dialog shows the greeting:

![PrimeFaces Hello World greeting dialog](../jsf-primefaces-hello-world/images/hello-world-greeting.png)

Stop Tomcat with `Ctrl+C`.

To deploy the application on a Tomcat that you installed yourself, copy `target/jsf-primefaces-apache-tomcat.war` to its `webapps` folder. The [PrimeFaces on a Standalone Tomcat Example](../jsf-primefaces-standalone-tomcat/README.md#deploy-the-war-on-tomcat) shows how.

## Test on Tomcat

The `HelloWorldIT` is the integration test of the [PrimeFaces on a Standalone Tomcat Example](../jsf-primefaces-standalone-tomcat/README.md#test-on-tomcat), which explains it. It opens the root URL of the application instead of the page, so it also checks the welcome page.

```java
package com.codenotfound.primefaces;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

class HelloWorldIT {

  // the URL of the application on Tomcat, which the Failsafe plugin passes on (see pom.xml)
  private static final String APP_URL = System.getProperty("app.url");

  // a field, as Java only keeps the level of a logger as long as the logger is referenced
  private static final Logger DEVTOOLS_LOGGER = Logger.getLogger("org.openqa.selenium.devtools");

  private WebDriver driver;

  @BeforeAll
  static void hideDevToolsWarning() {
    // the test doesn't use the Chrome DevTools Protocol, so hide the warning that Selenium has
    // no DevTools support for the installed Chrome version
    DEVTOOLS_LOGGER.setLevel(Level.SEVERE);
  }

  @BeforeEach
  void setUp() {
    // Chrome without a window, so the test also runs on a build server
    driver = new ChromeDriver(new ChromeOptions().addArguments("--headless"));
    // the root URL, which shows the welcome page
    driver.get(APP_URL + "/");
  }

  @AfterEach
  void tearDown() {
    driver.quit();
  }

  @Test
  void testShowGreeting() {
    WebElement firstName = driver.findElement(By.id("helloworld-form:first-name"));
    firstName.clear();
    firstName.sendKeys("Jane");
    driver.findElement(By.id("helloworld-form:submit")).click();

    WebElement greeting = new WebDriverWait(driver, Duration.ofSeconds(5))
        .until(ExpectedConditions.visibilityOfElementLocated(By.id("helloworld-form:greeting")));
    assertThat(greeting.getText()).isEqualTo("Hello Jane Doe!");
  }
}
```

To run the test, execute the following command:

```bash
./mvnw verify
```

The result is a successful build, in which Cargo starts Tomcat, the test checks the greeting and Cargo stops Tomcat again.

```text
[INFO] --- build-helper:3.9.0:reserve-network-port (reserve-ports) @ jsf-primefaces-apache-tomcat ---
[INFO] Reserved port 51764 for tomcat.http.port
[INFO] Reserved port 51765 for tomcat.shutdown.port
[INFO] Reserved port 51766 for tomcat.ajp.port
[INFO] --- cargo:1.10.30:start (start-tomcat) @ jsf-primefaces-apache-tomcat ---
[INFO] Resolved container artifact org.codehaus.cargo:cargo-core-container-tomcat:jar:1.10.30 for container tomcat11x
[INFO] Tomcat 11.0.30 starting...
[WARNING] The Tomcat embedded container does not support changing any of the logging-related properties. Please set these in the host JVM, or use an installed local container instead.
[INFO] Deploying [D:\repos\jsf-primefaces\jsf-primefaces-apache-tomcat\target\jsf-primefaces-apache-tomcat.war] to [D:\repos\jsf-primefaces\jsf-primefaces-apache-tomcat\target\cargo\configurations\tomcat11x\webapps]...
[INFO] Tomcat 11.0.30 started on port [51764]
[INFO] --- failsafe:3.7.0:integration-test (default) @ jsf-primefaces-apache-tomcat ---
[INFO] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[INFO]  T E S T S
[INFO] Running com.codenotfound.primefaces.HelloWorldIT
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.031 s -- in com.codenotfound.primefaces.HelloWorldIT
[INFO] Results:
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] --- cargo:1.10.30:stop (stop-tomcat) @ jsf-primefaces-apache-tomcat ---
[INFO] Tomcat 11.0.30 is stopping...
[INFO] Tomcat 11.0.30 is stopped
[INFO] --- failsafe:3.7.0:verify (default) @ jsf-primefaces-apache-tomcat ---
[INFO] BUILD SUCCESS
```

> [!NOTE]
> The `WARNING` about the "Tomcat embedded container" is not correct: we use an installed Tomcat, which takes the logging settings. Cargo 1.10.30 prints it whenever the `output` of a Tomcat container is set.

In this tutorial you learned which libraries a PrimeFaces application needs on Tomcat, how Mojarra and Weld start themselves, and how to run and test the application on Tomcat with Cargo.

The next tutorial, the [PrimeFaces on Jetty Example](../jsf-primefaces-jetty/README.md), runs the same application on Jetty.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jsf-primefaces/issues).
