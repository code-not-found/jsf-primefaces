package com.codenotfound.primefaces;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.boot.web.servlet.FilterRegistration;
import org.springframework.stereotype.Component;

@Component
@FilterRegistration(urlPatterns = "/secured/*")
public class LoginFilter extends HttpFilter {

  private static final String LOGIN_PAGE = "/login.xhtml";

  @Override
  protected void doFilter(HttpServletRequest request, HttpServletResponse response,
      FilterChain chain) throws IOException, ServletException {
    HttpSession session = request.getSession(false);

    if (session != null && session.getAttribute(UserManager.USER) != null) {
      // the user is logged in, continue with the request
      chain.doFilter(request, response);
    } else if ("partial/ajax".equals(request.getHeader("Faces-Request"))) {
      // an Ajax request of Faces expects an XML answer, also for a redirect
      response.setContentType("text/xml");
      response.setCharacterEncoding("UTF-8");
      response.getWriter().printf(
          "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
              + "<partial-response><redirect url=\"%s\"></redirect></partial-response>",
          request.getContextPath() + LOGIN_PAGE);
    } else {
      response.sendRedirect(request.getContextPath() + LOGIN_PAGE);
    }
  }
}
