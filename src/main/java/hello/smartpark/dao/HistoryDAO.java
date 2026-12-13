/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
/**
 *
 * @author Ạdjfj
 */
public class HistoryDAO {
    public record Activity(LocalDateTime createdAt, String actorName, String description,
                           String actionType, String entityType, String entityId) {}

    public List<Activity> getActivityHistory(Date fromDate, Date toDate) throws SQLException {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate from = fromDate.toInstant().atZone(zone).toLocalDate();
        LocalDate to = toDate.toInstant().atZone(zone).toLocalDate();

        String sql = """
            SELECT created_at, actor_name, description, action_type, entity_type, entity_id
            FROM activity_logs
            WHERE created_at >= ? AND created_at < ?
            ORDER BY created_at DESC, log_id DESC
            """;

        List<Activity> activities = new ArrayList<>();
        try (Connection conn = JDBCConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // Lấy trọn ngày cuối, kể cả 23:59:59, nhưng loại 00:00 của ngày kế tiếp.
            ps.setObject(1, from.atStartOfDay());
            ps.setObject(2, to.plusDays(1).atStartOfDay());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    activities.add(new Activity(
                            rs.getObject("created_at", LocalDateTime.class),
                            rs.getString("actor_name"),
                            rs.getString("description"),
                            rs.getString("action_type"),
                            rs.getString("entity_type"),
                            rs.getString("entity_id")
                    ));
                }
            }
        }
        return activities;
    }
}
