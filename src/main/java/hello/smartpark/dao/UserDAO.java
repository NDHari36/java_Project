/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.dao;

import hello.smartpark.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author PC
 */
public class UserDAO {

    // Tìm tài khoản theo tên đăng nhập, bao gồm cả mã băm mật khẩu.
    public User findByUsername(String username) throws SQLException {
        String sql = """
            SELECT u.user_id, u.username, u.password_hash,
                   u.full_name, u.phone, u.role_id, r.role_name, u.status
            FROM users u
            JOIN roles r ON u.role_id = r.role_id
            WHERE u.username = ?
            """;

        try (Connection conn = JDBCConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapUser(rs, true) : null;
            }
        }
    }

    // Tìm tài khoản theo mã người dùng, không tải mã băm mật khẩu.
    public User findById(long userId) throws SQLException {
        String sql = """
            SELECT u.user_id, u.username,
                   u.full_name, u.phone, u.role_id, r.role_name, u.status
            FROM users u
            JOIN roles r ON u.role_id = r.role_id
            WHERE u.user_id = ?
            """;

        try (Connection conn = JDBCConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapUser(rs, false) : null;
            }
        }
    }

    // Lấy danh sách nhân viên đang hoạt động để phân công ca.
    public List<User> getEmployeesForAssignment() throws SQLException {
        List<User> danhSach = new ArrayList<>();

        String sql = """
        SELECT u.user_id, u.username, u.full_name, u.phone,
               u.role_id, r.role_name, u.status
        FROM users u
        JOIN roles r ON r.role_id = u.role_id
        WHERE r.role_name = 'EMPLOYEE'
          AND u.status = 'ACTIVE'
        ORDER BY u.full_name
        """;

        try (Connection conn = JDBCConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSach.add(mapUser(rs, false));
            }
        }
        return danhSach;
    }

    // Chuyển một dòng kết quả truy vấn thành đối tượng người dùng.
    private User mapUser(ResultSet rs, boolean coLayMatKhau) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        if (coLayMatKhau) {
            user.setPasswordHash(rs.getString("password_hash"));
        }
        user.setFullName(rs.getString("full_name"));
        user.setPhone(rs.getString("phone"));
        user.setRoleId(rs.getInt("role_id"));
        user.setRoleName(rs.getString("role_name"));
        user.setStatus(rs.getString("status"));
        return user;
    }
}
