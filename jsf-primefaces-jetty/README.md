# PrimeFaces on Jetty Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jsf-primefaces-jetty/)._

This guide walks you through the process of running a [PrimeFaces](https://www.primefaces.org/) application for [Jakarta Faces](https://jakarta.ee/specifications/faces/4.1/) on [Eclipse Jetty](https://jetty.org/), with the Jetty Maven plugin. It is the application of the [PrimeFaces on Apache Tomcat Example](../jsf-primefaces-apache-tomcat/README.md), without Spring Boot, on another servlet container.

## What You Will Build

You will build the Hello World page as a plain Jakarta EE web application, and run it on Jetty with a single Maven command, without installing Jetty. An integration test deploys the WAR on Jetty and checks the page in a headless Chrome browser.

## What You Need

* About 10 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Google Chrome, for the test. If it is not installed, Selenium downloads a Chrome for Testing build.
* Nothing else: the Maven wrapper downloads Maven for you, and the Jetty Maven plugin brings Jetty along.

> [!TIP]
> If you want to learn more about PrimeFaces, head over to the [PrimeFaces tutorials page](../README.md).

## What is Jetty?

Jetty is a web server and servlet container from the Eclipse Foundation, like Tomcat is one from the Apache Software Foundation. It is small and easy to embed in other software: it is the server in many tools, and the [Jetty Maven plugin](https://jetty.org/docs/jetty/12.1/programming-guide/maven-jetty/jetty-maven-plugin.html) runs it in the Maven process itself.

Jetty 12 supports several Jakarta EE versions side by side, called environments: `ee8` to `ee11`. Every environment has its own modules and its own Maven plugin. We use the `ee11` environment, which implements Servlet 6.1 of Jakarta EE 11, the version that Jakarta Faces 4.1 is part of.

Like Tomcat, Jetty doesn't provide Jakarta Faces and CDI, so the application brings Mojarra, Weld and PrimeFaces along in its WAR. The [PrimeFaces on Apache Tomcat Example](../jsf-primefaces-apache-tomcat/README.md#what-does-tomcat-provide) explains these libraries.

## General Project Overview

Tools used:

* Maven 3.10 (provided by the Maven wrapper)
* Mojarra 4.1 (Jakarta Faces 4.1)
* Weld 6.0 (CDI 4.1)
* PrimeFaces 16.0
* Jetty 12.1
* Java 25

Our project has the following directory structure:

```text
jsf-primefaces-jetty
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

The application is the same as in the [PrimeFaces on Apache Tomcat Example](../jsf-primefaces-apache-tomcat/README.md), which explains its files: the `HelloWorld` bean, the `beans.xml` that makes Weld find it, the `web.xml` with the welcome page, and the page itself. Mojarra and Weld start themselves on Jetty in the same way as on Tomcat, through their `ServletContainerInitializer`.

## Maven Setup

The `pom.xml` is the one of the Tomcat example, with two differences:

* Weld comes as `weld-servlet-core` and the libraries it needs, instead of `weld-servlet-shaded`, which contains all of them in one jar. The shaded jar also contains a copy of the Servlet and Common Annotations APIs. Jetty looks at all classes of the application and of the server for annotations, finds these classes twice, and warns about each of them: a hundred lines of `scanned from multiple locations` warnings.
* The `jetty-ee11-maven-plugin` runs Jetty, instead of Cargo running Tomcat. Its version is the Jetty version, in the `jetty.version` property.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>com.codenotfound</groupId>
  <artifactId>jsf-primefaces-jetty</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>war</packaging>

  <name>jsf-primefaces-jetty</name>
  <description>PrimeFaces on Jetty Example</description>
  <url>https://github.com/code-not-found/jsf-primefaces/tree/master/jsf-primefaces-jetty</url>

  <properties>
    <java.version>25</java.version>
    <maven.compiler.release>${java.version}</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>

    <mojarra.version>4.1.23</mojarra.version>
    <weld.version>6.0.5.Final</weld.version>
    <primefaces.version>16.0.5</primefaces.version>
    <jetty.version>12.1.16</jetty.version>

    <junit.version>6.1.3</junit.version>
    <assertj.version>3.27.7</assertj.version>
    <selenium.version>4.55.0</selenium.version>

    <maven-compiler-plugin.version>3.16.0</maven-compiler-plugin.version>
    <maven-war-plugin.version>3.5.1</maven-war-plugin.version>
    <maven-surefire-plugin.version>3.7.0</maven-surefire-plugin.version>
    <maven-failsafe-plugin.version>3.7.0</maven-failsafe-plugin.version>
    <build-helper-maven-plugin.version>3.9.0</build-helper-maven-plugin.version>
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
    <!-- Jetty is a servlet container: it doesn't provide Jakarta Faces and CDI, so the WAR
      contains them -->
    <dependency>
      <groupId>org.glassfish</groupId>
      <artifactId>jakarta.faces</artifactId>
      <version>${mojarra.version}</version>
    </dependency>
    <dependency>
      <groupId>org.jboss.weld.servlet</groupId>
      <artifactId>weld-servlet-core</artifactId>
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
    <!-- the name of the WAR file, and so its context path in a Jetty installation -->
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
      <!-- picks free ports for the Jetty of the integration test -->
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
                <portName>jetty.http.port</portName>
                <portName>jetty.stop.port</portName>
              </portNames>
            </configuration>
          </execution>
        </executions>
      </plugin>
      <!-- runs the application on Jetty: ./mvnw jetty:run, and around the integration test -->
      <plugin>
        <groupId>org.eclipse.jetty.ee11</groupId>
        <artifactId>jetty-ee11-maven-plugin</artifactId>
        <version>${jetty.version}</version>
        <executions>
          <!-- deploys the WAR on Jetty, in the Maven process, before the integration test -->
          <execution>
            <id>start-jetty</id>
            <phase>pre-integration-test</phase>
            <goals>
              <goal>start-war</goal>
            </goals>
            <configuration>
              <httpConnector>
                <port>${jetty.http.port}</port>
              </httpConnector>
              <stopPort>${jetty.stop.port}</stopPort>
              <stopKey>stop-jetty</stopKey>
            </configuration>
          </execution>
          <!-- and stops it afterwards -->
          <execution>
            <id>stop-jetty</id>
            <phase>post-integration-test</phase>
            <goals>
              <goal>stop</goal>
            </goals>
            <configuration>
              <stopPort>${jetty.stop.port}</stopPort>
              <stopKey>stop-jetty</stopKey>
              <stopWait>10</stopWait>
            </configuration>
          </execution>
        </executions>
      </plugin>
      <!-- runs the integration tests (*IT classes) against the application on Jetty -->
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
            <app.url>http://localhost:${jetty.http.port}</app.url>
          </systemPropertyVariables>
        </configuration>
      </plugin>
    </plugins>
  </build>

</project>
```

The plugin runs Jetty in two ways:

* `./mvnw jetty:run` runs the application from the project folder: the classes from `target/classes` and the pages from `src/main/webapp`, without building a WAR. Jetty listens on its default port, 8080, and the application gets the root context path, `/`. This goal has no configuration in the `pom.xml`.
* Around the integration test, two executions bind goals to the phases of the build. Before the test, `start-war` deploys the WAR on Jetty, without stopping Maven, so that the build goes on with the test. After the test, `stop` stops Jetty again. Jetty runs in the Maven process, so `stop` can't stop it by ending a process: it sends the `stopKey` to the `stopPort`, on which Jetty listens for it, and waits (at most the 10 seconds of `stopWait`) until Jetty reports that it has stopped. The log calls this a `forced stop`. The `build-helper-maven-plugin` reserves free ports for both, as in the Tomcat example.

## Run the Application

To run the application, open a command prompt in the project folder and execute the following command (on Windows, use `mvnw` instead of `./mvnw`):

```bash
./mvnw jetty:run
```

Maven compiles the code and starts Jetty, with the application, in the Maven process. The log of Jetty, Weld, Mojarra and PrimeFaces is part of the Maven output:

```text
[INFO] --- jetty:12.1.16:run (default-cli) @ jsf-primefaces-jetty ---
[INFO] Configuring Jetty for project: jsf-primefaces-jetty
[INFO] Classes = D:\repos\jsf-primefaces\jsf-primefaces-jetty\target\classes
[INFO] Context path = /
[INFO] Tmp directory = D:\repos\jsf-primefaces\jsf-primefaces-jetty\target\tmp
[INFO] web.xml file = file:///D:/repos/jsf-primefaces/jsf-primefaces-jetty/src/main/webapp/WEB-INF/web.xml
[INFO] Webapp directory = D:\repos\jsf-primefaces\jsf-primefaces-jetty\src\main\webapp
[INFO] Web defaults = org/eclipse/jetty/ee11/webapp/webdefault-ee11.xml
[INFO] Web overrides =  none
[INFO] jetty-12.1.16; built: 2026-12-02T05:03:45.067Z; git: dce2fbc10abcc2da9f2bbbe3cebbc319102b21a8; jvm 25.0.5.1+2-LTS
[WARNING] The XML schema [XMLSchema.dtd] could not be found. This is very likely to break XML validation if XML validation is enabled.
[WARNING] The XML schema [datatypes.dtd] could not be found. This is very likely to break XML validation if XML validation is enabled.
[WARNING] The XML schema [xml.xsd] could not be found. This is very likely to break XML validation if XML validation is enabled.
Dec 15, 2026 1:01:00 PM org.jboss.weld.environment.servlet.EnhancedListener onStartup
INFO: WELD-ENV-001008: Initialize Weld using ServletContainerInitializer
Dec 15, 2026 1:01:00 PM org.jboss.weld.bootstrap.WeldStartup <clinit>
INFO: WELD-000900: 6.0.5 (Final)
Dec 15, 2026 1:01:00 PM org.jboss.weld.environment.deployment.discovery.ReflectionDiscoveryStrategy processAnnotatedDiscovery
INFO: WELD-ENV-000014: Falling back to Java Reflection for bean-discovery-mode="annotated" discovery. Add io.smallrye:jandex to the classpath to speed-up startup.
Dec 15, 2026 1:01:01 PM org.jboss.weld.bootstrap.WeldStartup startContainer
INFO: WELD-000101: Transactional services not available. Injection of @Inject UserTransaction not available. Transactional observers will be invoked synchronously.
Dec 15, 2026 1:01:01 PM org.jboss.weld.environment.servlet.WeldServletLifecycle initialize
INFO: WELD-ENV-001001: No supported servlet container detected, CDI injection will NOT be available in Servlets, Filters or Listeners
[INFO] Session workerName=node0
[INFO] Started oeje11mp.MavenWebAppContext@27db45f{ROOT,/,b=[file:///D:/repos/jsf-primefaces/jsf-primefaces-jetty/src/main/webapp/, ...
Dec 15, 2026 1:01:01 PM com.sun.faces.config.ConfigureListener contextInitialized
INFO: Initializing Mojarra 4.1.23 for context ''
Dec 15, 2026 1:01:01 PM com.sun.faces.spi.InjectionProviderFactory createInstance
INFO: JSF1048: PostConstruct/PreDestroy annotations present.  ManagedBeans methods marked with these annotations will have said annotations processed.
Dec 15, 2026 1:01:02 PM org.primefaces.webapp.PostConstructApplicationEventListener processEvent
INFO: Running on PrimeFaces 16.0.5
[INFO] Started oeje11mp.MavenWebAppContext@27db45f{ROOT,/,b=[file:///D:/repos/jsf-primefaces/jsf-primefaces-jetty/src/main/webapp/, ...
[INFO] Started oejs.ServerConnector@22308781{HTTP/1.1, (http/1.1)}{0.0.0.0:8080}
[INFO] Started oejs.Server@55061418{STARTING}[12.1.16,sto=0] @2140ms
[INFO] Automatic redeployment disabled, see 'mvn jetty:help' for more redeployment options
```

A few lines need some explanation:

* The three warnings about XML schemas come from the JSP support of Jetty, which uses the JSP engine of Tomcat. It looks for files that it only needs to validate the XML files of the application, which it doesn't do by default. The warnings don't affect the application.
* Weld supports Jetty through a module of a Jetty installation, which the Maven plugin doesn't have (`No supported servlet container detected`). Without it, Weld can't inject beans into servlets, filters and listeners. Faces and its beans don't need that.

Open a web browser and go to [http://localhost:8080/](http://localhost:8080/). The welcome page shows the form with the default names:

![PrimeFaces Hello World page](../jsf-primefaces-hello-world/images/hello-world-page.png)

Enter a first and last name and click `Submit`. The dialog shows the greeting:

![PrimeFaces Hello World greeting dialog](../jsf-primefaces-hello-world/images/hello-world-greeting.png)

Stop Jetty with `Ctrl+C`.

## Test on Jetty

The `HelloWorldIT` is the integration test of the [PrimeFaces on a Standalone Tomcat Example](../jsf-primefaces-standalone-tomcat/README.md#test-on-tomcat), which explains it. As in the Tomcat example, it opens the root URL of the application, so it also checks the welcome page. The `maven-failsafe-plugin` passes the URL of the application on Jetty in the `app.url` system property.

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

  // the URL of the application on Jetty, which the Failsafe plugin passes on (see pom.xml)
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

The result is a successful build, in which Jetty starts with the WAR, the test checks the greeting and Jetty stops again. The `start-war` goal writes the log of Jetty to the Maven output too; it is left out below.

```text
[INFO] --- build-helper:3.9.0:reserve-network-port (reserve-ports) @ jsf-primefaces-jetty ---
[INFO] Reserved port 50476 for jetty.http.port
[INFO] Reserved port 50477 for jetty.stop.port
[INFO] --- jetty:12.1.16:start-war (start-jetty) @ jsf-primefaces-jetty ---
...
[INFO] Started oejs.ServerConnector@7a0e9996{HTTP/1.1, (http/1.1)}{0.0.0.0:50476}
[INFO] Started oejs.Server@2a504ea7{STARTING}[12.1.16,sto=0] @2670ms
[INFO] --- failsafe:3.7.0:integration-test (default) @ jsf-primefaces-jetty ---
[INFO] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[INFO]  T E S T S
[INFO] Running com.codenotfound.primefaces.HelloWorldIT
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.816 s -- in com.codenotfound.primefaces.HelloWorldIT
[INFO] Results:
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] --- jetty:12.1.16:stop (stop-jetty) @ jsf-primefaces-jetty ---
[INFO] Waiting 10 seconds for jetty 24212 to stop
[INFO] Performing `forced stop` command
[INFO] Stopped oejs.Server@2a504ea7{STOPPING}[12.1.16,sto=0]
[INFO] Stopped oejs.ServerConnector@7a0e9996{HTTP/1.1, (http/1.1)}{0.0.0.0:50476}
[INFO] Stopped oeje11mp.MavenWebAppContext@10f397d0{ROOT,/,b=null,a=AVAILABLE,...}{D:\repos\jsf-primefaces\jsf-primefaces-jetty\target\jsf-primefaces-jetty.war}
[INFO] --- failsafe:3.7.0:verify (default) @ jsf-primefaces-jetty ---
[INFO] BUILD SUCCESS
```

In this tutorial you learned how to run a PrimeFaces application on Jetty with the Jetty Maven plugin, and how to test it there.

The next tutorial, the [PrimeFaces on WildFly Example](../jsf-primefaces-wildfly/README.md), runs the application on a full Jakarta EE application server, which provides Jakarta Faces and CDI itself.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jsf-primefaces/issues).
