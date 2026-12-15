package com.codenotfound.primefaces;

import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WelcomePageConfig {

  @Bean
  public WebServerFactoryCustomizer<TomcatServletWebServerFactory> welcomePage() {
    return factory -> factory
        .addContextCustomizers(context -> context.addWelcomeFile("helloworld.xhtml"));
  }
}
