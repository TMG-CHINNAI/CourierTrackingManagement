package com.demo.filter;

import java.io.IOException;
import java.util.Objects;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter(
    urlPatterns = {"/shipments/*", "/logout", "/login", "/register", "/login.jsp", "/register.jsp"})
public class AuthenticationFilter implements Filter {
  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest req = (HttpServletRequest) request;
    HttpServletResponse res = (HttpServletResponse) response;
    req.setCharacterEncoding("UTF-8");
    res.setHeader("Cache-Control", "no-store");
    HttpSession session = req.getSession(false);
    String path = req.getServletPath();
    boolean publicPage =
        path.equals("/login")
            || path.equals("/register")
            || path.equals("/login.jsp")
            || path.equals("/register.jsp");
    if (publicPage && "GET".equals(req.getMethod())) {
      session = req.getSession(true);
      if (session.getAttribute("csrf") == null) {
        session.setAttribute("csrf", java.util.UUID.randomUUID().toString());
      }
    }
    if (!publicPage && (session == null || session.getAttribute("userId") == null)) {
      res.sendRedirect(req.getContextPath() + "/login.jsp");
      return;
    }
    if ("POST".equals(req.getMethod())
        && (session == null
            || session.getAttribute("csrf") == null
            || !Objects.equals(session.getAttribute("csrf"), req.getParameter("csrf")))) {
      res.sendError(HttpServletResponse.SC_FORBIDDEN);
      return;
    }
    chain.doFilter(request, response);
  }
}
