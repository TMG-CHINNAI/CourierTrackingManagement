package com.demo.bootstrap;

import com.demo.util.DBConnection;
import com.demo.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminBootstrap {

  private static final String NAME = "Courier Admin";
  private static final String EMAIL = "admin@portal.com";
  private static final String PASSWORD = "Admin@123";
  private static final String CONTACT = "9999999999";

  public static void main(String[] args) {
    String checkSql = "SELECT role, password_hash FROM users WHERE email = ?";

    String insertSql =
        "INSERT INTO users "
            + "(name, email, contact, password_hash, role) "
            + "VALUES (?, ?, ?, ?, ?)";

    try (Connection con = DBConnection.getConnection()) {

      // Do not create duplicate admin records or overwrite existing accounts.
      try (PreparedStatement check = con.prepareStatement(checkSql)) {
        check.setString(1, EMAIL);

        try (ResultSet rs = check.executeQuery()) {
          if (rs.next()) {
            if ("ADMIN".equals(rs.getString("role"))
                && PasswordUtil.verify(PASSWORD, rs.getString("password_hash"))) {
              System.out.println("Admin account already exists.");
              printCredentials();
            } else {
              System.out.println("An account with this email already exists.");
              System.out.println(
                  "No account was changed. Use its existing credentials or choose"
                      + " a different administrator email in AdminBootstrap.");
            }
            return;
          }
        }
      }

      // Store a secure password hash, not the plain-text password.
      try (PreparedStatement ps = con.prepareStatement(insertSql)) {
        ps.setString(1, NAME);
        ps.setString(2, EMAIL);
        ps.setString(3, CONTACT);
        ps.setString(4, PasswordUtil.hash(PASSWORD));
        ps.setString(5, "ADMIN");

        int rows = ps.executeUpdate();

        if (rows == 1) {
          System.out.println("Admin account created successfully!");
          printCredentials();
        } else {
          System.out.println("Admin account was not created.");
        }
      }

    } catch (SQLException e) {
      System.err.println("Admin account creation failed: " + e.getMessage());
      System.err.println("Check the database tables and DBConnection settings.");
    }
  }

  private static void printCredentials() {
    System.out.println("Email: " + EMAIL);
    System.out.println("Password: " + PASSWORD);
    System.out.println("Role: ADMIN");
  }
}
