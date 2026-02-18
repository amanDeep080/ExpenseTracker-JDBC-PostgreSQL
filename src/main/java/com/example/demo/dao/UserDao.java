package com.example.demo.dao;


import com.example.demo.db.DB;
import com.example.demo.model.User;

import java.sql.*;

public class UserDao {

    public boolean register(String username, String email, String passwordHash) {
        String sql = "INSERT INTO users(username, email, password_hash) VALUES(?,?,?)";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            // Postgres: unique violation SQLSTATE = 23505
            if ("23505".equals(e.getSQLState())) {
                System.out.println("Username/Email already exists.");
                return false;
            }
            System.out.println("DB error: " + e.getMessage());
            return false;
        }
    }

    public User login(String usernameOrEmail, String passwordHash) {
        String sql = """
                SELECT id, username, email
                FROM users
                WHERE (username = ? OR email = ?) AND password_hash = ?
                """;
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usernameOrEmail);
            ps.setString(2, usernameOrEmail);
            ps.setString(3, passwordHash);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("email")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("DB error: " + e.getMessage());
        }
        return null;
    }
}

