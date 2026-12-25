# PrimeFaces on WildFly Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jsf-primefaces-wildfly/)._

This guide walks you through the process of running a [PrimeFaces](https://www.primefaces.org/) application on [WildFly](https://www.wildfly.org/), a Jakarta EE application server. Unlike Tomcat and Jetty, WildFly provides Jakarta Faces and CDI itself, so the application gets smaller: its WAR file only contains our own code and PrimeFaces.

## What You Will Build

You will build the Hello World page of the [PrimeFaces on Apache Tomcat Example](../jsf-primefaces-apache-tomcat/README.md) as a WAR for WildFly, and run it on a WildFly that Maven installs with only the parts the application needs. An integration test deploys the WAR on WildFly and checks the page in a headless Chrome browser.

## What You Need

* About 11 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Google Chrome, for the test. If it is not installed, Selenium downloads a Chrome for Testing build.
* Nothing else: the Maven wrapper downloads Maven for you, and the WildFly Maven plugin installs WildFly.

> [!TIP]
> If you want to learn more about PrimeFaces, head over to the [PrimeFaces tutorials page](../README.md).

## What is WildFly?

WildFly, formerly known as JBoss Application Server, is an open source Jakarta EE application server. It implements the full [Jakarta EE 11 platform](https://jakarta.ee/specifications/platform/11/): next to Servlet, also Jakarta Faces (with Mojarra), CDI (with Weld), Persistence, Messaging and many more. An application only brings the libraries that are not part of Jakarta EE, such as PrimeFaces.

WildFly consists of subsystems, which you can leave out when your application doesn't need them. [Galleon](https://docs.wildfly.org/galleon/), the provisioning tool of WildFly, installs a server from **layers**, each of which brings a set of subsystems. The `jsf` layer, for example, contains Jakarta Faces and the layers it depends on, such as CDI and the web server.

## General Project Overview

Tools used:

* Maven 3.10 (provided by the Maven wrapper)
* WildFly 42.0 (with Mojarra 4.1 and Weld 6.0)
* PrimeFaces 16.0
* Java 25

Our project has the following directory structure:

```text
jsf-primefaces-wildfly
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
    │       │   └── web.xml
    │       └── helloworld.xhtml
    └── test
        └── java/com/codenotfound/primefaces
            └── HelloWorldIT.java
```

The `HelloWorld` bean, the `web.xml` with the welcome page and the page itself are the same as in the [PrimeFaces on Apache Tomcat Example](../jsf-primefaces-apache-tomcat/README.md), which explains them. Two files of that example are gone:

* There is no `beans.xml`. WildFly implements CDI Full, the complete CDI of the Jakarta EE platform. There, an archive without a `beans.xml` is an [implicit bean archive](https://jakarta.ee/specifications/cdi/4.1/jakarta-cdi-spec-4.1#bean_archive_full) when it has classes with a bean defining annotation, such as `@RequestScoped`. The specification leaves it to containers outside Jakarta EE whether they support this for a WAR, and Weld on Tomcat doesn't.
* There is no `jboss-web.xml`, the WildFly specific descriptor that the previous version of this example used to set the context path. WildFly takes the name of the WAR file, as Tomcat does: `/jsf-primefaces-wildfly`.

## Maven Setup

The `pom.xml` is based on the one of the Tomcat example, with these differences:

* Instead of Mojarra and Weld, the `jakarta.jakartaee-web-api` dependency contains the APIs of the [Jakarta EE Web Profile](https://jakarta.ee/specifications/webprofile/11/), which includes Faces and CDI. It has the `provided` scope: we compile against it, but WildFly provides it at runtime. The WAR only contains PrimeFaces in `WEB-INF/lib`.
* The [WildFly Maven plugin](https://docs.wildfly.org/wildfly-maven-plugin/) installs WildFly and runs the application on it, instead of Cargo running Tomcat.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>com.codenotfound</groupId>
  <artifactId>jsf-primefaces-wildfly</artifactId>
  <version>0.0.1-SNAPSHOT</version>
  <packaging>war</packaging>

  <name>jsf-primefaces-wildfly</name>
  <description>PrimeFaces on WildFly Example</description>
  <url>https://github.com/code-not-found/jsf-primefaces/tree/master/jsf-primefaces-wildfly</url>

  <properties>
    <java.version>25</java.version>
    <maven.compiler.release>${java.version}</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>

    <jakartaee-api.version>11.0.0</jakartaee-api.version>
    <primefaces.version>16.0.5</primefaces.version>
    <wildfly.version>42.0.1.Final</wildfly.version>

    <junit.version>6.1.3</junit.version>
    <assertj.version>3.27.7</assertj.version>
    <selenium.version>4.55.0</selenium.version>

    <maven-compiler-plugin.version>3.16.0</maven-compiler-plugin.version>
    <maven-war-plugin.version>3.5.1</maven-war-plugin.version>
    <maven-surefire-plugin.version>3.7.0</maven-surefire-plugin.version>
    <maven-failsafe-plugin.version>3.7.0</maven-failsafe-plugin.version>
    <build-helper-maven-plugin.version>3.9.0</build-helper-maven-plugin.version>
    <wildfly-maven-plugin.version>6.2.1.Final</wildfly-maven-plugin.version>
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
    <!-- WildFly provides the Jakarta EE APIs, including Jakarta Faces and CDI, and their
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
    <!-- the name of the WAR file, and so the context path on WildFly -->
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
      <!-- picks free ports for the WildFly of the integration test -->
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
                <portName>wildfly.http.port</portName>
                <portName>wildfly.management.port</portName>
              </portNames>
            </configuration>
          </execution>
        </executions>
      </plugin>
      <!-- installs WildFly and runs the application on it: ./mvnw wildfly:run, and around the
        integration test -->
      <plugin>
        <groupId>org.wildfly.plugins</groupId>
        <artifactId>wildfly-maven-plugin</artifactId>
        <version>${wildfly-maven-plugin.version}</version>
        <configuration>
          <!-- a WildFly with only what the application needs: Jakarta Faces (and so CDI and the
            web server) and the management interface, through which the plugin deploys the WAR -->
          <featurePacks>
            <featurePack>
              <location>wildfly@maven(org.jboss.universe:community-universe)#${wildfly.version}</location>
            </featurePack>
          </featurePacks>
          <layers>
            <layer>jsf</layer>
            <layer>management</layer>
          </layers>
        </configuration>
        <executions>
          <!-- installs WildFly in target/server -->
          <execution>
            <id>provision-wildfly</id>
            <phase>package</phase>
            <goals>
              <goal>provision</goal>
            </goals>
          </execution>
          <!-- starts WildFly and deploys the WAR on it before the integration test -->
          <execution>
            <id>start-wildfly</id>
            <phase>pre-integration-test</phase>
            <goals>
              <goal>start</goal>
              <goal>deploy-only</goal>
            </goals>
            <configuration>
              <port>${wildfly.management.port}</port>
              <serverArgs>
                <serverArg>-Djboss.http.port=${wildfly.http.port}</serverArg>
                <serverArg>-Djboss.management.http.port=${wildfly.management.port}</serverArg>
              </serverArgs>
              <!-- the log of WildFly and the application, instead of the Maven output -->
              <stdout>${project.build.directory}/wildfly.log</stdout>
            </configuration>
          </execution>
          <!-- and stops it afterwards -->
          <execution>
            <id>stop-wildfly</id>
            <phase>post-integration-test</phase>
            <goals>
              <goal>shutdown</goal>
            </goals>
            <configuration>
              <port>${wildfly.management.port}</port>
            </configuration>
          </execution>
        </executions>
      </plugin>
      <!-- runs the integration tests (*IT classes) against the application on WildFly -->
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
            <app.url>http://localhost:${wildfly.http.port}/${project.build.finalName}</app.url>
          </systemPropertyVariables>
        </configuration>
      </plugin>
    </plugins>
  </build>

</project>
```

The WildFly Maven plugin has these executions:

* `provision-wildfly` runs in the `package` phase. Its `provision` goal installs WildFly in `target/server`, with Galleon. The plugin configuration says what to install: the WildFly feature pack, in the version of the `wildfly.version` property, and from it only the layers `jsf`, for our application, and `management`, the management interface. A complete WildFly is about 310 MB, this one 80 MB, and it is installed and started in seconds.
* `start-wildfly` runs in the `pre-integration-test` phase. The `start` goal starts the WildFly in `target/server`, and `deploy-only` deploys the WAR through the management interface. (The `deploy` goal would build the WAR a second time first.) The `build-helper-maven-plugin` has reserved two free ports, which the `serverArgs` pass to WildFly as system properties: the configuration of WildFly reads its HTTP port from `jboss.http.port` and the port of its management interface from `jboss.management.http.port`. The plugin itself connects to the management interface on the `port`. `stdout` writes the log of WildFly to `target/wildfly.log` instead of the Maven output.
* `stop-wildfly` runs in the `post-integration-test` phase, and stops WildFly with its `shutdown` goal.

## Run the Application

To run the application, open a command prompt in the project folder and execute the following command (on Windows, use `mvnw` instead of `./mvnw`):

```bash
./mvnw wildfly:run
```

The `run` goal first builds the project up to the `package` phase, which builds the WAR and installs WildFly. Then it starts WildFly on its default ports, 8080 for HTTP and 9990 for management, deploys the WAR and waits until you stop it.

```text
[INFO] --- wildfly:6.2.1.Final:provision (provision-wildfly) @ jsf-primefaces-wildfly ---
[INFO] Provisioning server in D:\repos\jsf-primefaces\jsf-primefaces-wildfly\target\server
[INFO] Resolving feature-packs
[INFO] Installing packages
[INFO] Resolving artifacts
[INFO] Generating configurations
SLF4J(W): No SLF4J providers were found.
SLF4J(W): Defaulting to no-operation (NOP) logger implementation
SLF4J(W): See https://www.slf4j.org/codes.html#noProviders for further details.
Dec 15, 2026 1:16:30 PM org.jboss.msc.service.ServiceContainerImpl <clinit>
INFO: JBoss MSC version 1.5.6.Final
Dec 15, 2026 1:16:30 PM org.jboss.as.server.ApplicationServerService start
INFO: WFLYSRV0049: WildFly 42.0.1.Final (WildFly Core 34.0.1.Final) starting
Dec 15, 2026 1:16:30 PM org.jboss.as.server.ServerService finishBoot
INFO: WFLYSRV0212: Resuming server
Dec 15, 2026 1:16:30 PM org.jboss.as.server.BootstrapListener printBootStatisticsMessage
INFO: WFLYSRV0025: WildFly 42.0.1.Final (WildFly Core 34.0.1.Final) started in 1099ms - Started 27 of 30 services (3 services are lazy, passive or on-demand) - Server configuration file in use: standalone.xml - Minimum feature stability level: community
Dec 15, 2026 1:16:33 PM org.wildfly.security.Version <clinit>
INFO: ELY00001: WildFly Elytron version 2.9.4.Final
Dec 15, 2026 1:16:33 PM org.jboss.as.server.ApplicationServerService stop
INFO: WFLYSRV0050: WildFly 42.0.1.Final (WildFly Core 34.0.1.Final) stopped in 3ms
[INFO] <<< wildfly:6.2.1.Final:run (default-cli) < package @ jsf-primefaces-wildfly <<<
[INFO] --- wildfly:6.2.1.Final:run (default-cli) @ jsf-primefaces-wildfly ---
```

While Galleon installs WildFly, it starts WildFly once for a moment, to write its configuration file, `standalone.xml`. These are the lines of WildFly before the `run` goal starts; the `SLF4J(W)` lines are a side effect of it, and don't affect the server. The log of WildFly itself follows after the `run` goal. These are the most important lines:

```text
[INFO] JAVA_HOME : C:\Users\CodeNotFound\AppData\Local\Programs\Eclipse Adoptium\jdk-25.0.5.10002-hotspot
[INFO] JBOSS_HOME: D:\repos\jsf-primefaces\jsf-primefaces-wildfly\target\server
[INFO] STANDALONE server is starting up.
13:16:36,308 INFO  [org.jboss.as] (MSC service thread 1-3) WFLYSRV0049: WildFly 42.0.1.Final (WildFly Core 34.0.1.Final) starting
13:16:36,773 INFO  [org.jboss.as.jsf] (ServerService Thread Pool -- 18) WFLYJSF0007: Activated the following Jakarta Server Faces Implementations: [main]
13:16:36,805 WARN  [org.wildfly.extension.elytron] (MSC service thread 1-9) WFLYELY00023: KeyStore file 'D:\repos\jsf-primefaces\jsf-primefaces-wildfly\target\server\standalone\configuration\application.keystore' does not exist. Used blank.
13:16:36,853 INFO  [org.wildfly.extension.undertow] (MSC service thread 1-5) WFLYUT0006: Undertow HTTP listener default listening on 127.0.0.1:8080
13:16:36,893 INFO  [org.jboss.as] (Controller Boot Thread) WFLYSRV0060: Http management interface listening on http://127.0.0.1:9990/management
13:16:36,894 INFO  [org.jboss.as] (Controller Boot Thread) WFLYSRV0025: WildFly 42.0.1.Final (WildFly Core 34.0.1.Final) started in 1288ms - Started 117 of 123 services (35 services are lazy, passive or on-demand) - Server configuration file in use: standalone.xml - Minimum feature stability level: community
13:16:37,228 INFO  [org.jboss.as.server.deployment] (MSC service thread 1-9) WFLYSRV0027: Starting deployment of "jsf-primefaces-wildfly.war" (runtime-name: "jsf-primefaces-wildfly.war")
13:16:38,557 INFO  [org.jboss.weld.deployer] (MSC service thread 1-3) WFLYWELD0003: Processing weld deployment jsf-primefaces-wildfly.war
13:16:38,877 INFO  [org.jboss.weld.Version] (MSC service thread 1-3) WELD-000900: 6.0.4 (Final)
13:16:39,560 INFO  [jakarta.enterprise.resource.webcontainer.faces.config] (ServerService Thread Pool -- 10) Initializing Mojarra 4.1.21 for context '/jsf-primefaces-wildfly'
13:16:39,823 INFO  [org.primefaces.webapp.PostConstructApplicationEventListener] (ServerService Thread Pool -- 10) Running on PrimeFaces 16.0.5
13:16:39,827 INFO  [org.wildfly.extension.undertow] (ServerService Thread Pool -- 10) WFLYUT0021: Registered web context: '/jsf-primefaces-wildfly' for server 'default-server'
13:16:39,855 INFO  [org.jboss.as.server] (management-handler-thread - 2) WFLYSRV0010: Deployed "jsf-primefaces-wildfly.war" (runtime-name : "jsf-primefaces-wildfly.war")
```

The warning about the `application.keystore` comes from the HTTPS configuration that WildFly always has: it creates the key store, with a self-signed certificate, the first time it is used. Our trimmed WildFly doesn't even have an HTTPS listener, so that never happens. The log also shows that WildFly 42.0.1 comes with Mojarra 4.1.21 and Weld 6.0.4.

Open a web browser and go to [http://localhost:8080/jsf-primefaces-wildfly/](http://localhost:8080/jsf-primefaces-wildfly/). The welcome page shows the form with the default names:

![PrimeFaces Hello World page](../jsf-primefaces-hello-world/images/hello-world-page.png)

Enter a first and last name and click `Submit`. The dialog shows the greeting:

![PrimeFaces Hello World greeting dialog](../jsf-primefaces-hello-world/images/hello-world-greeting.png)

Stop WildFly with `Ctrl+C`.

> [!TIP]
> `target/server` is a normal WildFly installation. To deploy the WAR on a WildFly that you installed yourself, copy it to the `standalone/deployments` folder of that installation, or use the `deploy` goal of the plugin.

## Test on WildFly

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

  // the URL of the application on WildFly, which the Failsafe plugin passes on (see pom.xml)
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

The result is a successful build, in which Maven installs and starts WildFly, deploys the WAR on it, runs the test and stops WildFly again.

```text
[INFO] --- build-helper:3.9.0:reserve-network-port (reserve-ports) @ jsf-primefaces-wildfly ---
[INFO] Reserved port 58248 for wildfly.http.port
[INFO] Reserved port 58249 for wildfly.management.port
[INFO] --- wildfly:6.2.1.Final:start (start-wildfly) @ jsf-primefaces-wildfly ---
[INFO] JBoss Remoting version 5.0.32.Final
[INFO] XNIO version 3.8.16.Final
[INFO] XNIO NIO Implementation Version 3.8.16.Final
[INFO] ELY00001: WildFly Elytron version 2.9.4.Final
[INFO] JAVA_HOME : C:\Users\CodeNotFound\AppData\Local\Programs\Eclipse Adoptium\jdk-25.0.5.10002-hotspot
[INFO] JBOSS_HOME: D:\repos\jsf-primefaces\jsf-primefaces-wildfly\target\server
[INFO] JAVA_OPTS : -Xms64m -Xmx512m -Djava.net.preferIPv4Stack=true -Djava.awt.headless=true -Djboss.modules.system.pkgs=org.jboss.byteman --add-exports=java.base/sun.nio.ch=ALL-UNNAMED --add-exports=jdk.unsupported/sun.reflect=ALL-UNNAMED --add-exports=jdk.unsupported/sun.misc=ALL-UNNAMED --add-modules=java.se
[INFO] STANDALONE server is starting up.
[INFO] --- wildfly:6.2.1.Final:deploy-only (start-wildfly) @ jsf-primefaces-wildfly ---
[INFO] --- failsafe:3.7.0:integration-test (default) @ jsf-primefaces-wildfly ---
[INFO] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[INFO]  T E S T S
[INFO] Running com.codenotfound.primefaces.HelloWorldIT
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.860 s -- in com.codenotfound.primefaces.HelloWorldIT
[INFO] Results:
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] --- wildfly:6.2.1.Final:shutdown (stop-wildfly) @ jsf-primefaces-wildfly ---
[INFO] --- failsafe:3.7.0:verify (default) @ jsf-primefaces-wildfly ---
[INFO] BUILD SUCCESS
```

In this tutorial you learned how to run a PrimeFaces application on a Jakarta EE application server, which provides Faces and CDI, and how to install only the parts of WildFly that the application needs.

The next tutorial, the [PrimeFaces on Open Liberty Example](../jsf-primefaces-open-liberty/README.md), runs the application on Open Liberty, another Jakarta EE application server.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jsf-primefaces/issues).
