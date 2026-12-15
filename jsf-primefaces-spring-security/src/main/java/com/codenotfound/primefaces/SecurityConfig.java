package com.codenotfound.primefaces;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) {
    return http
        // every page needs a logged-in user, except the resources (CSS, JavaScript) of Faces
        .authorizeHttpRequests(authorize -> authorize
            .requestMatchers("/jakarta.faces.resource/**").permitAll()
            .anyRequest().authenticated())
        // our own login page, which anyone may see
        .formLogin(form -> form
            .loginPage("/login.xhtml")
            .failureUrl("/login.xhtml?error")
            .permitAll())
        .logout(logout -> logout
            .logoutSuccessUrl("/login.xhtml?logout")
            .permitAll())
        .build();
  }

  @Bean
  public UserDetailsService userDetailsService() {
    // the passwords are 1234 and 5678, stored as BCrypt hashes
    return new InMemoryUserDetailsManager(
        User.withUsername("john.doe")
            .password("{bcrypt}$2a$10$EvnfdX/XQUae4pPyKbXQveIq9AdQ79AMuTsMThnbRAoqvbxy6GmYq")
            .roles("USER")
            .build(),
        User.withUsername("jane.doe")
            .password("{bcrypt}$2a$10$Ffxqr2rX7MBePK3Bn/jBuuL/GFMmJTAnaUaJs1MfKO4VaQMltzQa2")
            .roles("ADMIN")
            .build());
  }
}
