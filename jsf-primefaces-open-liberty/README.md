# PrimeFaces on Open Liberty Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jsf-primefaces-open-liberty/)._

This guide walks you through the process of running a [PrimeFaces](https://www.primefaces.org/) application on [Open Liberty](https://openliberty.io/), the open source Jakarta EE application server from IBM. Like WildFly, Open Liberty provides Jakarta Faces and CDI itself, but it uses a different Faces implementation, Apache MyFaces, and you choose its parts in a small `server.xml`.

## What You Will Build

You will build the Hello World page of the [PrimeFaces on Apache Tomcat Example](../jsf-primefaces-apache-tomcat/README.md) as a WAR for Open Liberty, and run it on an Open Liberty that Maven installs with only the features the application needs. In dev mode, Open Liberty picks up your code changes while it runs. An integration test runs the application on Open Liberty and checks the page in a headless Chrome browser.

## What You Need

* About 11 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Google Chrome, for the test. If it is not installed, Selenium downloads a Chrome for Testing build.
* Nothing else: the Maven wrapper downloads Maven for you, and the Liberty Maven plugin installs Open Liberty.

> [!TIP]
> If you want to learn more about PrimeFaces, head over to the [PrimeFaces tutorials page](../README.md).

## What is Open Liberty?

Open Liberty is a Jakarta EE and MicroProfile application server. IBM develops it as open source, and builds its commercial WebSphere Liberty on top of it.

> [!NOTE]
> The previous version of this tutorial used the traditional IBM WebSphere Application Server. Its latest version, 9.0.5, [supports Java EE 7](https://www.ibm.com/docs/en/SSEQTP_9.0.5/was/ae/covr_javaee7.html) with the old `javax` packages, so it can't run a Jakarta Faces 4 application. Liberty is the WebSphere that supports [Jakarta EE 11](https://jakarta.ee/specifications/platform/11/).

An Open Liberty server consists of a small kernel and **features**: each feature is a part of Jakarta EE or MicroProfile in a specific version, such as `faces-4.1` or `cdi-4.1`. The `server.xml` of a server lists the features its applications need, and the server only loads those. Features that depend on other features enable them too.

## General Project Overview

Tools used:

* Maven 3.10 (provided by the Maven wrapper)
* Open Liberty 26.0.0.11 (with Apache MyFaces 4.1 and Weld 6.0)
* PrimeFaces 16.0
* Java 25

Our project has the following directory structure:

```text
jsf-primefaces-open-liberty
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src
    ├── main
    │   ├── java/com/codenotfound/primefaces
    │   │   └── HelloWorld.java
    │   ├── liberty/config
    │   │   └── server.xml
    │   └── webapp
    │       ├── WEB-INF
    │       │   └── web.xml
    │       └── helloworld.xhtml
    └── test
        └── java/com/codenotfound/primefaces
            └── HelloWorldIT.java
```

The `HelloWorld` bean, the `web.xml` with the welcome page and the page itself are the same as in the [PrimeFaces on Apache Tomcat Example](../jsf-primefaces-apache-tomcat/README.md), which explains them. As on WildFly, there is no `beans.xml`: the [PrimeFaces on WildFly Example](../jsf-primefaces-wildfly/README.md#general-project-overview) explains why a Jakarta EE server doesn't need it.

New is `src/main/liberty/config/server.xml`, the configuration of the Open Liberty server.

## Open Liberty Configuration

The Liberty Maven plugin copies the files in `src/main/liberty/config` to the server it installs. Our `server.xml` looks like this:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<server description="PrimeFaces on Open Liberty Example">

  <!-- only the features that the application needs: Jakarta Faces, which also enables CDI,
    Servlet and Expression Language -->
  <featureManager>
    <feature>faces-4.1</feature>
  </featureManager>

  <!-- the HTTP port, 9080 unless the Maven property liberty.var.http.port overrides it -->
  <variable name="http.port" defaultValue="9080" />
  <httpEndpoint id="defaultHttpEndpoint" httpPort="${http.port}" httpsPort="-1" />

  <webApplication location="jsf-primefaces-open-liberty.war" contextRoot="/jsf-primefaces-open-liberty" />
</server>
```

* The `featureManager` lists the features. `faces-4.1` is all our application needs: it enables `cdi-4.1`, `servlet-6.1` and `expressionLanguage-6.0` itself.
* The `httpEndpoint` with the id `defaultHttpEndpoint` is the HTTP listener of the server. It listens on `localhost`, on the port of the `http.port` variable. `httpsPort="-1"` turns off HTTPS, which the example doesn't use.
* The `variable` gives `http.port` its default value, 9080, the usual HTTP port of Liberty. The Liberty Maven plugin turns every Maven property whose name starts with `liberty.var.` into a variable, so the Maven property `liberty.var.http.port` overrides the port. The integration test uses that.
* The `webApplication` deploys our application, under the context root `/jsf-primefaces-open-liberty`.

## Maven Setup

The `pom.xml` is based on the one of the [WildFly example](../jsf-primefaces-wildfly/README.md#maven-setup): the `jakarta.jakartaee-web-api` dependency with the `provided` scope contains the APIs that Open Liberty provides, and the WAR only contains PrimeFaces. The [Liberty Maven plugin](https://github.com/OpenLiberty/ci.maven) replaces the WildFly Maven plugin.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>com.codenotfound</groupId>
  <artifactId>jsf-primefaces-open-liberty</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>war</packaging>

  <name>jsf-primefaces-open-liberty</name>
  <description>PrimeFaces on Open Liberty Example</description>
  <url>https://github.com/code-not-found/jsf-primefaces/tree/master/jsf-primefaces-open-liberty</url>

  <properties>
    <java.version>25</java.version>
    <maven.compiler.release>${java.version}</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>

    <jakartaee-api.version>11.0.0</jakartaee-api.version>
    <primefaces.version>16.0.5</primefaces.version>
    <liberty.version>26.0.0.11</liberty.version>

    <junit.version>6.1.3</junit.version>
    <assertj.version>3.27.7</assertj.version>
    <selenium.version>4.55.0</selenium.version>

    <maven-compiler-plugin.version>3.16.0</maven-compiler-plugin.version>
    <maven-war-plugin.version>3.5.1</maven-war-plugin.version>
    <maven-surefire-plugin.version>3.7.0</maven-surefire-plugin.version>
    <maven-failsafe-plugin.version>3.7.0</maven-failsafe-plugin.version>
    <build-helper-maven-plugin.version>3.9.0</build-helper-maven-plugin.version>
    <liberty-maven-plugin.version>3.12.5</liberty-maven-plugin.version>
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
    <!-- Open Liberty provides the Jakarta EE APIs, including Jakarta Faces and CDI, and their
      implementations -->
    <dependency>
      <groupId>jakarta.platform</groupId>
      <artifactId>jakarta.jakartaee-web-api</artifactId>
      <version>${jakartaee-api.version}</version>
      <scope>provided</scope>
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
    <!-- the name of the application, which server.xml deploys -->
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
      <!-- picks a free port for the Open Liberty of the integration test: Liberty passes Maven
        properties that start with liberty.var. on to server.xml as variables -->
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
                <portName>liberty.var.http.port</portName>
              </portNames>
            </configuration>
          </execution>
        </executions>
      </plugin>
      <!-- installs Open Liberty and runs the application on it: ./mvnw liberty:dev, and around
        the integration test -->
      <plugin>
        <groupId>io.openliberty.tools</groupId>
        <artifactId>liberty-maven-plugin</artifactId>
        <version>${liberty-maven-plugin.version}</version>
        <configuration>
          <!-- the Open Liberty kernel: the features in server.xml are installed on top of it -->
          <runtimeArtifact>
            <groupId>io.openliberty</groupId>
            <artifactId>openliberty-kernel</artifactId>
            <version>${liberty.version}</version>
            <type>zip</type>
          </runtimeArtifact>
        </configuration>
        <executions>
          <!-- installs Open Liberty and the features in target/liberty -->
          <execution>
            <id>install-liberty</id>
            <phase>package</phase>
            <goals>
              <goal>create</goal>
              <goal>install-feature</goal>
            </goals>
          </execution>
          <!-- deploys the application on Open Liberty and starts it before the integration test -->
          <execution>
            <id>start-liberty</id>
            <phase>pre-integration-test</phase>
            <goals>
              <goal>deploy</goal>
              <goal>start</goal>
            </goals>
          </execution>
          <!-- and stops it afterwards -->
          <execution>
            <id>stop-liberty</id>
            <phase>post-integration-test</phase>
            <goals>
              <goal>stop</goal>
            </goals>
          </execution>
        </executions>
      </plugin>
      <!-- runs the integration tests (*IT classes) against the application on Open Liberty -->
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
            <app.url>http://localhost:${liberty.var.http.port}/${project.build.finalName}</app.url>
          </systemPropertyVariables>
        </configuration>
      </plugin>
    </plugins>
  </build>

</project>
```

The `runtimeArtifact` is the Open Liberty kernel in the version of the `liberty.version` property, from Maven Central. The Liberty Maven plugin has these executions:

* `install-liberty` runs in the `package` phase. The `create` goal unpacks the kernel in `target/liberty/wlp` and creates a server there, `defaultServer`, with our `server.xml`. The `install-feature` goal then installs the features in the `server.xml`, also from Maven Central. The result is about 50 MB.
* `start-liberty` runs in the `pre-integration-test` phase. The `deploy` goal installs the application on the server, and `start` starts the server in the background. The `build-helper-maven-plugin` has reserved a free port in the property `liberty.var.http.port`, which ends up as the `http.port` variable in `server.xml`.
* `stop-liberty` runs in the `post-integration-test` phase, and stops the server with its `stop` goal.

The `deploy` goal doesn't copy the WAR file to the server. It installs a **loose application**: a `jsf-primefaces-open-liberty.war.xml` file in the `apps` folder of the server, which tells Open Liberty where the files of the WAR are, such as `src/main/webapp`, `target/classes` and the PrimeFaces JAR in the local Maven repository. Open Liberty runs it as if it were the WAR file, and sees changed files without a new deployment.

## Run the Application

To run the application, open a command prompt in the project folder and execute the following command (on Windows, use `mvnw` instead of `./mvnw`):

```bash
./mvnw liberty:dev
```

The `dev` goal starts Open Liberty in **dev mode**. It compiles the code, installs Open Liberty and the features, deploys the application and starts the server on port 9080:

```text
[INFO] --- liberty:3.12.5:dev (default-cli) @ jsf-primefaces-open-liberty ---
[INFO] Running liberty:deploy
[INFO] Application configuration is found in server.xml : jsf-primefaces-open-liberty.war
[INFO] CWWKM2160I: Installing application jsf-primefaces-open-liberty.war.xml.
[INFO] Launching defaultServer (Open Liberty 26.0.0.11/wlp-1.0.119.cl261120261020-2242) on OpenJDK 64-Bit Server VM, version 25.0.5.1+2-LTS (en_US)
[INFO] [AUDIT   ] CWWKE0001I: The server defaultServer has been launched.
[INFO] [AUDIT   ] CWWKT0016I: Web application available (default_host): http://localhost:9080/jsf-primefaces-open-liberty/
[INFO] [AUDIT   ] CWWKZ0001I: Application jsf-primefaces-open-liberty started in 2,075 seconds.
[INFO] [AUDIT   ] CWWKF0012I: The server installed the following features: [cdi-4.1, expressionLanguage-6.0, faces-4.1, servlet-6.1].
[INFO] [AUDIT   ] CWWKF0011I: The defaultServer server is ready to run a smarter planet. The defaultServer server started in 3,249 seconds.
[INFO] ************************************************************************
[INFO] *    Liberty is running in dev mode.
[INFO] *        Automatic generation of features: [ Off ]
[INFO] *        h - see the help menu for available actions, type 'h' and press Enter.
[INFO] *        q - stop the server and quit dev mode, press Ctrl-C or type 'q' and press Enter.
[INFO] *    Liberty server port information:
[INFO] *        Liberty server HTTP port: [ 9080 ]
[INFO] *        Liberty welcome page: http://localhost:9080/
[INFO] *        Liberty debug port: [ 7777 ]
[INFO] ************************************************************************
```

The full log of the server is in `target/liberty/wlp/usr/servers/defaultServer/logs/messages.log`. It shows which Faces implementation Open Liberty uses:

```text
I WELD-000900: 6.0.2 (Final)
I Running on PrimeFaces 16.0.5
I MyFaces Core has started, it took [339] ms.
```

Open a web browser and go to [http://localhost:9080/jsf-primefaces-open-liberty/](http://localhost:9080/jsf-primefaces-open-liberty/). The welcome page shows the form with the default names:

![PrimeFaces Hello World page](../jsf-primefaces-hello-world/images/hello-world-page.png)

Enter a first and last name and click `Submit`. The dialog shows the greeting:

![PrimeFaces Hello World greeting dialog](../jsf-primefaces-hello-world/images/hello-world-greeting.png)

While dev mode runs, it watches the project. When you change `HelloWorld.java`, for example the greeting, dev mode compiles the class and Open Liberty restarts the application within a second:

```text
[INFO] Recompiling with compiler options: [-nowarn, --release, 25, -encoding, UTF-8]
[INFO] Source compilation was successful.
[INFO] [AUDIT   ] CWWKT0017I: Web application removed (default_host): http://localhost:9080/jsf-primefaces-open-liberty/
[INFO] [AUDIT   ] CWWKZ0009I: The application jsf-primefaces-open-liberty has stopped successfully.
[INFO] [AUDIT   ] CWWKT0016I: Web application available (default_host): http://localhost:9080/jsf-primefaces-open-liberty/
[INFO] [AUDIT   ] CWWKZ0003I: The application jsf-primefaces-open-liberty updated in 1,021 seconds.
```

> [!NOTE]
> A change to `helloworld.xhtml` only shows after a restart of the server: type `r` and press Enter. Faces runs in the `Production` project stage by default, in which MyFaces compiles a page once and doesn't check the file for changes.

Dev mode also starts the server in debug mode, so you can attach the debugger of your IDE to port 7777. See the [dev mode documentation](https://github.com/OpenLiberty/ci.maven/blob/main/docs/dev.md) for all its options. Stop dev mode, and the server, with `Ctrl+C`, or by typing `q` and pressing Enter.

> [!TIP]
> `target/liberty/wlp` is a normal Open Liberty installation. To run the WAR on an Open Liberty that you installed yourself, copy the `server.xml` and the WAR file (from `./mvnw package`) to a server of that installation, the WAR into its `apps` folder.

## Test on Open Liberty

The `HelloWorldIT` is the integration test of the [PrimeFaces on a Standalone Tomcat Example](../jsf-primefaces-standalone-tomcat/README.md#test-on-tomcat), which explains it. As in the Tomcat example, it opens the root URL of the application, so it also checks the welcome page.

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

  // the URL of the application on Open Liberty: Liberty dev mode passes on the HTTP port of the
  // server, ./mvnw verify the whole URL through the Failsafe plugin (see pom.xml)
  private static final String APP_URL = System.getProperty("liberty.http.port") != null
      ? "http://localhost:" + System.getProperty("liberty.http.port") + "/jsf-primefaces-open-liberty"
      : System.getProperty("app.url");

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

Only the URL of the application is different. Dev mode can run the tests too: press Enter while it runs. It doesn't reserve a port, and so the Failsafe plugin passes on an `app.url` with the unresolved `${liberty.var.http.port}` in it. Instead, dev mode passes the port of the running server in the system property `liberty.http.port`. The test uses that property when it is there, and the `app.url` of the Failsafe plugin when it isn't.

To run the test without dev mode, execute the following command:

```bash
./mvnw verify
```

The result is a successful build, in which Maven installs and starts Open Liberty, deploys the application on it, runs the test and stops Open Liberty again.

```text
[INFO] --- build-helper:3.9.0:reserve-network-port (reserve-ports) @ jsf-primefaces-open-liberty ---
[INFO] Reserved port 61707 for liberty.var.http.port
[INFO] --- liberty:3.12.5:deploy (start-liberty) @ jsf-primefaces-open-liberty ---
[INFO] Application configuration is found in server.xml : jsf-primefaces-open-liberty.war
[INFO] CWWKM2160I: Installing application jsf-primefaces-open-liberty.war.xml.
[INFO] --- liberty:3.12.5:start (start-liberty) @ jsf-primefaces-open-liberty ---
[INFO] Starting server defaultServer.
[INFO] Server defaultServer started.
[INFO] --- failsafe:3.7.0:integration-test (default) @ jsf-primefaces-open-liberty ---
[INFO] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[INFO]  T E S T S
[INFO] Running com.codenotfound.primefaces.HelloWorldIT
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.961 s -- in com.codenotfound.primefaces.HelloWorldIT
[INFO] Results:
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] --- liberty:3.12.5:stop (stop-liberty) @ jsf-primefaces-open-liberty ---
[INFO] Stopping server defaultServer.
[INFO] Server defaultServer stopped.
[INFO] --- failsafe:3.7.0:verify (default) @ jsf-primefaces-open-liberty ---
[INFO] BUILD SUCCESS
```

In this tutorial you learned how to run a PrimeFaces application on Open Liberty, how to pick its features in `server.xml`, and how dev mode picks up your changes while the server runs.

This is the last tutorial of the series. Head back to the [PrimeFaces tutorials page](../README.md) for an overview of all tutorials.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jsf-primefaces/issues).
