# PrimeFaces for Jakarta Faces Tutorials

[![Build](https://github.com/code-not-found/jsf-primefaces/actions/workflows/build.yml/badge.svg)](https://github.com/code-not-found/jsf-primefaces/actions/workflows/build.yml)
[![CodeQL](https://github.com/code-not-found/jsf-primefaces/actions/workflows/codeql.yml/badge.svg)](https://github.com/code-not-found/jsf-primefaces/actions/workflows/codeql.yml)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=code-not-found_jsf-primefaces&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=code-not-found_jsf-primefaces)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=code-not-found_jsf-primefaces&metric=coverage)](https://sonarcloud.io/summary/new_code?id=code-not-found_jsf-primefaces)
[![MIT licensed](https://img.shields.io/badge/license-MIT-blue.svg)](./LICENSE)

Hands-on tutorials that get you up and running with [PrimeFaces](https://www.primefaces.org/) for [Jakarta Faces](https://jakarta.ee/specifications/faces/) (formerly JavaServer Faces, JSF).

Every tutorial is a **self-contained Maven project** with detailed explanations, working source code and a test that proves it works. The explanation lives in the `README.md` of each folder, right next to the code it describes. Most tutorials run on **Spring Boot 4.2** with [JoinFaces](https://github.com/joinfaces/joinfaces), the deployment tutorials show a plain Jakarta Faces application on Tomcat, Jetty, WildFly and Open Liberty. Everything is built and tested on every change with **Java 25**.

> [!NOTE]
> These tutorials are being updated from JSF 2.2 and Spring Boot 1.5/2.1 to Jakarta Faces 4.1, PrimeFaces 16 and Spring Boot 4.2. The *Status* column shows which ones are done.

## What is PrimeFaces?

[Jakarta Faces](https://jakarta.ee/specifications/faces/) is the component-based web framework of Jakarta EE: you build pages from components in Facelets (`.xhtml`) files and bind them to Java beans.

PrimeFaces is an open source **component library** for Jakarta Faces. It provides more than 100 ready-made components, such as data tables, charts, dialogs and form inputs, with built-in Ajax support and themes. PrimeFaces is developed by PrimeTek.

## Tutorials

The tutorials are ordered as a learning path. If you are new to PrimeFaces, start at the top.

_Would you like to see another tutorial? [Open an issue](https://github.com/code-not-found/jsf-primefaces/issues)._

### Basics

| Tutorial | What you will learn | Status |
| --- | --- | --- |
| [PrimeFaces Hello World Example](jsf-primefaces-hello-world/README.md) | Build a page with PrimeFaces components, run it with Spring Boot and JoinFaces, and test it with Selenium | Up to date |
| [PrimeFaces Welcome Page Redirect Example](jsf-primefaces-welcome-page-redirect/README.md) | Show your start page when a user opens the root URL, by adding a welcome file to the embedded Tomcat | Up to date |
| [PrimeFaces Themes Example](jsf-primefaces-themes/README.md) | Change the look of all components with one of the PrimeFaces themes, such as Bootstrap | Up to date |

### Data

| Tutorial | What you will learn | Status |
| --- | --- | --- |
| [PrimeFaces DataTable Example](jsf-primefaces-datatable/README.md) | Show database rows in a sortable, filterable, paged DataTable with Spring Data JPA | Up to date |
| [PrimeFaces DataTable with MySQL Example](jsf-primefaces-datatable-mysql/README.md) | Show the DataTable with the data in MySQL, started with Docker Compose and tested with Testcontainers | Up to date |

### Security

| Tutorial | What you will learn | Status |
| --- | --- | --- |
| [PrimeFaces Spring Security Example](jsf-primefaces-spring-security/README.md) | Protect your pages with a PrimeFaces login page, roles and CSRF protection from Spring Security | Up to date |
| [PrimeFaces Login Servlet Filter Example](jsf-login-servlet-filter/README.md) | Protect your pages with a servlet filter and the HTTP session, without a security framework | Up to date |

### Testing

| Tutorial | What you will learn | Status |
| --- | --- | --- |
| [PrimeFaces Selenium Testing Example](jsf-primefaces-unit-testing-selenium/README.md) | Keep browser tests readable with a page object, and save a screenshot when a test fails | Up to date |

### Deployment

| Tutorial | What you will learn | Status |
| --- | --- | --- |
| [PrimeFaces on a Standalone Tomcat](jsf-primefaces-standalone-tomcat/README.md) | Package a Spring Boot and JoinFaces application as a WAR and deploy it on an external Tomcat | Up to date |
| [PrimeFaces on Apache Tomcat](jsf-primefaces-apache-tomcat/README.md) | Run a plain Jakarta Faces application, without Spring Boot, on Apache Tomcat | Up to date |
| [PrimeFaces on Jetty](jsf-primefaces-jetty/README.md) | Run a plain Jakarta Faces application on Jetty | Up to date |
| [PrimeFaces on WildFly](jsf-primefaces-wildfly/README.md) | Run a plain Jakarta Faces application on WildFly, which provides Faces itself | Up to date |
| [PrimeFaces on Open Liberty](jsf-primefaces-open-liberty/README.md) | Run a plain Jakarta Faces application on Open Liberty, and pick up code changes while it runs with dev mode | Up to date |

## Requirements

* A JDK. The tutorials use **Java 25**, a free open source build is available from [Eclipse Temurin](https://adoptium.net/temurin/releases/?version=25). Spring Boot 4, JoinFaces 6 and the Jakarta EE 11 servers run on Java 17 and higher, so an older JDK works if you change the `java.version` property in the `pom.xml`.
* Nothing else: every project contains the [Maven wrapper](https://maven.apache.org/tools/wrapper/), so you build it with `./mvnw verify` (`mvnw verify` on Windows). Run `./mvnw verify` in the repository root to build all tutorials at once.

## Looking for the old versions?

These tutorials used to target JSF 2.2, PrimeFaces 6 and Spring Boot 1.5 and 2.1. That code is still available under the [`legacy` tag](https://github.com/code-not-found/jsf-primefaces/tree/legacy), including the WebSphere Application Server example that the Open Liberty tutorial replaces.

## References

* [PrimeFaces - Showcase](https://www.primefaces.org/showcase/)
* [PrimeFaces - Documentation](https://primefaces.github.io/primefaces/16_0_0/#/)
* [GitHub - primefaces/primefaces](https://github.com/primefaces/primefaces)
* [JoinFaces - Reference Documentation](https://docs.joinfaces.org/current/reference/)
* [Jakarta Faces - Specification](https://jakarta.ee/specifications/faces/)
* [Stack Overflow - PrimeFaces Questions](https://stackoverflow.com/questions/tagged/primefaces)
