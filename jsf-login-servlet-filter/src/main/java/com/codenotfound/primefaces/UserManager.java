package com.codenotfound.primefaces;

import java.util.Optional;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Named
@RequestScoped
public class UserManager {

  // the name of the session attribute that holds the logged-in user
  public static final String USER = "user";

  private static final Logger LOGGER = LoggerFactory.getLogger(UserManager.class);

  private final UserService userService;

  private String userName;
  private String password;

  public UserManager(UserService userService) {
    this.userService = userService;
  }

  public String login() {
    FacesContext facesContext = FacesContext.getCurrentInstance();
    Optional<User> user = userService.authenticate(userName, password);

    if (user.isEmpty()) {
      LOGGER.info("login failed for '{}'", userName);
      facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
          "Login failed", "Invalid or unknown credentials."));
      return null;
    }

    ExternalContext externalContext = facesContext.getExternalContext();
    // a new session id, so that a session id that an attacker knows doesn't get logged in
    ((HttpServletRequest) externalContext.getRequest()).changeSessionId();
    externalContext.getSessionMap().put(USER, user.get());

    LOGGER.info("login successful for '{}'", userName);
    return "/secured/home.xhtml?faces-redirect=true";
  }

  public String logout() {
    User user = getCurrentUser();
    FacesContext.getCurrentInstance().getExternalContext().invalidateSession();

    LOGGER.info("logout successful for '{}'", user.userName());
    return "/logout.xhtml?faces-redirect=true";
  }

  public User getCurrentUser() {
    return (User) FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
        .get(USER);
  }

  public String getUserName() {
    return userName;
  }

  public void setUserName(String userName) {
    this.userName = userName;
  }

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}
