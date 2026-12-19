package com.demo.controller;

import com.demo.exceptions.CourierException;
import com.demo.model.User;
import com.demo.service.UserService;
import com.demo.service.UserServiceImpl;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
  private static final long serialVersionUID = 1L;
  private final UserService service = new UserServiceImpl();

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    request.setCharacterEncoding("UTF-8");
    User user = new User();
    user.setFullname(request.getParameter("fullname"));
    user.setEmail(request.getParameter("email"));
    user.setContact(request.getParameter("contact"));
    try {
      service.register(user, request.getParameter("password"));
      response.sendRedirect(request.getContextPath() + "/login.jsp?registered=1");
    } catch (CourierException e) {
      if (e.getCause() != null) {
        log("Registration failed", e);
      }
      request.setAttribute("error", e.getMessage());
      request.getRequestDispatcher("/register.jsp").forward(request, response);
    }
  }
}
