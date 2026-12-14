/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.service;

import hello.smartpark.dao.ParkingPaymentDAO;
import hello.smartpark.model.ParkingPayment;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
/**
 *
 * @author PC
 */
public class ParkingPaymentService {

    private final ParkingPaymentDAO parkingPaymentDAO;

    public ParkingPaymentService(ParkingPaymentDAO parkingPaymentDAO) {
        this.parkingPaymentDAO = Objects.requireNonNull(
                parkingPaymentDAO, "ParkingPaymentDAO không được null"
        );
    }

    // Tìm vé đang gửi và tính phí hiện tại để hiển thị.
    public ParkingPayment findActiveTicket(String ticketCode, long userId)
            throws SQLException {
        if (ticketCode == null || ticketCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mã vé.");
        }
        if (userId <= 0) {
            throw new IllegalArgumentException("Tài khoản đăng nhập không hợp lệ.");
        }

        String normalizedTicketCode = ticketCode.trim().toUpperCase(java.util.Locale.ROOT);
        ParkingPayment payment = parkingPaymentDAO.findActiveTicket(
                normalizedTicketCode, userId
        );
        if (payment != null) {
            calculateParkingFee(payment);
            return payment;
        }

        String status = parkingPaymentDAO.findTicketStatus(normalizedTicketCode, userId);
        if ("PAID".equals(status)) {
            throw new SQLException("Vé này đã được thanh toán.");
        }
        if ("CANCELLED".equals(status)) {
            throw new SQLException("Vé này đã bị hủy.");
        }
        return null;
    }

    // Kiểm tra tài khoản có ca đang mở đúng theo khung giờ hiện tại.
    public boolean hasOpenShiftForUser(long userId) throws SQLException {
        if (userId <= 0) {
            throw new IllegalArgumentException("Tài khoản đăng nhập không hợp lệ.");
        }
        return parkingPaymentDAO.hasOpenShiftForUser(userId);
    }

    // Tính phí và ghi nhận thanh toán tiền mặt cho vé đang gửi.
    public ParkingPayment payCash(String ticketCode, long userId)
            throws SQLException {
        if (ticketCode == null || ticketCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mã vé.");
        }
        if (userId <= 0) {
            throw new IllegalArgumentException("Tài khoản đăng nhập không hợp lệ.");
        }
        ParkingPayment payment = parkingPaymentDAO.findActiveTicket(
                ticketCode.trim().toUpperCase(java.util.Locale.ROOT),
                userId
        );
        if (payment == null) {
            throw new SQLException("Vé không tồn tại hoặc xe đã được thanh toán.");
        }

        calculateParkingFee(payment);
        payment.setPaymentMethod("CASH");
        payment.setPaidAt(payment.getExitTime());
        return parkingPaymentDAO.processCashPayment(payment, userId);
    }

    // Tính thời gian tính phí và số tiền theo quy tắc giá đã lưu trên vé.
    private void calculateParkingFee(ParkingPayment payment) {
        LocalDateTime entryTime = payment.getEntryTime();
        LocalDateTime exitTime = payment.getExitTime();
        BigDecimal hourlyRate = payment.getHourlyRate();
        int minBillableHours = payment.getMinBillableHours();

        if (entryTime == null || exitTime == null) {
            throw new IllegalStateException("Thiếu thời gian vào hoặc thời gian ra.");
        }
        if (hourlyRate == null || minBillableHours < 1) {
            throw new IllegalStateException("Thông tin đơn giá của vé không hợp lệ.");
        }

        long parkingSeconds = Duration.between(entryTime, exitTime).getSeconds();
        if (parkingSeconds < 0) {
            throw new IllegalStateException("Thời gian vào vé lớn hơn thời gian hiện tại.");
        }

        BigDecimal billableHours;
        if ("ROUND_UP".equals(payment.getRoundingMethod())) {
            billableHours = BigDecimal.valueOf(parkingSeconds)
                    .divide(BigDecimal.valueOf(3600), 0, RoundingMode.CEILING);
        } else if ("PROPORTIONAL".equals(payment.getRoundingMethod())) {
            billableHours = BigDecimal.valueOf(parkingSeconds)
                    .divide(BigDecimal.valueOf(3600), 8, RoundingMode.HALF_UP);
        } else {
            throw new IllegalStateException("Phương thức làm tròn phí không hợp lệ.");
        }

        billableHours = billableHours.max(BigDecimal.valueOf(minBillableHours));
        BigDecimal lostTicketFee = payment.getLostTicketFee() == null
                ? BigDecimal.ZERO
                : payment.getLostTicketFee();
        BigDecimal parkingFee = hourlyRate.multiply(billableHours)
                .setScale(2, RoundingMode.HALF_UP);

        payment.setParkingSeconds(parkingSeconds);
        payment.setBillableHours(billableHours);
        payment.setParkingFee(parkingFee);
        payment.setLostTicketFee(lostTicketFee);
        payment.setAmount(parkingFee.add(lostTicketFee)
                .setScale(2, RoundingMode.HALF_UP));
    }
}
