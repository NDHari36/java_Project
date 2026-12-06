/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.controller;

import hello.smartpark.model.User;
import hello.smartpark.service.AuthService;
import hello.smartpark.session.UserSession;
import hello.smartpark.view.auth.LoginFrame;
import hello.smartpark.view.MainFrame;
import java.util.Objects;

import java.sql.SQLException;

/**
 *
 * @author PC
 */
public class AuthController {

    private final LoginFrame view;
    private final AuthService authService;

    public AuthController(LoginFrame view, AuthService authService) {
        this.view = Objects.requireNonNull(view, "LoginFrame không được null");
        this.authService = Objects.requireNonNull(authService, "AuthService không được null");
    }

    public void handleLogin() {

        String username = view.getUsername();
        String password = view.getPassword();

        try {
            User user = authService.login(username, password);

            // Lưu phiên đăng nhập
            UserSession.setCurrentUser(user);

            // Truyền User sang MainFrame
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);

            // Đóng cửa sổ đăng nhập
            view.dispose();

        } catch (IllegalArgumentException e) {

            view.thongBao(e.getMessage());
            view.clearMK();

        } catch (SQLException e) {
            view.thongBao(
                    "Không thể xử lý đăng nhập do lỗi cơ sở dữ liệu. "
                    + "Vui lòng kiểm tra lại!"
            );
        }
    }
}
