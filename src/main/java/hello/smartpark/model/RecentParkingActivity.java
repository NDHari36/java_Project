/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.model;

import java.time.LocalDateTime;
/**
 *
 * @author PC
 */
public class RecentParkingActivity {

    private String licensePlate;
    private String vehicleTypeName;
    private LocalDateTime activityTime;
    private String activityType;

    public RecentParkingActivity() {
    }

    public RecentParkingActivity( String licensePlate,String vehicleTypeName,LocalDateTime activityTime, String activityType) {
        this.licensePlate = licensePlate;
        this.vehicleTypeName = vehicleTypeName;
        this.activityTime = activityTime;
        this.activityType = activityType;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public String getVehicleTypeName() {
        return vehicleTypeName;
    }

    public void setVehicleTypeName(String vehicleTypeName) {
        this.vehicleTypeName = vehicleTypeName;
    }

    public LocalDateTime getActivityTime() {
        return activityTime;
    }

    public void setActivityTime(LocalDateTime activityTime) {
        this.activityTime = activityTime;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }
}
