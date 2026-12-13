/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;

/**
 *
 * @author Ạdjfj
 */
public class SettingsDAO {
    public record ParkingInfo(Integer id, String name, String address,
                              int capacity, Time opening, Time closing) {}


    private static final String COUNT_SLOTS = """
        (SELECT COUNT(*) FROM parking_slots s
         WHERE s.parking_lot_id = parking_lots.parking_lot_id
           AND s.slot_status <> 'DISABLED')
        """;
    
    public ParkingInfo load() throws SQLException {
        String sql = "SELECT parking_lot_id, lot_name, address, opening_time, closing_time, "
                + COUNT_SLOTS + " AS total FROM parking_lots ORDER BY parking_lot_id LIMIT 1";
        try (Connection conn = JDBCConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                return new ParkingInfo(null, "", "", 0,
                        Time.valueOf("06:00:00"), Time.valueOf("22:00:00"));
            }
            return new ParkingInfo(rs.getInt("parking_lot_id"), rs.getString("lot_name"),
                    rs.getString("address"), rs.getInt("total"),
                    rs.getTime("opening_time"), rs.getTime("closing_time"));
        }
    }
    
    public void save(Integer id, String name, String address, Time opening, Time closing)
            throws SQLException {
        String sql = id == null
                ? "INSERT INTO parking_lots (lot_name, address, opening_time, closing_time, "
                    + "capacity, status) VALUES (?, ?, ?, ?, 0, 'OPEN')"
                : "UPDATE parking_lots SET lot_name=?, address=?, opening_time=?, closing_time=?, "
                    + "capacity=" + COUNT_SLOTS + " WHERE parking_lot_id=?";
        try (Connection conn = JDBCConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, address.isBlank() ? null : address);
            ps.setTime(3, opening);
            ps.setTime(4, closing);
            if (id != null) ps.setInt(5, id);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Không cập nhật được bãi xe. Hãy tải lại thông tin.");
            }
        }
    }
}
