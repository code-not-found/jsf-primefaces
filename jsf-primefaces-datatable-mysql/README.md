# PrimeFaces DataTable with MySQL Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jsf-primefaces-datatable-mysql/)._

This guide walks you through the process of showing rows from a [MySQL](https://www.mysql.com/) database in a [PrimeFaces](https://www.primefaces.org/) `DataTable`. MySQL runs in Docker: [Docker Compose](https://docs.docker.com/compose/) starts it when you run the application, and [Testcontainers](https://testcontainers.com/) starts it for the test. It builds on the [PrimeFaces DataTable Example](../jsf-primefaces-datatable/README.md), which uses an in-memory H2 database.

## What You Will Build

You will build the sortable, filterable and pageable table of cars of the DataTable example, with the cars in a MySQL database. An automated test starts MySQL in a Docker container, opens the page in a headless Chrome browser and checks the rows that the table shows. A second test checks that the application also works with the Docker Compose file that you use to run it.

## What You Need

* About 10 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* [Docker](https://docs.docker.com/get-docker/), for example Docker Desktop, to run MySQL. Without Docker, the application doesn't start and the tests are skipped.
* Google Chrome, for the test. If it is not installed, Selenium downloads a Chrome for Testing build.
* Nothing else: the Maven wrapper downloads Maven for you, Docker downloads MySQL and the application runs on an embedded Tomcat.

> [!TIP]
> If you want to learn more about PrimeFaces, head over to the [PrimeFaces tutorials page](../README.md).

## General Project Overview

Tools used:

* Maven 3.10 (provided by the Maven wrapper)
* Spring Boot 4.2
* JoinFaces 6.2
* PrimeFaces 16.0 (managed by JoinFaces)
* MySQL 9.7 (the `mysql:9.7` Docker image)
* Java 25

Our project has the following directory structure:

```text
jsf-primefaces-datatable-mysql
├── .mvn/wrapper/maven-wrapper.properties
├── compose.yaml
├── mvnw
├── mvnw.cmd
├── pom.xml
└── src
    ├── main
    │   ├── java/com/codenotfound/primefaces
    │   │   ├── Car.java
    │   │   ├── CarRepository.java
    │   │   ├── CarsView.java
    │   │   └── SpringPrimeFacesApplication.java
    │   └── resources
    │       ├── META-INF/resources
    │       │   └── cars.xhtml
    │       ├── application.yml
    │       ├── data.sql
    │       └── schema.sql
    └── test
        ├── java/com/codenotfound/primefaces
        │   ├── CarsViewTest.java
        │   └── DockerComposeTest.java
        └── resources
            └── logback-test.xml
```

The Java classes and the `cars.xhtml` page are the same as in the [DataTable example](../jsf-primefaces-datatable/README.md#prepare-the-database), which explains them. This guide is about what changes when the data is in MySQL.

## Maven Setup

The `pom.xml` is the one of the DataTable example, with the H2 database replaced by:

* `mysql-connector-j`, the JDBC driver of MySQL. Our code doesn't use any of its classes, hence the `runtime` scope.
* `spring-boot-docker-compose`, the [Docker Compose support](https://docs.spring.io/spring-boot/reference/features/dev-services.html#features.dev-services.docker-compose) of Spring Boot, which starts MySQL when you run the application. It is `optional`, and the Spring Boot Maven plugin leaves it out of the executable jar: the jar only contains the MySQL driver and connects to the database you configure.

```xml
    <dependency>
      <groupId>com.mysql</groupId>
      <artifactId>mysql-connector-j</artifactId>
      <scope>runtime</scope>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-docker-compose</artifactId>
      <scope>runtime</scope>
      <optional>true</optional>
    </dependency>
```

For the test there are three more dependencies:

* `testcontainers-mysql` starts MySQL in a Docker container. `testcontainers-junit-jupiter` ties the life of the container to the test class.
* `spring-boot-testcontainers` connects the application to that container, see [Test the DataTable](#test-the-datatable).

```xml
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-testcontainers</artifactId>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.testcontainers</groupId>
      <artifactId>testcontainers-junit-jupiter</artifactId>
      <scope>test</scope>
    </dependency>
    <dependency>
      <groupId>org.testcontainers</groupId>
      <artifactId>testcontainers-mysql</artifactId>
      <scope>test</scope>
    </dependency>
```

Spring Boot manages the versions of all these dependencies.

## Start MySQL with Docker Compose

The `compose.yaml` file in the project root describes a MySQL service: the Docker image to use, and the environment variables with which the [MySQL image](https://hub.docker.com/_/mysql) creates a database and a user at its first start. `mysql:9.7` is the current long-term support (LTS) release of MySQL.

```yaml
services:
  mysql:
    image: mysql:9.7
    environment:
      MYSQL_DATABASE: cars
      MYSQL_USER: codenotfound
      MYSQL_PASSWORD: secret
      MYSQL_ROOT_PASSWORD: verysecret
    ports:
      - "3306"
```

The port is `"3306"` without a host port, so Docker maps the MySQL port to a free port on your machine. That way, it doesn't clash with a MySQL server that already runs on port 3306.

When the application starts, the Docker Compose support of Spring Boot:

1. Finds the `compose.yaml` file in the working directory and runs `docker compose up`.
2. Recognizes the `mysql` service by its image name, and waits until the MySQL port accepts connections.
3. Creates the connection details for the `DataSource` from the service: the URL with the mapped port, and the user and password from the environment variables. We don't need any `spring.datasource.*` properties.
4. Runs `docker compose stop` when the application stops. The container and its data stay, so the next start is faster.

## Prepare the Database

With H2, Spring Boot creates the tables and runs `data.sql` for us. It only does that for an embedded database. For MySQL:

* [`spring.sql.init.mode`](https://docs.spring.io/spring-boot/how-to/data-initialization.html#howto.data-initialization.using-basic-sql-scripts) is `embedded` by default, so Spring Boot doesn't run any SQL script. We set it to `always`.
* [`spring.jpa.hibernate.ddl-auto`](https://docs.spring.io/spring-boot/how-to/data-initialization.html#howto.data-initialization.using-hibernate) is `none` by default, so Hibernate doesn't create the tables. We create the table ourselves in `schema.sql`, and set the property to `validate`: Hibernate checks at startup that the `Car` entity matches the table, and the application doesn't start if it doesn't. If you rename the `model_year` column in `schema.sql`, for example, the startup fails with `Schema validation: missing column [model_year] in table [car]`.

```yaml
spring:
  sql:
    init:
      # also run schema.sql and data.sql on a database that isn't embedded
      mode: always
  jpa:
    hibernate:
      # check that the entities match the tables that schema.sql creates
      ddl-auto: validate

logging:
  level:
    root: WARN
    com.codenotfound: INFO
```

Spring Boot runs `schema.sql` first and then `data.sql`, both before Hibernate starts. That's why we don't need the `defer-datasource-initialization` property of the DataTable example anymore.

The `schema.sql` script drops the table first. The MySQL container keeps its data between runs, so without the `DROP TABLE`, every start would add the ten cars again.

```sql
DROP TABLE IF EXISTS car;

CREATE TABLE car (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  brand VARCHAR(255) NOT NULL,
  model_year INT NOT NULL,
  color VARCHAR(255) NOT NULL
);
```

The `data.sql` script is the same as in the DataTable example.

> [!NOTE]
> A script that drops and fills the table at every start is fine for an example. In a real application, the data must survive a restart: use a database migration tool such as [Flyway](https://docs.spring.io/spring-boot/how-to/data-initialization.html#howto.data-initialization.migration-tool.flyway) or Liquibase, which only applies the changes that the database doesn't have yet.

These are the beans that Spring Boot creates for the database. Compared to the DataTable example, only the connection details are new:

| Bean created by Spring Boot | Used by | Configured by |
| --- | --- | --- |
| `JdbcConnectionDetails` | the `DataSource`, for the URL, user and password | the `mysql` service in `compose.yaml` when you run the application, the MySQL container in the test |
| `DataSource` (a HikariCP connection pool) | Hibernate and the script initializer, to connect to MySQL | `spring.datasource.*`, for example the pool size; the connection itself comes from the connection details |
| `EntityManagerFactory` (Hibernate) | the Spring Data repositories, to read and write entities | `spring.jpa.*`, here `spring.jpa.hibernate.ddl-auto` |
| `DataSourceScriptDatabaseInitializer` | Spring Boot, to run `schema.sql` and `data.sql` at startup | `spring.sql.init.*`, here `spring.sql.init.mode` |

## Run the Application

Make sure Docker is running. Then open a command prompt in the project root folder and execute the following command (on Windows, use `mvnw` instead of `./mvnw`):

```bash
./mvnw spring-boot:run
```

The first time, Docker downloads the MySQL image, which takes a while. Open a web browser and go to [http://localhost:8080/cars.xhtml](http://localhost:8080/cars.xhtml). The page is the same as in the DataTable example, with the data from MySQL:

![PrimeFaces DataTable with cars](../jsf-primefaces-datatable/images/datatable-cars.png)

Stop the application with `Ctrl+C`. Spring Boot then stops the MySQL container. To remove the container, run `docker compose down`.

If Docker isn't running, the application doesn't start:

```text
org.springframework.boot.docker.compose.core.DockerProcessStartException: Unable to start docker process. Is docker correctly installed?
```

## Test the DataTable

The `CarsViewTest` is the test of the [DataTable example](../jsf-primefaces-datatable/README.md#test-the-datatable), which explains how it opens the page in a headless Chrome browser and checks the rows. Only the start of the class is new:

```java
// the test doesn't use the Chrome DevTools Protocol, so hide the warning that Selenium has no
// DevTools support for the installed Chrome version
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
    properties = "logging.level.org.openqa.selenium.devtools=ERROR")
// skip the test instead of failing it when Docker isn't available
@Testcontainers(disabledWithoutDocker = true)
class CarsViewTest {

  // a new MySQL database in Docker, started before the application context
  @Container
  @ServiceConnection
  static MySQLContainer mysql = new MySQLContainer("mysql:9.7");
```

* [`@Testcontainers`](https://java.testcontainers.org/test_framework_integration/junit_5/) starts the containers in the `static` fields annotated with `@Container` before the first test of the class, and stops them after the last one. With [`disabledWithoutDocker = true`](https://javadoc.io/static/org.testcontainers/testcontainers-junit-jupiter/2.0.5/org/testcontainers/junit/jupiter/Testcontainers.html#disabledWithoutDocker%28%29), the tests are skipped instead of failing when there is no Docker.
* `MySQLContainer` starts the `mysql:9.7` image with a database, a user and a password of its own. It is the same image as in `compose.yaml`.
* [`@ServiceConnection`](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html#testing.testcontainers.service-connections) makes Spring Boot create the `JdbcConnectionDetails` from the container, in the same way as from the Docker Compose service. The application connects to the container without any `spring.datasource.*` properties.

Every run of the test starts with a new, empty database, so the test doesn't depend on what is in your local MySQL container.

Spring Boot skips the Docker Compose support in tests. The `DockerComposeTest` turns it on with `spring.docker.compose.skip.in-tests=false`, so we also know that `compose.yaml` works. It checks the MySQL version through a [`JdbcClient`](https://docs.spring.io/spring-framework/reference/data-access/jdbc/core.html#jdbc-JdbcClient) and counts the cars:

```java
// Spring Boot ignores compose.yaml in tests unless we ask for it
@SpringBootTest(properties = "spring.docker.compose.skip.in-tests=false")
// skip the test instead of failing it when Docker isn't available
@Testcontainers(disabledWithoutDocker = true)
class DockerComposeTest {

  @Autowired
  private JdbcClient jdbcClient;

  @Autowired
  private CarRepository carRepository;

  @Test
  void testApplicationUsesMySqlOfComposeFile() {
    assertThat(jdbcClient.sql("SELECT VERSION()").query(String.class).single()).startsWith("9.7");
    assertThat(carRepository.count()).isEqualTo(10);
  }
}
```

This test has no containers of its own: it only uses `@Testcontainers` to be skipped without Docker.

Testcontainers starts MySQL before Spring Boot configures the logging, so the levels in the `application.yml` don't apply yet, and Testcontainers would log every step of the download and the start of the container. The `logback-test.xml` file sets the same levels as the `application.yml` from the start, with the console output of Spring Boot:

```xml
<configuration>
  <include resource="org/springframework/boot/logging/logback/defaults.xml" />
  <include resource="org/springframework/boot/logging/logback/console-appender.xml" />

  <root level="WARN">
    <appender-ref ref="CONSOLE" />
  </root>
  <logger name="com.codenotfound" level="INFO" />
</configuration>
```

To run the tests, make sure Docker is running and execute the following command:

```bash
./mvnw test
```

The result is a successful build:

```text
[INFO] Running com.codenotfound.primefaces.CarsViewTest
Dec 15, 2026 11:36:15 AM io.opentelemetry.api.GlobalOpenTelemetry maybeAutoConfigureAndSetGlobal
INFO: AutoConfiguredOpenTelemetrySdk found on classpath but automatic configuration is disabled. To enable, run your JVM with -Dotel.java.global-autoconfigure.enabled=true
2026-12-15T11:36:23.701+01:00  INFO 27180 --- [           main] c.codenotfound.primefaces.CarsViewTest   : Starting CarsViewTest using Java 25.0.5.1 with PID 27180 (started by CodeNotFound in D:\repos\jsf-primefaces\jsf-primefaces-datatable-mysql)
2026-12-15T11:36:23.705+01:00  INFO 27180 --- [           main] c.codenotfound.primefaces.CarsViewTest   : No active profile set, falling back to 1 default profile: "default"
2026-12-15T11:36:33.010+01:00  INFO 27180 --- [           main] c.codenotfound.primefaces.CarsViewTest   : Started CarsViewTest in 9.526 seconds (process running for 20.429)
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 24.41 s -- in com.codenotfound.primefaces.CarsViewTest
[INFO] Running com.codenotfound.primefaces.DockerComposeTest
2026-12-15T11:36:39.251+01:00  INFO 27180 --- [           main] c.c.primefaces.DockerComposeTest         : Starting DockerComposeTest using Java 25.0.5.1 with PID 27180 (started by CodeNotFound in D:\repos\jsf-primefaces\jsf-primefaces-datatable-mysql)
2026-12-15T11:36:39.252+01:00  INFO 27180 --- [           main] c.c.primefaces.DockerComposeTest         : No active profile set, falling back to 1 default profile: "default"
2026-12-15T11:36:42.377+01:00  INFO 27180 --- [           main] c.c.primefaces.DockerComposeTest         : Started DockerComposeTest in 3.147 seconds (process running for 29.796)
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 3.388 s -- in com.codenotfound.primefaces.DockerComposeTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

> [!NOTE]
> The `GlobalOpenTelemetry` message comes from the MySQL driver, which supports tracing with [OpenTelemetry](https://opentelemetry.io/) when it finds OpenTelemetry on the classpath. Selenium brings OpenTelemetry along, so the message only appears in the tests. It is harmless: nothing is traced.

Without Docker, Testcontainers logs `Could not find a valid Docker environment` with the configurations it tried. The build is successful, but the tests are skipped:

```text
[WARNING] Tests run: 4, Failures: 0, Errors: 0, Skipped: 4, Time elapsed: 0.009 s -- in com.codenotfound.primefaces.CarsViewTest
[WARNING] Tests run: 1, Failures: 0, Errors: 0, Skipped: 1, Time elapsed: 0 s -- in com.codenotfound.primefaces.DockerComposeTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 5
[INFO] BUILD SUCCESS
```

In this tutorial you learned how to show the rows of a MySQL database in a PrimeFaces DataTable, how Spring Boot starts MySQL with Docker Compose when you run the application, and how Testcontainers gives each test run a new MySQL database.

The next tutorial, the [PrimeFaces Spring Security Example](../jsf-primefaces-spring-security/README.md), shows how to secure the pages of a PrimeFaces application with a login page.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jsf-primefaces/issues).
