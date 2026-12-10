/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.dao;

import hello.smartpark.model.ParkingPayment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

/**
 *
 * @author PC
 */
public class ParkingPaymentDAO {

    // Tìm vé đang gửi và thông tin cần thiết để tính phí, sau khi kiểm tra quyền tra cứu.
    public ParkingPayment findActiveTicket(String ticketCode, long userId)
            throws SQLException {
       String sql = """
        SELECT t.ticket_id, t.ticket_code, v.license_plate, vt.type_name,
               pl.lot_name, ps.slot_code, t.entry_time,
               t.hourly_rate_snapshot, t.rounding_method_snapshot,
               t.min_billable_hours_snapshot, CURRENT_TIMESTAMP AS calculated_exit_time
        FROM parking_tickets t
        LEFT JOIN vehicles v ON v.vehicle_id = t.vehicle_id
        LEFT JOIN vehicle_types vt ON vt.vehicle_type_id = t.vehicle_type_id
        LEFT JOIN parking_lots pl ON pl.parking_lot_id = t.parking_lot_id
        LEFT JOIN parking_slots ps
          ON ps.slot_id = t.slot_id
         AND ps.parking_lot_id = t.parking_lot_id
        WHERE UPPER(TRIM(t.ticket_code)) = ?
          AND t.status = 'PARKING'
        """;
        try (Connection connection = openConnection()) {
            ensureShiftAccess(connection, userId);
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, normalizeTicketCode(ticketCode));
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? mapPayment(rs) : null;
                }
            }
        }
    }

    // Lấy trạng thái của vé theo mã sau khi kiểm tra quyền tra cứu.
    public String findTicketStatus(String ticketCode, long userId)
            throws SQLException {
        String sql = """
            SELECT status
            FROM parking_tickets
            WHERE UPPER(TRIM(ticket_code)) = ?
            """;

        try (Connection connection = openConnection()) {
            ensureShiftAccess(connection, userId);
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, normalizeTicketCode(ticketCode));
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getString("status") : null;
                }
            }
        }
    }

    // Kiểm tra nhân viên có ca OPEN đúng trong khung giờ hiện tại hay không.
    public boolean hasOpenShiftForUser(long userId) throws SQLException {
        try (Connection connection = openConnection()) {
            return findOpenShiftIdForUser(connection, userId) != null;
        }
    }

    // Chuẩn hóa mã vé để tìm kiếm không phân biệt chữ hoa, chữ thường.
    private String normalizeTicketCode(String ticketCode) {
        return ticketCode.trim().toUpperCase(java.util.Locale.ROOT);
    }

    // Cho phép Admin tra cứu; nhân viên chỉ được tra cứu khi có ca OPEN được phân công.
    private void ensureShiftAccess(Connection connection, long userId)
            throws SQLException {
        String sql = """
            SELECT u.user_id
            FROM users u
            JOIN roles r ON r.role_id = u.role_id
            WHERE u.user_id = ?
              AND u.status = 'ACTIVE'
              AND (
                    r.role_name = 'ADMIN'
                    OR EXISTS (
                        SELECT 1
                        FROM shift_assignments sa
                        JOIN work_shifts ws ON ws.shift_id = sa.shift_id
                        WHERE sa.user_id = u.user_id
                          AND ws.status = 'OPEN'
                    )
              )
            """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "Nhân viên chỉ được tra cứu vé trong ca làm việc đang mở được phân công."
                    );
                }
            }
        }
    }

    // Ghi nhận thanh toán tiền mặt và cập nhật vé trong cùng giao dịch.
    public ParkingPayment processCashPayment(
            ParkingPayment payment,
            long userId
    ) throws SQLException {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try {
                Long shiftId = findOpenShiftIdForUser(connection, userId);
                if (shiftId == null) {
                    throw new SQLException(
                            "Chỉ nhân viên được phân công vào ca OPEN trong đúng thời gian mới được thanh toán."
                    );
                }
                if (!lockActiveTicket(connection, payment.getTicketId())) {
                    throw new SQLException("Vé không tồn tại hoặc xe đã được thanh toán.");
                }

                payment.setShiftId(shiftId);
                payment.setReceivedBy(userId);
                insertPayment(connection, payment);
                updateTicketExit(connection, payment, shiftId, userId);
                connection.commit();
                return payment;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // Mở kết nối cơ sở dữ liệu và báo lỗi nếu không lấy được kết nối.
    private Connection openConnection() throws SQLException {
        Connection connection = JDBCConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Không thể kết nối database.");
        }
        return connection;
    }

    // Tìm ca OPEN được phân công và đang trong khung giờ hiện tại.
    private Long findOpenShiftIdForUser(Connection connection, long userId)
            throws SQLException {
        String sql = """
            SELECT ws.shift_id
            FROM work_shifts ws
            JOIN users u ON u.user_id = ?
            JOIN roles r ON r.role_id = u.role_id
            LEFT JOIN shift_assignments sa
              ON sa.shift_id = ws.shift_id
             AND sa.user_id = u.user_id
            WHERE ws.status = 'OPEN'
              AND ws.start_at <= CURRENT_TIMESTAMP
              AND CURRENT_TIMESTAMP < ws.end_at
              AND u.status = 'ACTIVE'
              AND r.role_name = 'EMPLOYEE'
              AND sa.user_id IS NOT NULL
            ORDER BY ws.opened_at DESC
            LIMIT 1
            FOR UPDATE
            """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("shift_id");
                }
            }
        }
        return null;
    }

    // Khóa vé đang gửi để tránh hai giao dịch cùng xử lý một vé.
    private boolean lockActiveTicket(Connection connection, long ticketId)
            throws SQLException {
        String sql = """
            SELECT ticket_id
            FROM parking_tickets
            WHERE ticket_id = ?
              AND status = 'PARKING'
            FOR UPDATE
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, ticketId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Chuyển dữ liệu một dòng truy vấn thành thông tin thanh toán.
    private ParkingPayment mapPayment(ResultSet rs) throws SQLException {
        ParkingPayment payment = new ParkingPayment();
        payment.setTicketId(rs.getLong("ticket_id"));
        payment.setTicketCode(rs.getString("ticket_code"));
        payment.setLicensePlate(rs.getString("license_plate"));
        payment.setVehicleTypeName(rs.getString("type_name"));
        payment.setLotName(rs.getString("lot_name"));
        payment.setSlotCode(rs.getString("slot_code"));
        payment.setEntryTime(rs.getTimestamp("entry_time").toLocalDateTime());
        payment.setHourlyRate(rs.getBigDecimal("hourly_rate_snapshot"));
        payment.setRoundingMethod(rs.getString("rounding_method_snapshot"));
        payment.setMinBillableHours(rs.getInt("min_billable_hours_snapshot"));

        Timestamp thoiGianRaDaTinh = rs.getTimestamp("calculated_exit_time");
        if (thoiGianRaDaTinh == null) {
            throw new SQLException("Không xác định được thời gian tính phí.");
        }
        payment.setExitTime(thoiGianRaDaTinh.toLocalDateTime());
        payment.setLostTicketFee(java.math.BigDecimal.ZERO);
        return payment;
    }

    // Thêm bản ghi thanh toán và gán mã thanh toán vừa tạo.
    private void insertPayment(Connection connection, ParkingPayment payment)
            throws SQLException {
        String sql = """
            INSERT INTO payments (
                ticket_id, shift_id, parking_fee, lost_ticket_fee, amount,
                payment_method, paid_at, received_by, reference_code, note
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, payment.getTicketId());
            ps.setLong(2, payment.getShiftId());
            ps.setBigDecimal(3, payment.getParkingFee());
            ps.setBigDecimal(4, payment.getLostTicketFee());
            ps.setBigDecimal(5, payment.getAmount());
            ps.setString(6, payment.getPaymentMethod());
            ps.setTimestamp(7, Timestamp.valueOf(payment.getPaidAt()));
            ps.setLong(8, payment.getReceivedBy());
            ps.setString(9, payment.getReferenceCode());
            ps.setString(10, payment.getNote());

            if (ps.executeUpdate() != 1) {
                throw new SQLException("Không thể lưu thông tin thanh toán.");
            }
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    payment.setPaymentId(generatedKeys.getLong(1));
                } else {
                    throw new SQLException("Không lấy được mã thanh toán vừa tạo.");
                }
            }
        }
    }

    // Cập nhật vé thành đã thanh toán cùng thời gian và người xử lý.
    private void updateTicketExit(
            Connection connection,
            ParkingPayment payment,
            long shiftId,
            long userId
    ) throws SQLException {
        String sql = """
            UPDATE parking_tickets
            SET exit_time = ?, status = 'PAID', exit_shift_id = ?, exit_by = ?
            WHERE ticket_id = ? AND status = 'PARKING'
            """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(payment.getExitTime()));
            ps.setLong(2, shiftId);
            ps.setLong(3, userId);
            ps.setLong(4, payment.getTicketId());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Vé đã được xử lý bởi một giao dịch khác.");
            }
        }
    }
}
