package com.codenotfound.primefaces;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

import org.springframework.security.core.context.SecurityContextHolder;

@Named
@RequestScoped
public class HelloWorld {

  public String showGreeting() {
    // the user who is logged in, as Spring Security keeps it for the current request
    String userName = SecurityContextHolder.getContext().getAuthentication().getName();
    return "Hello " + userName + "!";
  }
}
