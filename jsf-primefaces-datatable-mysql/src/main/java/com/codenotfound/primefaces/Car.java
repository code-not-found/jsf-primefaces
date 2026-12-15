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

  public Car(String brand, int year, String color) {
    this.brand = brand;
    this.year = year;
    this.color = color;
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
