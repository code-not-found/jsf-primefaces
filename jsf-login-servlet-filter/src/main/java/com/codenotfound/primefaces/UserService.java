package com.codenotfound.primefaces;

import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class UserService {

  private record Account(User user, String password) {
  }

  // a real application looks up its users in a database, which only stores password hashes
  private final Map<String, Account> accounts =
      Map.of("john.doe", new Account(new User("john.doe", "John", "Doe"), "1234"));

  public Optional<User> authenticate(String userName, String password) {
    return Optional.ofNullable(accounts.get(userName))
        .filter(account -> account.password().equals(password))
        .map(Account::user);
  }
}
