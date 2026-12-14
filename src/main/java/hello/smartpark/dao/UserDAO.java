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
    
    private static final String USER_INFO = """
            SELECT u.user_id, u.username, u.full_name, u.phone,
                   u.role_id, r.role_name, u.status
            FROM users u JOIN roles r ON u.role_id = r.role_id
            """;

    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = USER_INFO + " ORDER BY u.user_id";
        try (Connection conn = JDBCConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapUser(rs, false));
            }
        }
        return users;
    }
    
    public User getUserInfo(String username) throws SQLException {
        String sql = USER_INFO + " WHERE u.username = ?";
        try (Connection conn = JDBCConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapUser(rs, false) : null;
            }
        }
    }
    
    // Tra theo mã vai trò để không phụ thuộc vào thứ tự role_id trong database.
    private int getRoleId(Connection conn, String roleName) throws SQLException {
        String sql = "SELECT role_id FROM roles WHERE role_name = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roleName);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Không tìm thấy vai trò " + roleName);
                return rs.getInt("role_id");
            }
        }
    }

    public void addUser(String username, String passwordHash, String fullName,
                        String phone, String roleName) throws SQLException {
        String sql = """
                INSERT INTO users (username, password_hash, full_name, phone, role_id, status)
                VALUES (?, ?, ?, ?, ?, 'ACTIVE')
                """;
        try (Connection conn = JDBCConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, fullName);
            ps.setString(4, phone);
            ps.setInt(5, getRoleId(conn, roleName));
            ps.executeUpdate();
        }
    }
    
    // Form sửa chỉ được thay đổi họ tên, vai trò và trạng thái.
    public boolean updateUser(int userId, String fullName, String roleName,
                              String status) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, role_id = ?, status = ? WHERE user_id = ?";
        try (Connection conn = JDBCConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setInt(2, getRoleId(conn, roleName));
            ps.setString(3, status);
            ps.setInt(4, userId);
            return ps.executeUpdate() == 1;
        }
    }
    
    
}
