package com.demo.dao;

import com.demo.model.User;
import java.sql.SQLException;
import java.util.List;

public interface UserDao {
  boolean register(User user, String passwordHash) throws SQLException;

  User login(String email, String password) throws SQLException;

  User getUserById(int id) throws SQLException;

  List<User> getAllUsers() throws SQLException;
}
