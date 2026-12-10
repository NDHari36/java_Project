/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.controller;

import hello.smartpark.service.ParkingEntryService;
import hello.smartpark.model.Vehicle;
import hello.smartpark.model.VehicleType;
import hello.smartpark.model.ParkingSlot;
import hello.smartpark.model.ParkingTicket;
import hello.smartpark.model.ParkedVehicleInfo;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author PC
 */
public class ParkingEntryController {

    private final ParkingEntryService parkingEntryService;

    public ParkingEntryController(ParkingEntryService parkingEntryService) {
        this.parkingEntryService = Objects.requireNonNull(parkingEntryService);
    }

    // Lấy các loại xe đang hoạt động cho màn hình xe vào.
    public List<VehicleType> getActiveVehicleTypes() throws SQLException {
        return parkingEntryService.getActiveVehicleTypes();
    }

    // Tìm xe đã đăng ký theo biển số.
    public Vehicle findVehicleByLicensePlate(String licensePlate)
            throws SQLException {

        return parkingEntryService.findVehicleByLicensePlate(licensePlate);
    }

    // Lấy vị trí bãi hiện tại của xe đang gửi theo biển số.
    public ParkedVehicleInfo findParkedVehicleByLicensePlate(String licensePlate)
            throws SQLException {
        return parkingEntryService.findParkedVehicleByLicensePlate(licensePlate);
    }

    // Lấy vị trí đỗ phù hợp với loại xe được chọn.
    public List<ParkingSlot> getParkingSlots(int vehicleTypeId)
            throws SQLException {

        return parkingEntryService.getParkingSlots(vehicleTypeId);
    }

    // Lấy thông tin xe đang chiếm vị trí đỗ được chọn.
    public ParkedVehicleInfo findParkedVehicleBySlot(long slotId)
            throws SQLException {
        return parkingEntryService.findParkedVehicleBySlot(slotId);
    }

    // Chuyển yêu cầu tạo vé ghi nhận xe vào bãi xuống tầng service.
    public ParkingTicket createVehicleEntry(
            String licensePlate,
            int vehicleTypeId,
            long slotId,
            long userId
    ) throws SQLException {
        return parkingEntryService.createVehicleEntry(
                licensePlate, vehicleTypeId, slotId, userId
        );
    }
}
