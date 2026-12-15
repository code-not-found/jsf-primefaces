package com.codenotfound.primefaces;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** The Hello World page, as the tests see it. Only this class knows the ids of the elements. */
public class HelloWorldPage {

  private static final By FIRST_NAME = By.id("helloworld-form:first-name");
  private static final By LAST_NAME = By.id("helloworld-form:last-name");
  private static final By SUBMIT = By.id("helloworld-form:submit");
  private static final By GREETING = By.id("helloworld-form:greeting");

  private final WebDriver driver;

  private HelloWorldPage(WebDriver driver) {
    this.driver = driver;
  }

  public static HelloWorldPage open(WebDriver driver, String baseUrl) {
    driver.get(baseUrl + "/helloworld.xhtml");
    return new HelloWorldPage(driver);
  }

  public String getFirstName() {
    return driver.findElement(FIRST_NAME).getDomProperty("value");
  }

  public String getLastName() {
    return driver.findElement(LAST_NAME).getDomProperty("value");
  }

  public HelloWorldPage enterName(String firstName, String lastName) {
    type(FIRST_NAME, firstName);
    type(LAST_NAME, lastName);
    return this;
  }

  /** Clicks Submit and returns the greeting, as soon as the dialog shows it. */
  public String submit() {
    driver.findElement(SUBMIT).click();
    return new WebDriverWait(driver, Duration.ofSeconds(5))
        .until(ExpectedConditions.visibilityOfElementLocated(GREETING))
        .getText();
  }

  private void type(By field, String text) {
    WebElement input = driver.findElement(field);
    input.clear();
    input.sendKeys(text);
  }
}
