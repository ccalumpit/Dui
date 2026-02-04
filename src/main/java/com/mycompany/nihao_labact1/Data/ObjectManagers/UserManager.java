/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.ObjectManagers;
import com.mycompany.nihao_labact1.Data.DAOImp.UserDAOImp;
import com.mycompany.nihao_labact1.Data.DAOs.UserDAO;
import com.mycompany.nihao_labact1.Data.Objects.User;
import com.mycompany.nihao_labact1.Utilities.Loaders.DatabaseLoader;
import java.sql.*;
/**
 *
 * @author User
 */
public class UserManager {

    private static final UserDAO userDAO = new UserDAOImp();
    private static User currentUser;

    // Basic register
    public static boolean register(String username, String password) {
        User user = new User(0, null, 0, null, null, username, password);
        return userDAO.register(user);
    }

    // Full registration
    public static boolean register(String name, int age, String gender, String email, String username, String password) {
        User user = new User(0, name, age, gender, email, username, password);
        return userDAO.register(user);
    }

    // Login logic
    public static int login(String username, String password) {
        int userId = userDAO.login(username, password);
        if (userId != -1) {
            currentUser = userDAO.getUserById(userId);
        } else {
            currentUser = null;
        }
        return userId;
    }
    
    public static boolean updateUser(User user) {
        boolean success = userDAO.updateUser(user);
        if (success && currentUser != null && currentUser.getId() == user.getId()) {
            currentUser = user; // update cached user
        }
        return success;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getUserById(int userId) {
        return userDAO.getUserById(userId);
    }
    
}
