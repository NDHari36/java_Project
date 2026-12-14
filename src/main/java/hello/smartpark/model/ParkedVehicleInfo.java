package hello.smartpark.model;

import java.time.LocalDateTime;

public class ParkedVehicleInfo {

    private final String licensePlate;
    private final String vehicleTypeName;
    private final LocalDateTime entryTime;
    private final String parkingLotName;
    private final String slotCode;

    public ParkedVehicleInfo( String licensePlate, String vehicleTypeName,LocalDateTime entryTime) {
        this(licensePlate, vehicleTypeName, entryTime, null, null);
    }

    public ParkedVehicleInfo(
            String licensePlate,
            String vehicleTypeName,
            LocalDateTime entryTime,
            String parkingLotName,
            String slotCode
    ) {
        this.licensePlate = licensePlate;
        this.vehicleTypeName = vehicleTypeName;
        this.entryTime = entryTime;
        this.parkingLotName = parkingLotName;
        this.slotCode = slotCode;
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

    public String getParkingLotName() {
        return parkingLotName;
    }

    public String getSlotCode() {
        return slotCode;
    }
}
