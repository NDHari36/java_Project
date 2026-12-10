package hello.smartpark.dao;

import hello.smartpark.model.MatVe;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.Duration;
import java.time.LocalDateTime;

public class MatVeDAO {

    // Tìm vé đang gửi (status = 'PARKING') theo biển số xe
    public MatVe findParkingTicketByPlate(String plate) throws SQLException {
        String cleanPlate = plate.trim().replaceAll("[\\s.-]", "").toUpperCase();
        String sql = "SELECT t.ticket_id, t.ticket_code, t.entry_time, " +
                     "v.license_plate, s.slot_code, " +
                     "COALESCE(r.hourly_rate, 0) AS hourly_rate, " +
                     "COALESCE(r.lost_ticket_fee, 0) AS lost_ticket_fee, " +
                     "COALESCE(r.rounding_method, 'ROUND_UP') AS rounding_method, " +
                     "COALESCE(r.min_billable_hours, 1) AS min_billable_hours " +
                     "FROM parking_tickets t " +
                     "JOIN vehicles v ON t.vehicle_id = v.vehicle_id " +
                     "LEFT JOIN parking_slots s ON t.slot_id = s.slot_id " +
                     "LEFT JOIN parking_rates r ON v.vehicle_type_id = r.vehicle_type_id AND r.is_active = 1 " +
                     "WHERE t.status = 'PARKING' " +
                     "AND REPLACE(REPLACE(REPLACE(UPPER(v.license_plate), '-', ''), '.', ''), ' ', '') = ? " +
                     "ORDER BY t.entry_time DESC LIMIT 1";

        try (Connection conn = JDBCConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cleanPlate);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    MatVe info = new MatVe();
                    info.setTicketId(rs.getLong("ticket_id"));
                    info.setTicketCode(rs.getString("ticket_code"));
                    info.setEntryTime(rs.getTimestamp("entry_time"));
                    info.setLicensePlate(rs.getString("license_plate"));
                    info.setSlotCode(rs.getString("slot_code"));
                    info.setHourlyRate(rs.getBigDecimal("hourly_rate"));
                    info.setLostTicketFee(rs.getBigDecimal("lost_ticket_fee"));
                    info.setRoundingMethod(rs.getString("rounding_method"));
                    info.setMinBillableHours(rs.getInt("min_billable_hours"));
                    return info;
                }
            }
        }
        return null;
    }

    // Tính tiền gửi xe dựa theo bảng giá (làm tròn lên hoặc tính theo phút)
    public BigDecimal calculateParkingFee(MatVe info) {
        if (info.getEntryTime() == null || info.getHourlyRate() == null) {
            return BigDecimal.ZERO;
        }
        LocalDateTime entry = info.getEntryTime().toLocalDateTime();
        LocalDateTime now = LocalDateTime.now();
        long minutes = Math.max(1, Duration.between(entry, now).toMinutes());

        BigDecimal minHours = BigDecimal.valueOf(Math.max(1, info.getMinBillableHours()));
        BigDecimal billableHours;

        if ("PROPORTIONAL".equalsIgnoreCase(info.getRoundingMethod())) {
            BigDecimal actualHours = BigDecimal.valueOf(minutes)
                    .divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP);
            billableHours = actualHours.max(minHours);
        } else {
            long ceilHours = (long) Math.ceil(minutes / 60.0);
            billableHours = BigDecimal.valueOf(Math.max(ceilHours, info.getMinBillableHours()));
        }

        return info.getHourlyRate()
                .multiply(billableHours)
                .setScale(0, RoundingMode.HALF_UP);
    }

    // Xác nhận xử lý mất vé trong transaction:
    // 1. Cập nhật parking_tickets (status = 'PAID', exit_time, exit_shift_id, exit_by)
    // 2. Ghi nhận vào lost_ticket_cases (case_status = 'RESOLVED')
    // 3. Ghi nhận thanh toán vào payments (parking_fee, lost_ticket_fee, amount)
    public void confirmLostTicket(long ticketId, BigDecimal totalFee) throws SQLException {
        int staffId = 1;
        if (hello.smartpark.session.UserSession.getCurrentUser() != null) {
            staffId = hello.smartpark.session.UserSession.getCurrentUser().getUserId();
        }

        try (Connection conn = JDBCConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Lấy entry_shift_id và lost_ticket_fee hiện tại của vé
                long entryShiftId = 1;
                BigDecimal lostFee = BigDecimal.ZERO;
                String infoSql = "SELECT t.entry_shift_id, COALESCE(r.lost_ticket_fee, 0) AS lost_ticket_fee " +
                                 "FROM parking_tickets t " +
                                 "JOIN vehicles v ON t.vehicle_id = v.vehicle_id " +
                                 "LEFT JOIN parking_rates r ON v.vehicle_type_id = r.vehicle_type_id AND r.is_active = 1 " +
                                 "WHERE t.ticket_id = ? AND t.status = 'PARKING'";
                try (PreparedStatement ps = conn.prepareStatement(infoSql)) {
                    ps.setLong(1, ticketId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Vé này đã được xử lý trước đó hoặc không còn ở trạng thái đang gửi!");
                        }
                        entryShiftId = rs.getLong("entry_shift_id");
                        lostFee = rs.getBigDecimal("lost_ticket_fee");
                    }
                }

                // Lấy ca làm việc đang mở (nếu không có thì dùng entry_shift_id)
                long shiftId = entryShiftId;
                String shiftSql = "SELECT shift_id FROM work_shifts WHERE status = 'OPEN' ORDER BY opened_at DESC LIMIT 1";
                try (PreparedStatement ps = conn.prepareStatement(shiftSql);
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        shiftId = rs.getLong("shift_id");
                    }
                }

                // 1. Cập nhật parking_tickets -> PAID
                String updateTicketSql = "UPDATE parking_tickets " +
                                         "SET exit_time = NOW(), status = 'PAID', exit_shift_id = ?, exit_by = ? " +
                                         "WHERE ticket_id = ? AND status = 'PARKING'";
                try (PreparedStatement ps = conn.prepareStatement(updateTicketSql)) {
                    ps.setLong(1, shiftId);
                    ps.setInt(2, staffId);
                    ps.setLong(3, ticketId);
                    int rows = ps.executeUpdate();
                    if (rows == 0) {
                        throw new SQLException("Vé này đã được xử lý trước đó hoặc không còn ở trạng thái đang gửi!");
                    }
                }

                // 2. Ghi nhận vào lost_ticket_cases
                String insertCaseSql = "INSERT INTO lost_ticket_cases " +
                                       "(ticket_id, reported_at, reported_by, verification_method, verified_by, verified_at, surcharge_amount, case_status, note, resolved_at) " +
                                       "VALUES (?, NOW(), ?, 'LICENSE_PLATE', ?, NOW(), ?, 'RESOLVED', 'Xử lý mất vé tại quầy', NOW())";
                try (PreparedStatement ps = conn.prepareStatement(insertCaseSql)) {
                    ps.setLong(1, ticketId);
                    ps.setInt(2, staffId);
                    ps.setInt(3, staffId);
                    ps.setBigDecimal(4, lostFee);
                    ps.executeUpdate();
                }

                // 3. Ghi nhận thanh toán vào payments
                BigDecimal safeTotal = totalFee != null ? totalFee : BigDecimal.ZERO;
                BigDecimal parkingFee = safeTotal.subtract(lostFee).max(BigDecimal.ZERO);
                String insertPaymentSql = "INSERT INTO payments " +
                                          "(ticket_id, shift_id, parking_fee, lost_ticket_fee, amount, payment_method, paid_at, received_by, note) " +
                                          "VALUES (?, ?, ?, ?, ?, 'CASH', NOW(), ?, 'Thanh toán xử lý mất vé')";
                try (PreparedStatement ps = conn.prepareStatement(insertPaymentSql)) {
                    ps.setLong(1, ticketId);
                    ps.setLong(2, shiftId);
                    ps.setBigDecimal(3, parkingFee);
                    ps.setBigDecimal(4, lostFee);
                    ps.setBigDecimal(5, safeTotal);
                    ps.setInt(6, staffId);
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }
}