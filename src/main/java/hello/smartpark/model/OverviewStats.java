/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.model;

import java.math.BigDecimal;

/**
 *
 * @author PC
 */
public class OverviewStats {

    private long parkedVehicleCount;
    private long todayEntryCount;
    private long todayExitCount;
    private long parkingCapacity;
    private BigDecimal todayRevenue;
    private double occupancyRate;

    public OverviewStats() {
    }

    public long getParkedVehicleCount() {
        return parkedVehicleCount;
    }

    public void setParkedVehicleCount(long parkedVehicleCount) {
        this.parkedVehicleCount = parkedVehicleCount;
    }

    public long getTodayEntryCount() {
        return todayEntryCount;
    }

    public void setTodayEntryCount(long todayEntryCount) {
        this.todayEntryCount = todayEntryCount;
    }

    public long getTodayExitCount() {
        return todayExitCount;
    }

    public void setTodayExitCount(long todayExitCount) {
        this.todayExitCount = todayExitCount;
    }

    public long getParkingCapacity() {
        return parkingCapacity;
    }

    public void setParkingCapacity(long parkingCapacity) {
        this.parkingCapacity = parkingCapacity;
    }

    public BigDecimal getTodayRevenue() {
        return todayRevenue;
    }

    public void setTodayRevenue(BigDecimal todayRevenue) {
        this.todayRevenue = todayRevenue;
    }

    public double getOccupancyRate() {
        return occupancyRate;
    }

    public void setOccupancyRate(double occupancyRate) {
        this.occupancyRate = occupancyRate;
    }

}
