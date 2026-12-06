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

    // Lấy loại phương tiện
    public List<VehicleType> getActiveVehicleTypes() throws SQLException {
        return parkingEntryService.getActiveVehicleTypes();
    }

    // Tìm xe theo biển số
    public Vehicle findVehicleByLicensePlate(String licensePlate)
            throws SQLException {

        return parkingEntryService.findVehicleByLicensePlate(licensePlate);
    }

    // Lấy vị trí đỗ
    public List<ParkingSlot> getParkingSlots(int vehicleTypeId)
            throws SQLException {

        return parkingEntryService.getParkingSlots(vehicleTypeId);
    }

    public ParkedVehicleInfo findParkedVehicleBySlot(long slotId)
            throws SQLException {
        return parkingEntryService.findParkedVehicleBySlot(slotId);
    }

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
