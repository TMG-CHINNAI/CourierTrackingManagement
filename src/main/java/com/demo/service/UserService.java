package com.demo.service;

import com.demo.exceptions.CourierException;
import com.demo.model.User;
import java.util.List;

public interface UserService {
  void register(User user, String password) throws CourierException;

  User login(String email, String password) throws CourierException;

  User getUserById(int id) throws CourierException;

  List<User> getAllUsers() throws CourierException;
}
