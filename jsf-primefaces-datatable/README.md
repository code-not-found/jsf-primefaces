# PrimeFaces DataTable Example

_This tutorial is also on [codenotfound.com](https://codenotfound.com/blog/jsf-primefaces-datatable/)._

This guide walks you through the process of showing rows from a database in a [PrimeFaces](https://www.primefaces.org/) `DataTable`, with sorting, filtering and pagination. The data comes from an embedded [H2](https://www.h2database.com/html/main.html) database through [Spring Data JPA](https://spring.io/projects/spring-data-jpa). It builds on the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md).

## What You Will Build

You will build a page with a table of cars that the application loads from a database at startup. You can sort the table by clicking a column header, filter it on brand and color, and browse it page by page. An automated test does all of this in a headless Chrome browser and checks the rows that the table shows.

## What You Need

* About 11 minutes to read
* A favorite text editor or IDE
* A JDK, version 17 or later. The example uses Java 25.
* Google Chrome, for the test. If it is not installed, Selenium downloads a Chrome for Testing build.
* Nothing else: the Maven wrapper downloads Maven for you, the database runs in memory and the application runs on an embedded Tomcat.

> [!TIP]
> If you want to learn more about PrimeFaces, head over to the [PrimeFaces tutorials page](../README.md).

## What is the PrimeFaces DataTable?

The [`p:dataTable`](https://primefaces.github.io/primefaces/16_0_0/#/components/datatable) component **displays data in a table**. You give it a list or a data model, and define a column for each property you want to show. It comes with built-in features such as sorting, filtering, pagination, row selection and editing. Sorting, filtering and changing the page are done with Ajax requests, so only the table is updated, not the whole page.

## General Project Overview

Tools used:

* Maven 3.10 (provided by the Maven wrapper)
* Spring Boot 4.2
* JoinFaces 6.2
* PrimeFaces 16.0 (managed by JoinFaces)
* Java 25

Our project has the following directory structure:

```text
jsf-primefaces-datatable
├── .mvn/wrapper/maven-wrapper.properties
├── images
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
    │       └── data.sql
    └── test
        └── java/com/codenotfound/primefaces
            └── CarsViewTest.java
```

## Maven Setup

The `pom.xml` is the one of the [PrimeFaces Hello World Example](../jsf-primefaces-hello-world/README.md#maven-setup), which explains it, with two extra dependencies:

* `spring-boot-starter-data-jpa` brings in [Spring Data JPA](https://spring.io/projects/spring-data-jpa), with Hibernate as the [Jakarta Persistence](https://jakarta.ee/specifications/persistence/) (JPA) implementation, and the Spring Boot auto-configuration for them.
* `h2` is the H2 database. Because it is on the classpath and we configure no database URL, Spring Boot [starts an in-memory H2 database](https://docs.spring.io/spring-boot/reference/data/sql.html#data.sql.datasource.embedded) for us. It has the `runtime` scope, as our code doesn't use any H2 class.

```xml
    <dependency>
      <groupId>org.joinfaces</groupId>
      <artifactId>primefaces-spring-boot-starter</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
      <groupId>com.h2database</groupId>
      <artifactId>h2</artifactId>
      <scope>runtime</scope>
    </dependency>
```

## Prepare the Database

The `Car` class is a JPA **entity**: `@Entity` maps it to the `car` table, and each `Car` object is a row in it. `@Id` marks the primary key, and `@GeneratedValue` lets the database generate it.

We can't use a Java record here: JPA needs a no-argument constructor and fields that it can set. The constructor is `protected`, so only JPA uses it. There are no setters and no other constructor: the cars come from a SQL script and the table only shows them.

```java
package com.codenotfound.primefaces;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Car {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String brand;

  // YEAR is a keyword in SQL, so the column gets another name
  @Column(name = "model_year")
  private int year;

  private String color;

  protected Car() {
    // for JPA
  }

  public Long getId() {
    return id;
  }

  public String getBrand() {
    return brand;
  }

  public int getYear() {
    return year;
  }

  public String getColor() {
    return color;
  }
}
```

> [!NOTE]
> `YEAR` is a [keyword in H2](https://www.h2database.com/html/advanced.html#keywords) 2.x, as in standard SQL. Without the `@Column` annotation, Hibernate creates a column called `year` and H2 rejects the table definition with `Syntax error in SQL statement "create table car ([*]year integer not null, ...)"; expected "identifier"`. With `@Column(name = "model_year")`, the Java property is still called `year`, but the column is `model_year`.

To read the cars, we create a [Spring Data repository](https://docs.spring.io/spring-data/jpa/reference/repositories/core-concepts.html): an interface that extends `JpaRepository`, with the entity class and the type of its id as type arguments. Spring Data generates the implementation at startup, with methods such as `findAll()`, `findById()` and `save()`. We don't need an annotation: Spring Boot finds the repository interfaces in the package of our application class.

```java
package com.codenotfound.primefaces;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CarRepository extends JpaRepository<Car, Long> {
}
```

Finally, we fill the table with cars. When it uses an embedded database, Spring Boot [runs the `data.sql` script](https://docs.spring.io/spring-boot/how-to/data-initialization.html#howto.data-initialization.using-basic-sql-scripts) from the root of the classpath at startup, so we put it in `src/main/resources`:

```sql
INSERT INTO car (brand, model_year, color) VALUES
  ('Audi', 1992, 'Red'),
  ('Fiat', 2001, 'Red'),
  ('Mercedes', 1991, 'Brown'),
  ('Fiat', 1962, 'Black'),
  ('Renault', 1997, 'Brown'),
  ('Renault', 1967, 'Maroon'),
  ('Renault', 1986, 'Yellow'),
  ('BMW', 1970, 'Maroon'),
  ('Fiat', 1990, 'Silver'),
  ('Renault', 1972, 'Black');
```

The table itself is created by Hibernate, from the `Car` entity. For an embedded database, Spring Boot sets [`spring.jpa.hibernate.ddl-auto`](https://docs.spring.io/spring-boot/how-to/data-initialization.html#howto.data-initialization.using-hibernate) to `create-drop`, so Hibernate creates the tables at startup and drops them at shutdown. By default, however, Spring Boot runs `data.sql` **before** Hibernate creates the tables, and the script fails with `Table "CAR" not found`. The `defer-datasource-initialization` property in the `application.yml` turns the order around:

```yaml
spring:
  jpa:
    # run data.sql after Hibernate has created the tables
    defer-datasource-initialization: true

logging:
  level:
    root: WARN
    com.codenotfound: INFO
```

These are the beans that Spring Boot creates for the database, and the properties that configure them. We only set one property, everything else uses its defaults:

| Bean created by Spring Boot | Used by | Configured by |
| --- | --- | --- |
| `DataSource` (an in-memory H2 database) | Hibernate and the script initializer, to connect to the database | `spring.datasource.*`, here nothing, so Spring Boot picks an embedded database |
| `EntityManagerFactory` (Hibernate) | the Spring Data repositories, to read and write entities | `spring.jpa.*`, for example `spring.jpa.hibernate.ddl-auto` |
| `DataSourceScriptDatabaseInitializer` | Spring Boot, to run `data.sql` at startup | `spring.sql.init.*`, and `spring.jpa.defer-datasource-initialization` for the moment it runs |
| the `CarRepository` implementation | our `CarsView` | nothing: Spring Data generates it from the interface |

## Create the Backing Bean

The `CarsView` bean provides the data for the table. Spring injects the `CarRepository` through the constructor.

Instead of a `List<Car>`, the bean gives the table a `LazyDataModel`. We use the `DefaultLazyDataModel` of PrimeFaces, which takes a supplier that returns the data. The model sorts, filters and pages the list that the supplier returns. Our supplier asks the repository for all cars, sorted on their id, so the order of the rows is fixed. The `filterBy` argument contains the active filters, which we don't need, as the model filters the list itself.

```java
package com.codenotfound.primefaces;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import org.primefaces.model.DefaultLazyDataModel;
import org.primefaces.model.LazyDataModel;
import org.springframework.data.domain.Sort;

@Named
@RequestScoped
public class CarsView {

  private final LazyDataModel<Car> cars;

  public CarsView(CarRepository carRepository) {
    // the table sorts, filters and pages the cars that the supplier returns
    cars = DefaultLazyDataModel.<Car>builder()
        .valueSupplier(filterBy -> carRepository.findAll(Sort.by("id")))
        .build();
  }

  public LazyDataModel<Car> getCars() {
    return cars;
  }
}
```

The bean is `@RequestScoped`, as in the Hello World example, so it is created for every request. The [PrimeFaces DataTable documentation](https://primefaces.github.io/primefaces/16_0_0/#/components/datatable) recommends this: don't keep the data in a longer-living scope such as `@ViewScoped`, as that makes the session big and the data can get out of date. The table itself remembers how it is sorted and filtered and which page it shows, so a new bean for every Ajax request is no problem. The supplier is called on every request: with Hibernate SQL logging on, the [sort test](#test-the-datatable) shows one `select` for opening the page and one for sorting.

> [!TIP]
> The `DefaultLazyDataModel` sorts, filters and pages the complete list in memory. That is fine for a small table like this one. For a large table, let the database do that work: PrimeFaces also comes with a `JPALazyDataModel`, which creates the JPA queries for sorting, filtering and pagination itself. See *Lazy Loading* in the [DataTable documentation](https://primefaces.github.io/primefaces/16_0_0/#/components/datatable).

## Create the PrimeFaces DataTable

The `cars.xhtml` page contains a `p:dataTable` inside a form, as the sorting, filtering and pagination requests submit the form.

```xhtml
<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml"
  xmlns:h="jakarta.faces.html"
  xmlns:p="primefaces">

<h:head>
  <title>PrimeFaces DataTable Example</title>
</h:head>

<h:body>
  <h:form id="cars-form">

    <p:dataTable id="cars" var="car" value="#{carsView.cars}"
      paginator="true" rows="5">
      <p:column id="id" field="id" headerText="Id" filterable="false" />
      <p:column id="year" field="year" headerText="Year" filterable="false" />
      <p:column id="brand" field="brand" headerText="Brand" filterMatchMode="contains" />
      <p:column id="color" field="color" headerText="Color" filterMatchMode="contains" />
    </p:dataTable>

  </h:form>
</h:body>
</html>
```

* `value` points to the data model of our bean. For each car, the table creates a row, in which the current car is available as the variable named by `var`.
* `paginator="true"` and `rows="5"` show five cars per page, with a paginator below the table.
* Each `p:column` shows one property of the car. The `field` attribute names the property. It is the short form for showing `#{car.year}` in the cell, sorting on it and filtering on it, so a column with `field` is sortable and filterable out of the box. `headerText` is the title of the column.
* Filtering on the id and the year isn't useful, so we turn it off with `filterable="false"`. For the brand and the color, `filterMatchMode="contains"` matches the text you type anywhere in the value. The default is `startsWith`.
* The `id` attributes are not needed by PrimeFaces. We set them so the test can find the elements, for example the filter field of the brand column, `cars-form:cars:brand:filter`.

## Run the Application

To run the application, open a command prompt in the project root folder and execute the following command (on Windows, use `mvnw` instead of `./mvnw`):

```bash
./mvnw spring-boot:run
```

Open a web browser and go to [http://localhost:8080/cars.xhtml](http://localhost:8080/cars.xhtml). The table shows the first five cars:

![PrimeFaces DataTable with cars](images/datatable-cars.png)

Click the header of a column to sort on it. Click again to sort descending, and a third time to remove the sorting. Type in the filter field of the brand to only show matching cars, for example the Renaults:

![PrimeFaces DataTable filtered on brand](images/datatable-filtered.png)

Stop the application with `Ctrl+C`.

## Test the DataTable

The `CarsViewTest` starts the application on a free port and opens the page in a headless Chrome browser, in the same way as the test of the [Hello World example](../jsf-primefaces-hello-world/README.md#test-the-page-in-a-browser). Each test checks the contents of one column of the rows on the current page:

* `testFirstPageShowsFiveCars()` checks the brands of the first five cars.
* `testNextPageShowsTheOtherCars()` clicks the next page button of the paginator.
* `testFilterByBrand()` types `Renault` in the filter field of the brand column.
* `testSortByYear()` clicks the header of the year column.

The table is updated with an Ajax request, so the test can't check the column right after the action. `updateTable()` remembers the first row of the table, runs the action and then waits (at most 5 seconds) until that row is no longer on the page: PrimeFaces replaces all rows when the response arrives. Only then does the test check the new rows.

```java
package com.codenotfound.primefaces;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;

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
class CarsViewTest {

  private static final String ROWS = "[id='cars-form:cars_data'] > tr";
  private static final int YEAR = 2;
  private static final int BRAND = 3;

  @LocalServerPort
  private int port;

  private WebDriver driver;

  @BeforeEach
  void setUp() {
    // Chrome without a window, so the test also runs on a build server
    driver = new ChromeDriver(new ChromeOptions().addArguments("--headless"));
    driver.get("http://localhost:" + port + "/cars.xhtml");
  }

  @AfterEach
  void tearDown() {
    driver.quit();
  }

  @Test
  void testFirstPageShowsFiveCars() {
    assertThat(column(BRAND)).containsExactly("Audi", "Fiat", "Mercedes", "Fiat", "Renault");
  }

  @Test
  void testNextPageShowsTheOtherCars() {
    updateTable(() -> driver.findElement(By.cssSelector(".ui-paginator-next")).click());

    assertThat(column(BRAND)).containsExactly("Renault", "Renault", "BMW", "Fiat", "Renault");
  }

  @Test
  void testFilterByBrand() {
    updateTable(() -> driver.findElement(By.id("cars-form:cars:brand:filter")).sendKeys("Renault"));

    assertThat(column(BRAND)).containsOnly("Renault");
    assertThat(column(YEAR)).containsExactly("1997", "1967", "1986", "1972");
  }

  @Test
  void testSortByYear() {
    updateTable(() -> driver.findElement(By.id("cars-form:cars:year")).click());

    assertThat(column(YEAR)).containsExactly("1962", "1967", "1970", "1972", "1986");
  }

  /** The texts of a column of the rows on the current page (1 is the first column). */
  private List<String> column(int index) {
    return driver.findElements(By.cssSelector(ROWS + " > td:nth-child(" + index + ")")).stream()
        .map(WebElement::getText).toList();
  }

  /** Runs the action and waits until the table rows are replaced by the Ajax update. */
  private void updateTable(Runnable action) {
    WebElement firstRow = driver.findElement(By.cssSelector(ROWS));
    action.run();
    new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.stalenessOf(firstRow));
  }
}
```

The ids of Faces contain a colon, which has a special meaning in CSS selectors. That's why the `ROWS` selector uses the attribute selector `[id='cars-form:cars_data']` to find the body of the table.

To run the tests, execute the following command:

```bash
./mvnw test
```

The result is a successful build:

```text
2026-12-15T09:01:06.872+01:00  INFO 23672 --- [           main] c.codenotfound.primefaces.CarsViewTest   : Starting CarsViewTest using Java 25.0.5.1 with PID 23672 (started by CodeNotFound in D:\repos\jsf-primefaces\jsf-primefaces-datatable)
2026-12-15T09:01:06.875+01:00  INFO 23672 --- [           main] c.codenotfound.primefaces.CarsViewTest   : No active profile set, falling back to 1 default profile: "default"
2026-12-15T09:01:15.135+01:00  INFO 23672 --- [           main] c.codenotfound.primefaces.CarsViewTest   : Started CarsViewTest in 8.522 seconds (process running for 9.513)
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 14.18 s -- in com.codenotfound.primefaces.CarsViewTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

In this tutorial you learned how to show database rows in a PrimeFaces DataTable with Spring Data JPA, and how to make the table sortable, filterable and pageable.

The next tutorial, the [PrimeFaces DataTable with MySQL Example](../jsf-primefaces-datatable-mysql/README.md), shows the same table with the data in a MySQL database.

If you found this sample useful or have a question you would like to ask, [open an issue or start a discussion on GitHub](https://github.com/code-not-found/jsf-primefaces/issues).
