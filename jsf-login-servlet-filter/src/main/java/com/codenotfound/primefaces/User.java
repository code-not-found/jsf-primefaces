package com.codenotfound.primefaces;

import java.io.Serializable;

public record User(String userName, String firstName, String lastName) implements Serializable {

  public String fullName() {
    return firstName + " " + lastName;
  }
}
