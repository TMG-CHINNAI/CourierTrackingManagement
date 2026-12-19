package com.demo.service;

import com.demo.dao.UserDao;
import com.demo.dao.UserDaoImpl;
import com.demo.exceptions.CourierException;
import com.demo.exceptions.DuplicateEmailException;
import com.demo.exceptions.InvalidCredentialsException;
import com.demo.model.User;
import com.demo.util.PasswordUtil;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class UserServiceImpl implements UserService {
  private final UserDao dao = new UserDaoImpl();

  @Override
  public void register(User r, String password) throws CourierException {
    r.setFullname(required(r.getFullname(), 100, "Full name"));
    r.setEmail(required(r.getEmail(), 120, "Email").toLowerCase(Locale.ROOT));
    r.setContact(required(r.getContact(), 20, "Contact"));
    if (!r.getEmail().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
      throw new CourierException("Enter a valid email address.");
    }
    if (!r.getContact().matches("[0-9]{10}")) {
      throw new CourierException("Enter a 10-digit contact number.");
    }
    if (password == null || password.length() < 8 || password.length() > 128) {
      throw new CourierException("Password must contain 8 to 128 characters.");
    }
    try {
      if (!dao.register(r, PasswordUtil.hash(password))) {
        throw new CourierException("Registration failed.");
      }
    } catch (SQLException e) {
      if (e.getErrorCode() == 1062 || "23505".equals(e.getSQLState())) {
        throw new DuplicateEmailException("Email is already registered.");
      }
      throw new CourierException("Registration failed. Check the database connection.", e);
    }
  }

  @Override
  public User login(String email, String password) throws CourierException {
    if (email == null
        || email.isBlank()
        || email.length() > 120
        || password == null
        || password.isEmpty()
        || password.length() > 128) {
      throw new InvalidCredentialsException("Invalid email or password.");
    }
    try {
      User user = dao.login(email.trim().toLowerCase(Locale.ROOT), password);
      if (user == null) {
        throw new InvalidCredentialsException("Invalid email or password.");
      }
      return user;
    } catch (SQLException e) {
      throw new CourierException("Login failed. Check the database connection.", e);
    }
  }

  @Override
  public User getUserById(int id) throws CourierException {
    try {
      User user = dao.getUserById(id);
      if (user == null) {
        throw new CourierException("Account not found.");
      }
      return user;
    } catch (SQLException e) {
      throw new CourierException("Unable to load account.", e);
    }
  }

  @Override
  public List<User> getAllUsers() throws CourierException {
    try {
      return dao.getAllUsers();
    } catch (SQLException e) {
      throw new CourierException("Unable to load users.", e);
    }
  }

  private String required(String value, int max, String label) throws CourierException {
    if (value == null || value.isBlank() || value.trim().length() > max) {
      throw new CourierException(
          label + " is required and must not exceed " + max + " characters.");
    }
    return value.trim();
  }
}
