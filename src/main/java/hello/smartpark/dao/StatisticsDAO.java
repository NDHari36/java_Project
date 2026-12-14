/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
/**
 *
 * @author Ạdjfj
 */
public class StatisticsDAO {
    public enum ChartPeriod { DAY, WEEK, MONTH }

    // Mỗi phần tử ứng với một cột doanh thu trên biểu đồ.
    public record RevenuePoint(LocalDate firstDate, BigDecimal amount) {}

    public record Statistics(long entries, long exits, BigDecimal revenue,
                             List<RevenuePoint> points) {}
    
    public Statistics getStatistics(LocalDate from, LocalDate to, ChartPeriod period)
            throws SQLException {
        // Tính cả ngày cuối, không lấy số liệu từ 00:00 ngày kế tiếp.
        LocalDate endExclusive = to.plusDays(1);
        try (Connection conn = JDBCConnection.getConnection()) {
            long entries = countTickets(conn, """
                    SELECT COUNT(*) FROM parking_tickets
                    WHERE entry_time >= ? AND entry_time < ? AND status <> 'CANCELLED'
                    """, from, endExclusive);

            long exits = countTickets(conn, """
                    SELECT COUNT(*) FROM parking_tickets
                    WHERE exit_time >= ? AND exit_time < ? AND status = 'PAID'
                    """, from, endExclusive);

            List<RevenuePoint> points = getRevenueChartData(conn, from, endExclusive, period);

            // Cộng chính các nhóm đã truy vấn để tổng tiền luôn khớp với biểu đồ.
            BigDecimal total = BigDecimal.ZERO;
            for (RevenuePoint point : points) {
                total = total.add(point.amount());
            }
            return new Statistics(entries, exits, total, List.copyOf(points));
        }
    }
    
    private long countTickets(Connection conn, String sql, LocalDate from, LocalDate end)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, from.atStartOfDay());
            ps.setObject(2, end.atStartOfDay());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private LocalDate startOfPeriod(LocalDate date, ChartPeriod period) {
        return switch (period) {
            case DAY -> date;
            case WEEK -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MONTH -> date.withDayOfMonth(1);
        };
    }
    
    private List<RevenuePoint> getRevenueChartData(Connection conn, LocalDate from,
                                                   LocalDate end, ChartPeriod period)
            throws SQLException {
        // Chuẩn bị đủ các kỳ, kể cả kỳ không phát sinh thanh toán.
        Map<LocalDate, BigDecimal> totals = new LinkedHashMap<>();
        LocalDate start = startOfPeriod(from, period);
        while (start.isBefore(end)) {
            totals.put(start, BigDecimal.ZERO);
            start = switch (period) {
                case DAY -> start.plusDays(1);
                case WEEK -> start.plusWeeks(1);
                case MONTH -> start.plusMonths(1);
            };
        }

        // Chỉ cộng các ngày đã chọn, kể cả khi tuần/tháng đầu và cuối không trọn kỳ.
        String sql = """
                SELECT DATE(paid_at) AS paid_day, SUM(amount) AS total
                FROM payments
                WHERE paid_at >= ? AND paid_at < ?
                GROUP BY DATE(paid_at)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, from.atStartOfDay());
            ps.setObject(2, end.atStartOfDay());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate day = rs.getObject("paid_day", LocalDate.class);
                    LocalDate key = startOfPeriod(day, period);
                    totals.merge(key, rs.getBigDecimal("total"), BigDecimal::add);
                }
            }
        }

        List<RevenuePoint> points = new ArrayList<>();
        totals.forEach((date, amount) -> points.add(new RevenuePoint(date, amount)));
        return points;
    }
}
