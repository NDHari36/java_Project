/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.controller;

import hello.smartpark.model.ParkingPayment;
import hello.smartpark.service.ParkingPaymentService;
import java.sql.SQLException;
import java.util.Objects;

/**
 *
 * @author PC
 */
public class ParkingPaymentController {

    private final ParkingPaymentService parkingPaymentService;

    public ParkingPaymentController(ParkingPaymentService parkingPaymentService) {
        this.parkingPaymentService = Objects.requireNonNull(
                parkingPaymentService, "ParkingPaymentService không được null"
        );
    }

    public ParkingPayment findActiveTicket(String ticketCode, long userId)
            throws SQLException {
        return parkingPaymentService.findActiveTicket(ticketCode, userId);
    }

    public ParkingPayment payCash(String ticketCode, long userId)
            throws SQLException {
        return parkingPaymentService.payCash(ticketCode, userId);
    }
}
