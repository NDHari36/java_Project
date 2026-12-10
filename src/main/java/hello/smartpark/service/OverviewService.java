/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.service;

import hello.smartpark.dao.OverviewDAO;
import hello.smartpark.model.OverviewStats;
import hello.smartpark.model.RecentParkingActivity;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
/**
 *
 * @author PC
 */
public class OverviewService {

    private final OverviewDAO overviewDAO;

    public OverviewService(OverviewDAO overviewDAO) {
        this.overviewDAO = Objects.requireNonNull(
                overviewDAO, "OverviewDAO không được null"
        );
    }

    // Tải số liệu tổng quan trong ngày và tính tỷ lệ lấp đầy bãi xe.
    public OverviewStats loadDashboard() throws SQLException {
        LocalDate today = LocalDate.now();
        OverviewStats stats = overviewDAO.loadDashboard(
                today.atStartOfDay(),
                today.plusDays(1).atStartOfDay()
        );

        long capacity = stats.getParkingCapacity();
        double occupancyRate = capacity == 0
                ? 0
                : stats.getParkedVehicleCount() * 100.0 / capacity;
        stats.setOccupancyRate(occupancyRate);
        return stats;
    }

    // Tìm các hoạt động gửi xe gần đây, có thể lọc theo biển số.
    public List<RecentParkingActivity> findRecentActivities(String licensePlate)
            throws SQLException {
        String normalizedPlate = licensePlate == null
                ? ""
                : licensePlate.trim().toUpperCase(Locale.ROOT);
        return overviewDAO.findRecentActivities(normalizedPlate);
    }
}
