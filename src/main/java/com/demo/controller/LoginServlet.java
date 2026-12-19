package com.demo.controller;

import com.demo.exceptions.CourierException;
import com.demo.model.User;
import com.demo.service.UserService;
import com.demo.service.UserServiceImpl;
import java.io.IOException;
import java.util.UUID;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
  private static final long serialVersionUID = 1L;
  private final UserService service = new UserServiceImpl();

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    request.setCharacterEncoding("UTF-8");
    try {
      User user = service.login(request.getParameter("email"), request.getParameter("password"));
      HttpSession old = request.getSession(false);
      if (old != null) {
        old.invalidate();
      }
      HttpSession session = request.getSession(true);
      session.setAttribute("userId", user.getId());
      session.setAttribute("fullname", user.getFullname());
      session.setAttribute("email", user.getEmail());
      session.setAttribute("role", user.getRole());
      session.setAttribute("csrf", UUID.randomUUID().toString());
      session.setMaxInactiveInterval(20 * 60);
      response.sendRedirect(request.getContextPath() + "/shipments/dashboard");
    } catch (CourierException e) {
      if (e.getCause() != null) {
        log("Login failed", e);
      }
      request.setAttribute("error", e.getMessage());
      request.getRequestDispatcher("/login.jsp").forward(request, response);
    }
  }
}
