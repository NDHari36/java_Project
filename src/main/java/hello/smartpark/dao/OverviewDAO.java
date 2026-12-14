/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.dao;

import hello.smartpark.model.OverviewStats;
import hello.smartpark.model.RecentParkingActivity;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author PC
 */
public class OverviewDAO {

    // Lấy số liệu tổng quan trong ngày và sức chứa bãi xe.
    public OverviewStats loadDashboard(LocalDateTime startOfToday, LocalDateTime startOfTomorrow) throws SQLException {
        try (Connection connection = JDBCConnection.getConnection()) {
            return loadSummary(connection, startOfToday, startOfTomorrow);
        }
    }

    // Tìm tối đa năm hoạt động vào hoặc ra bãi theo biển số.
    public List<RecentParkingActivity> findRecentActivities(String licensePlate) throws SQLException {
        String sql = """
        SELECT activity.license_plate,activity.vehicle_type_name, activity.activity_time,activity.activity_type
        FROM (SELECT v.license_plate, COALESCE(vt.type_name, 'Không rõ') AS vehicle_type_name,t.entry_time AS activity_time,
                     'Vào bãi' AS activity_type,t.ticket_id
                     FROM parking_tickets t JOIN vehicles v ON v.vehicle_id = t.vehicle_id
                     LEFT JOIN vehicle_types vt ON vt.vehicle_type_id = t.vehicle_type_id
            WHERE LOCATE(UPPER(TRIM(?)), UPPER(v.license_plate)) > 0
            UNION ALL
            SELECT v.license_plate, COALESCE(vt.type_name, 'Không rõ') AS vehicle_type_name,t.exit_time AS activity_time,
                   'Ra khỏi bãi' AS activity_type, t.ticket_id
            FROM parking_tickets t JOIN vehicles v ON v.vehicle_id = t.vehicle_id
            LEFT JOIN vehicle_types vt  ON vt.vehicle_type_id = t.vehicle_type_id
            WHERE t.status = 'PAID'  AND t.exit_time IS NOT NULL
              AND LOCATE(UPPER(TRIM(?)), UPPER(v.license_plate)) > 0
        ) activity ORDER BY activity.activity_time DESC, activity.ticket_id DESC
        LIMIT 5
        """;

        List<RecentParkingActivity> activities = new ArrayList<>();

        try (Connection connection = JDBCConnection.getConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, licensePlate);
            ps.setString(2, licensePlate);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp timestamp = rs.getTimestamp("activity_time");
                    if (timestamp == null) {
                        continue;
                    }
                    activities.add(new RecentParkingActivity(
                            rs.getString("license_plate"),
                            rs.getString("vehicle_type_name"),
                            timestamp.toLocalDateTime(),
                            rs.getString("activity_type")
                    ));
                }
            }
        }
        return activities;
    }

    // Truy vấn và tổng hợp các chỉ số cần hiển thị trên trang tổng quan.
    private OverviewStats loadSummary( Connection connection,LocalDateTime startOfToday, LocalDateTime startOfTomorrow) throws SQLException {
        String sql = """
        SELECT
            (SELECT COUNT(*) FROM parking_tickets
             WHERE status = 'PARKING') AS parked_vehicle_count,
            (SELECT COUNT(*) FROM parking_tickets
             WHERE entry_time >= ? AND entry_time < ?) AS today_entry_count,
            (SELECT COUNT(*) FROM parking_tickets WHERE status = 'PAID'
               AND exit_time >= ? AND exit_time < ?) AS today_exit_count,
            (SELECT COALESCE(SUM(amount), 0) FROM payments
             WHERE paid_at >= ? AND paid_at < ?) AS today_revenue,
            (SELECT COUNT(*) FROM parking_slots ps
             JOIN parking_lots pl ON pl.parking_lot_id = ps.parking_lot_id
             WHERE pl.status = 'OPEN' AND ps.slot_status = 'ACTIVE') AS parking_capacity
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            Timestamp start = Timestamp.valueOf(startOfToday);
            Timestamp end = Timestamp.valueOf(startOfTomorrow);
            ps.setTimestamp(1, start);
            ps.setTimestamp(2, end);
            ps.setTimestamp(3, start);
            ps.setTimestamp(4, end);
            ps.setTimestamp(5, start);
            ps.setTimestamp(6, end);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Không tải được số liệu tổng quan.");
                }

                OverviewStats stats = new OverviewStats();
                stats.setParkedVehicleCount(
                        rs.getLong("parked_vehicle_count")
                );
                stats.setTodayEntryCount(rs.getLong("today_entry_count"));
                stats.setTodayExitCount(rs.getLong("today_exit_count"));
                stats.setTodayRevenue(rs.getBigDecimal("today_revenue"));
                stats.setParkingCapacity(rs.getLong("parking_capacity"));
                return stats;
            }
        }
    }

}
