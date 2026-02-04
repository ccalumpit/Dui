/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.DAOImp;

import com.mycompany.nihao_labact1.Data.DAOs.UserDAO;
import com.mycompany.nihao_labact1.Data.Objects.User;
import com.mycompany.nihao_labact1.Utilities.Loaders.DatabaseLoader;
import java.sql.*;

/**
 *
 * @author debij
 */
public class UserDAOImp implements UserDAO {

    @Override
    public boolean register(User user) {
        String checkSql = "SELECT id FROM users WHERE username = ?";
        String insertSql = """
            INSERT INTO users (name, age, gender, email, username, password)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = DatabaseLoader.getConnection()) {
            // check if username already exists
            try (PreparedStatement checkPs = con.prepareStatement(checkSql)) {
                checkPs.setString(1, user.getUsername());
                ResultSet rs = checkPs.executeQuery();
                if (rs.next()) {
                    return false; // username taken
                }
            }

            // insert new user
            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setString(1, user.getName());
                ps.setInt(2, user.getAge());
                ps.setString(3, user.getGender());
                ps.setString(4, user.getEmail());
                ps.setString(5, user.getUsername());
                ps.setString(6, user.getPassword());
                ps.executeUpdate();
                System.out.println("✅ Registered new user: " + user.getUsername());
                return true;
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error registering user: " + e.getMessage());
            return false;
        }
    }

    @Override
    public int login(String username, String password) {
        String sql = "SELECT id FROM users WHERE username = ? AND password = ?";

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int userId = rs.getInt("id");
                System.out.println("✅ Login success for user: " + username);
                return userId;
            } else {
                System.out.println("❌ Invalid credentials for user: " + username);
                return -1;
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error logging in: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }

    @Override
    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("email"),
                        rs.getString("username"),
                        rs.getString("password")
                );
            }

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public boolean updateUser(User user) {
        String sql = """
            UPDATE users
            SET name = ?, age = ?, gender = ?, email = ?, username = ?, password = ?
            WHERE id = ?
        """;

        try (Connection con = DatabaseLoader.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getName());
            ps.setInt(2, user.getAge());
            ps.setString(3, user.getGender());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getUsername());
            ps.setString(6, user.getPassword());
            ps.setInt(7, user.getId());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ User updated: " + user.getUsername());
                return true;
            }

        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("❌ Error updating user: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}
