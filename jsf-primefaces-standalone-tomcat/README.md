# PrimeFaces on a Standalone Tomcat Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jsf-primefaces-standalone-tomcat/)._

This guide walks you through the process of packaging a [PrimeFaces](https://www.primefaces.org/) application, built with [Spring Boot](https://spring.io/projects/spring-boot) and [JoinFaces](https://github.com/joinfaces/joinfaces), as a WAR file and deploying it on a standalone [Apache Tomcat](https://tomcat.apache.org/). It is the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md) again, but instead of running on the Tomcat embedded in the application, it runs on a Tomcat that you install yourself, as many companies still do.

## What You Will Build

You will build a WAR file that you can deploy on Tomcat 11, and that you can also still start on its own with `java -jar`. An integration test installs a Tomcat, deploys the WAR on it and checks the Hello World page in a headless Chrome browser.

## What You Need

* About 13 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Google Chrome, for the test. If it is not installed, Selenium downloads a Chrome for Testing build.
* Nothing else: the Maven wrapper downloads Maven for you, and the test downloads Tomcat. To deploy the WAR by hand, you can [download Tomcat 11](https://tomcat.apache.org/download-11.cgi).

> [!TIP]
> If you want to learn more about PrimeFaces, head over to the [PrimeFaces tutorials page](../README.md).

## Embedded or Standalone?

A Spring Boot application normally brings its own server: the Tomcat that runs the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md) is a library in the jar, started by the `main()` method. That is the easiest way to run it, and the way the other tutorials in this repository work.

Before Spring Boot, a Java web application was a **WAR** (web application archive) file, deployed on a server that runs many applications and that is installed and managed separately. Spring Boot still supports this [traditional deployment](https://docs.spring.io/spring-boot/how-to/deployment/traditional-deployment.html). It takes three changes to the Hello World example:

1. Package the application as a WAR instead of a jar.
2. Leave the embedded Tomcat out of the WAR, as the server provides it.
3. Let the server start the application, as it doesn't call our `main()` method.

The [JoinFaces documentation](https://docs.joinfaces.org/current/reference/#_traditional_war_deployment) describes the same steps for JoinFaces, with one limitation that we come back to below.

## General Project Overview

Tools used:

* Maven 3.10 (provided by the Maven wrapper)
* Spring Boot 4.2
* JoinFaces 6.2
* PrimeFaces 16.0 (managed by JoinFaces)
* Apache Tomcat 11.0 (managed by Spring Boot)
* Java 25

Our project has the following directory structure:

```text
jsf-primefaces-standalone-tomcat
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src
    ├── main
    │   ├── java/com/codenotfound/primefaces
    │   │   ├── HelloWorld.java
    │   │   └── SpringPrimeFacesApplication.java
    │   ├── resources
    │   │   └── application.yml
    │   └── webapp
    │       └── helloworld.xhtml
    └── test
        └── java/com/codenotfound/primefaces
            └── HelloWorldIT.java
```

The `HelloWorld` bean, the `application.yml` and the page are the same as in the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md), which explains them. Only the page moved: in a WAR, the web content goes in `src/main/webapp`, the root of the web application, instead of `src/main/resources/META-INF/resources`.

## Maven Setup

The `pom.xml` starts from the one of the Hello World example. These are the differences:

* `<packaging>war</packaging>` makes Maven build a WAR file instead of a jar.
* `spring-boot-starter-tomcat` has the `provided` scope. The JoinFaces starter already brings it in, but with the `compile` scope. As we declare it ourselves, our scope wins: the embedded Tomcat is there to compile and run the code, but it is not in `WEB-INF/lib`, so the WAR doesn't carry a second Tomcat onto the server.
* `<finalName>` drops the version from the name of the WAR file: `target/jsf-primefaces-standalone-tomcat.war`. Tomcat uses the file name as the [context path](https://tomcat.apache.org/tomcat-11.0-doc/config/context.html#Naming), so the application is available at `/jsf-primefaces-standalone-tomcat` instead of `/jsf-primefaces-standalone-tomcat-0.0.1-SNAPSHOT`.
* The test dependencies are the same, but the test is an integration test that runs against the application on a real Tomcat. The `build-helper-maven-plugin`, `cargo-maven3-plugin` and `maven-failsafe-plugin` take care of that. [Testing on Tomcat](#test-on-tomcat) below explains them.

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
  <artifactId>jsf-primefaces-standalone-tomcat</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>war</packaging>

  <name>jsf-primefaces-standalone-tomcat</name>
  <description>PrimeFaces on a Standalone Tomcat Example</description>
  <url>https://github.com/code-not-found/jsf-primefaces/tree/master/jsf-primefaces-standalone-tomcat</url>

  <properties>
    <java.version>25</java.version>
    <joinfaces.version>6.2.0</joinfaces.version>
    <cargo-maven3-plugin.version>1.10.30</cargo-maven3-plugin.version>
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
    <!-- the Tomcat to which we deploy the WAR provides these -->
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-tomcat</artifactId>
      <scope>provided</scope>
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
    <!-- the name of the WAR file, and so the context path on Tomcat -->
    <finalName>${project.artifactId}</finalName>
    <plugins>
      <plugin>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-maven-plugin</artifactId>
      </plugin>
      <!-- picks free ports for the Tomcat of the integration test -->
      <plugin>
        <groupId>org.codehaus.mojo</groupId>
        <artifactId>build-helper-maven-plugin</artifactId>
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
            <!-- the same Tomcat version as the embedded Tomcat of Spring Boot -->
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

The `spring-boot-maven-plugin` still repackages the WAR into an [executable WAR](https://docs.spring.io/spring-boot/specification/executable-jar/nested-jars.html#appendix.executable-jar.nested-jars.war-structure). It moves the `provided` dependencies to `WEB-INF/lib-provided`: a server ignores that folder, but `java -jar` uses it. The same file can be deployed on Tomcat and run on its own.

## Spring Boot Setup

When Tomcat deploys a WAR, it calls the `onStartup()` method of the [`ServletContainerInitializer`](https://jakarta.ee/specifications/servlet/6.1/apidocs/jakarta.servlet/jakarta/servlet/ServletContainerInitializer.html)s that it finds in the libraries of the application. Spring has one, and it hands over to every class that implements Spring's `WebApplicationInitializer`.

That is why our `SpringPrimeFacesApplication` now extends [`SpringBootServletInitializer`](https://docs.spring.io/spring-boot/api/java/org/springframework/boot/web/servlet/support/SpringBootServletInitializer.html), a `WebApplicationInitializer` that starts Spring Boot inside the server. In `configure()` we tell it which class holds the configuration: our `@SpringBootApplication` class itself. The `main()` method stays, for `java -jar` and `./mvnw spring-boot:run`.

```java
package com.codenotfound.primefaces;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
public class SpringPrimeFacesApplication extends SpringBootServletInitializer {

  // called by Tomcat (through SpringBootServletInitializer) when it deploys the WAR
  @Override
  protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
    return application.sources(SpringPrimeFacesApplication.class);
  }

  // called when you run the application yourself, with the embedded Tomcat
  public static void main(String[] args) {
    SpringApplication.run(SpringPrimeFacesApplication.class, args);
  }
}
```

On Tomcat, Spring Boot doesn't start a server: it registers the servlets and filters of the application with the Tomcat that started it. There is one exception. Mojarra has a `ServletContainerInitializer` of its own, which registers the `FacesServlet` before Spring Boot starts, for the URLs `/faces/*`, `*.jsf`, `*.faces` and `*.xhtml`. When Spring Boot then tries to register the `FacesServlet` of JoinFaces, the name is taken and it skips it, with the message `Servlet FacesServlet was not registered (possibly already registered?)` (logged at `INFO`, so our `application.yml` hides it).

That is the limitation the JoinFaces documentation warns about: the `joinfaces.faces-servlet.*` properties have no effect in a WAR. To change the mapping of the `FacesServlet`, declare it in a `WEB-INF/web.xml`. The other `joinfaces.*` properties, which set the context parameters of Faces and PrimeFaces, work as usual.

> [!NOTE]
> On a full Jakarta EE server, such as WildFly or Open Liberty, the server provides Jakarta Faces itself, and the JoinFaces documentation advises to mark those libraries as `provided` too. The [PrimeFaces on WildFly Example](../jsf-primefaces-wildfly/README.md) runs PrimeFaces without Spring Boot on such a server.

## Deploy the WAR on Tomcat

Build the WAR (on Windows, use `mvnw` instead of `./mvnw`):

```bash
./mvnw package
```

Spring Boot 4.2 is built for [Tomcat 11](https://tomcat.apache.org/whichversion.html), which implements Servlet 6.1 of Jakarta EE 11. Download Tomcat 11 from the [Tomcat download page](https://tomcat.apache.org/download-11.cgi), unzip it, and copy `target/jsf-primefaces-standalone-tomcat.war` to its `webapps` folder. Then start Tomcat from its `bin` folder, with `catalina.bat run` on Windows or `./catalina.sh run` on Linux and macOS. Tomcat needs to know where your JDK is, through the `JAVA_HOME` environment variable.

Tomcat unpacks the WAR, deploys it and starts Spring Boot. The log shows both, between the lines of Tomcat:

```text
15-Dec-2026 12:26:03.828 INFO [main] org.apache.catalina.startup.VersionLoggerListener.log Server version name:   Apache Tomcat/11.0.27
...
15-Dec-2026 12:26:04.065 INFO [main] org.apache.catalina.startup.HostConfig.deployWAR Deploying web application archive [C:\tools\apache-tomcat-11.0.27\webapps\jsf-primefaces-standalone-tomcat.war]
...
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v4.2.1)

2026-12-15T12:26:12.459+01:00  INFO 22412 --- [           main] c.c.p.SpringPrimeFacesApplication        : Started SpringPrimeFacesApplication in 2.478 seconds (process running for 9.688)
15-Dec-2026 12:26:17.019 INFO [main] org.apache.catalina.startup.HostConfig.deployWAR Deployment of web application archive [C:\tools\apache-tomcat-11.0.27\webapps\jsf-primefaces-standalone-tomcat.war] has finished in [12,954] ms
15-Dec-2026 12:26:17.899 INFO [main] org.apache.coyote.AbstractProtocol.start Starting ProtocolHandler ["http-nio-8080"]
15-Dec-2026 12:26:17.913 INFO [main] org.apache.catalina.startup.Catalina.start Server startup in [13891] milliseconds
```

Open a web browser and go to [http://localhost:8080/jsf-primefaces-standalone-tomcat/helloworld.xhtml](http://localhost:8080/jsf-primefaces-standalone-tomcat/helloworld.xhtml). The page shows the form with the default names:

![PrimeFaces Hello World page](../jsf-primefaces-hello-world/images/hello-world-page.png)

Enter a first and last name and click `Submit`. The dialog shows the greeting:

![PrimeFaces Hello World greeting dialog](../jsf-primefaces-hello-world/images/hello-world-greeting.png)

Stop Tomcat with `Ctrl+C`.

> [!TIP]
> You don't have to install Tomcat to try the WAR. `./mvnw package cargo:run` lets the Cargo plugin, which the test uses, download Tomcat, deploy the WAR and start it on port 8080 until you press `Ctrl+C`. `java -jar target/jsf-primefaces-standalone-tomcat.war` starts the application on its embedded Tomcat instead, at [http://localhost:8080/helloworld.xhtml](http://localhost:8080/helloworld.xhtml).

## Test on Tomcat

The test of the Hello World example uses `@SpringBootTest`, which starts the application in the test itself, on the embedded Tomcat. That would not test our WAR. Here, the test is an **integration test** against the WAR deployed on a real Tomcat, which Maven installs and starts for it. Four plugins in the `pom.xml` work together, in the phases of the [Maven build lifecycle](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html):

1. In the `package` phase, the `maven-war-plugin` builds the WAR and the `spring-boot-maven-plugin` repackages it.
2. In the `pre-integration-test` phase, the [`build-helper-maven-plugin`](https://www.mojohaus.org/build-helper-maven-plugin/reserve-network-port-mojo.html) finds three free ports and puts them in the properties `tomcat.http.port`, `tomcat.shutdown.port` and `tomcat.ajp.port`. Then the [Cargo](https://codehaus-cargo.github.io/cargo/Maven+3+Plugin.html) `start` goal downloads Tomcat (the `artifactInstaller` takes the Tomcat distribution from Maven Central, in the version of the embedded Tomcat of Spring Boot), configures it with these ports, deploys the WAR and starts it.
3. In the `integration-test` phase, the [`maven-failsafe-plugin`](https://maven.apache.org/surefire/maven-failsafe-plugin/) runs the tests whose class name ends with `IT`. It passes the URL of the application in the `app.url` system property.
4. In the `post-integration-test` phase, Cargo stops Tomcat. Only after that, in the `verify` phase, Failsafe fails the build if a test failed: Tomcat is always stopped.

Some details of the Cargo configuration:

* The startup scripts of Tomcat (`catalina.sh` and `catalina.bat`) pass a few JVM options to Java, which Cargo doesn't use. Without them, Tomcat logs warnings on Java 25: when it loads its native library (`--enable-native-access`), and when it stops an application, as it can't look into the JDK internals to find memory leaks (`--add-opens`). `cargo.jvmargs` adds the same options as the scripts.
* `output` writes the log of Tomcat, including the log of the application, to `target/cargo/tomcat.log` instead of the Maven output. Look there when the test fails.
* The execution with the id `default-cli` holds the configuration for a goal that you start from the command line, such as `./mvnw package cargo:run`. It replaces the reserved ports, which only get a value when the integration test runs, by the usual ports of Tomcat.

The `HelloWorldIT` is the first test of the Hello World example, with a few changes:

* It is a plain JUnit test, without `@SpringBootTest`: the application runs in Tomcat, in another JVM. The test only needs the URL of the application, from the `app.url` system property.
* Without Spring Boot, the test has no Spring Boot logging configuration, so it can't raise the log level of the Selenium warning about the Chrome DevTools Protocol in the `properties`. Selenium logs with `java.util.logging`, so we set the level of its logger there. We keep the logger in a static field, as `java.util.logging` forgets the level of a logger that is no longer referenced.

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
    driver.get(APP_URL + "/helloworld.xhtml");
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
[INFO] --- build-helper:3.6.2:reserve-network-port (reserve-ports) @ jsf-primefaces-standalone-tomcat ---
[INFO] Reserved port 62701 for tomcat.http.port
[INFO] Reserved port 62702 for tomcat.shutdown.port
[INFO] Reserved port 62703 for tomcat.ajp.port
[INFO] --- cargo:1.10.30:start (start-tomcat) @ jsf-primefaces-standalone-tomcat ---
[INFO] Resolved container artifact org.codehaus.cargo:cargo-core-container-tomcat:jar:1.10.30 for container tomcat11x
[INFO] Tomcat 11.0.30 starting...
[WARNING] The Tomcat embedded container does not support changing any of the logging-related properties. Please set these in the host JVM, or use an installed local container instead.
[INFO] Deploying [D:\repos\jsf-primefaces\jsf-primefaces-standalone-tomcat\target\jsf-primefaces-standalone-tomcat.war] to [D:\repos\jsf-primefaces\jsf-primefaces-standalone-tomcat\target\cargo\configurations\tomcat11x\webapps]...
[INFO] Tomcat 11.0.30 started on port [62701]
[INFO] --- failsafe:3.6.1:integration-test (default) @ jsf-primefaces-standalone-tomcat ---
[INFO] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[INFO]  T E S T S
[INFO] Running com.codenotfound.primefaces.HelloWorldIT
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.141 s -- in com.codenotfound.primefaces.HelloWorldIT
[INFO] Results:
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] --- cargo:1.10.30:stop (stop-tomcat) @ jsf-primefaces-standalone-tomcat ---
[INFO] Tomcat 11.0.30 is stopping...
[INFO] Tomcat 11.0.30 is stopped
[INFO] --- failsafe:3.6.1:verify (default) @ jsf-primefaces-standalone-tomcat ---
[INFO] BUILD SUCCESS
```

> [!NOTE]
> The `WARNING` about the "Tomcat embedded container" is not correct: we use an installed Tomcat, which takes the logging settings. Cargo 1.10.30 prints it whenever the `output` of a Tomcat container is set.

In this tutorial you learned how to package a Spring Boot and JoinFaces application as a WAR, deploy it on a standalone Tomcat, and test it there with Cargo and Selenium.

The next tutorial, the [PrimeFaces on Apache Tomcat Example](../jsf-primefaces-apache-tomcat/README.md), deploys a PrimeFaces application without Spring Boot on Tomcat.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jsf-primefaces/issues).
