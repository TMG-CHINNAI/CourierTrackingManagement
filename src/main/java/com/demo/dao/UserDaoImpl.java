package com.demo.dao;

import com.demo.model.User;
import com.demo.util.DBConnection;
import com.demo.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDaoImpl implements UserDao {
  private User mapUser(ResultSet rs) throws SQLException {
    User r = new User();
    r.setId(rs.getInt("id"));
    r.setFullname(rs.getString("name"));
    r.setEmail(rs.getString("email"));
    r.setContact(rs.getString("contact"));
    r.setRole(rs.getString("role"));
    return r;
  }

  @Override
  public boolean register(User r, String passwordHash) throws SQLException {
    String sql = "INSERT INTO users(name,email,contact,password_hash,role) VALUES(?,?,?,?,'USER')";
    try (Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)) {
      ps.setString(1, r.getFullname());
      ps.setString(2, r.getEmail());
      ps.setString(3, r.getContact());
      ps.setString(4, passwordHash);
      return ps.executeUpdate() == 1;
    }
  }

  @Override
  public User login(String email, String password) throws SQLException {
    String sql = "SELECT * FROM users WHERE email=?";
    try (Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)) {
      ps.setString(1, email);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next() && PasswordUtil.verify(password, rs.getString("password_hash"))) {
          return mapUser(rs);
        }
        return null;
      }
    }
  }

  @Override
  public User getUserById(int id) throws SQLException {
    try (Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement("SELECT * FROM users WHERE id=?")) {
      ps.setInt(1, id);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next() ? mapUser(rs) : null;
      }
    }
  }

  @Override
  public List<User> getAllUsers() throws SQLException {
    List<User> users = new ArrayList<>();
    String sql = "SELECT * FROM users WHERE role='USER' ORDER BY id DESC";
    try (Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        users.add(mapUser(rs));
      }
    }
    return users;
  }
}
