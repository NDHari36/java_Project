package hello.smartpark.model;

import java.time.LocalDateTime;

public class ParkedVehicleInfo {

    private final String licensePlate;
    private final String vehicleTypeName;
    private final LocalDateTime entryTime;

    public ParkedVehicleInfo( String licensePlate, String vehicleTypeName,LocalDateTime entryTime) {
        this.licensePlate = licensePlate;
        this.vehicleTypeName = vehicleTypeName;
        this.entryTime = entryTime;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getVehicleTypeName() {
        return vehicleTypeName;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }
}
