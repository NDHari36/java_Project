/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.service;

import hello.smartpark.dao.UserDAO;
import hello.smartpark.model.User;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author PC
 */
public class UserService {

    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = java.util.Objects.requireNonNull(userDAO, "UserDAO không được null");
    }

    public List<User> getEmployeesForAssignment() throws SQLException {
        return userDAO.getEmployeesForAssignment();
    }

}
