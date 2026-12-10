/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.service;
import hello.smartpark.dao.ParkingEntryDAO;
import hello.smartpark.dao.UserDAO;
import hello.smartpark.dao.WorkShiftDAO;
import hello.smartpark.model.ParkedVehicleInfo;
import hello.smartpark.model.User;
import hello.smartpark.model.Vehicle;
import hello.smartpark.model.VehicleType;
import hello.smartpark.model.ParkingSlot;
import hello.smartpark.model.ParkingTicket;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 *
 * @author PC
 */
public class ParkingEntryService {
    
    private final ParkingEntryDAO parkingEntryDAO;
    private final WorkShiftDAO workShiftDAO;
    private final UserDAO userDAO;

    public ParkingEntryService(
            ParkingEntryDAO parkingEntryDAO,
            WorkShiftDAO workShiftDAO,
            UserDAO userDAO
    ) {
        this.parkingEntryDAO = Objects.requireNonNull(parkingEntryDAO);
        this.workShiftDAO = Objects.requireNonNull(workShiftDAO);
        this.userDAO = Objects.requireNonNull(userDAO);
    }

    // Lấy các loại xe đang hoạt động để ghi nhận xe vào bãi.
    public List<VehicleType> getActiveVehicleTypes() throws SQLException {
        return parkingEntryDAO.getActiveVehicleTypes();
    }

    // Tìm xe đã đăng ký theo biển số đã chuẩn hóa.
    public Vehicle findVehicleByLicensePlate(String licensePlate)
            throws SQLException {
        return parkingEntryDAO.findVehicleByLicensePlate(normalizePlate(licensePlate));
    }

    // Tìm thông tin vị trí hiện tại của xe đang gửi theo biển số.
    public ParkedVehicleInfo findParkedVehicleByLicensePlate(String licensePlate)
            throws SQLException {
        return parkingEntryDAO.findParkedVehicleByLicensePlate(
                normalizePlate(licensePlate)
        );
    }

    // Lấy các vị trí đỗ phù hợp với loại xe được chọn.
    public List<ParkingSlot> getParkingSlots(int vehicleTypeId)
            throws SQLException {

        if (vehicleTypeId <= 0) {
            throw new IllegalArgumentException("Loại phương tiện không hợp lệ.");
        }

        return parkingEntryDAO.getParkingSlots(vehicleTypeId);
    }

    // Tìm thông tin xe đang đỗ tại vị trí được chỉ định.
    public ParkedVehicleInfo findParkedVehicleBySlot(long slotId)
            throws SQLException {
        if (slotId <= 0) {
            throw new IllegalArgumentException("Vị trí đỗ xe không hợp lệ.");
        }
        return parkingEntryDAO.findParkedVehicleBySlot(slotId);
    }

    // Kiểm tra nhân viên, ca đang mở và thông tin xe trước khi ghi nhận vào bãi.
    public ParkingTicket createVehicleEntry(
            String licensePlate,
            int vehicleTypeId,
            long slotId,
            long userId
    ) throws SQLException {
        String normalizedPlate = normalizePlate(licensePlate);
        if (vehicleTypeId <= 0 || slotId <= 0 || userId <= 0) {
            throw new IllegalArgumentException(
                    "Thông tin ghi nhận xe không hợp lệ."
            );
        }

        User user = userDAO.findById(userId);
        if (user == null || !"ACTIVE".equals(user.getStatus())) {
            throw new IllegalArgumentException("Tài khoản không hợp lệ hoặc đã bị khóa.");
        }

        if ("ADMIN".equalsIgnoreCase(user.getRoleName())) {
            throw new IllegalArgumentException(
                    "Quản trị viên chỉ được tra cứu và xem thông tin, không được ghi nhận xe vào."
            );
        }

        Long shiftId = workShiftDAO.getOpenShiftAssignedToUser(userId);
        if (shiftId == null) {
            throw new IllegalArgumentException(
                    "Bạn chưa được phân công vào ca đang mở."
            );
        }

        return parkingEntryDAO.createVehicleEntry(
                normalizedPlate,
                vehicleTypeId,
                slotId,
                userId,
                shiftId
        );
    }

    // Loại bỏ khoảng trắng và chuyển biển số thành chữ hoa trước khi xử lý.
    private String normalizePlate(String licensePlate) {
        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập biển số xe.");
        }
        return licensePlate.trim().toUpperCase(Locale.ROOT);
    }
}
