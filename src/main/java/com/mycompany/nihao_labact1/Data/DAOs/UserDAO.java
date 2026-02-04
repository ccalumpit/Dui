/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.nihao_labact1.Data.DAOs;

import com.mycompany.nihao_labact1.Data.Objects.User;

/**
 *
 * @author debij
 */
public interface UserDAO {

    boolean register(User user);

    int login(String username, String password);

    User getUserById(int id);
    
    boolean updateUser(User user);
    
}
