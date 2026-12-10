/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.service;

import org.mindrot.jbcrypt.BCrypt;
import hello.smartpark.dao.UserDAO;
import hello.smartpark.model.User;

import java.sql.SQLException;

/**
 *
 * @author PC
 */
public class AuthService {

    private final UserDAO userDAO;

    public AuthService(UserDAO userDAO) {
        this.userDAO = java.util.Objects.requireNonNull(userDAO, "UserDAO không được null");
    }

    // Xác thực tài khoản đang hoạt động bằng tên đăng nhập và mật khẩu.
    public User login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Vui lòng nhập tên đăng nhập!"
            );
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Vui lòng nhập mật khẩu!"
            );
        }
        User user = userDAO.findByUsername(username.trim());

        if (user == null) {
            throw new IllegalArgumentException(
                    "Tên đăng nhập hoặc mật khẩu không chính xác!"
            );
        }

        boolean matKhauDung;

        try {
            matKhauDung = BCrypt.checkpw(password, user.getPasswordHash());
        } catch (IllegalArgumentException e) {
            matKhauDung = false;
        }
        if (!matKhauDung) {
            throw new IllegalArgumentException(
                    "Tên đăng nhập hoặc mật khẩu không chính xác!"
            );
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new IllegalArgumentException(
                    "Tài khoản đã bị khóa!"
            );
        }

        return user;
    }
}
