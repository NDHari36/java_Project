/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.controller;

import hello.smartpark.service.WorkShiftService;
import hello.smartpark.model.WorkShift;
import hello.smartpark.model.ShiftAssignment;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author PC
 */
public class WorkShiftController {

    private final WorkShiftService workShiftService;

    public WorkShiftController(WorkShiftService workShiftService) {
        this.workShiftService = Objects.requireNonNull(
                workShiftService, "WorkShiftService không được null"
        );
    }

    // Lấy danh sách tất cả ca làm việc
    // Chuyển yêu cầu lấy toàn bộ ca làm việc xuống tầng service.
    public List<WorkShift> getAllWorkShifts() throws SQLException {
        return workShiftService.getAllWorkShifts();
    }

    // Chuyển thông tin ca mới và nhân viên được phân công xuống tầng service.
    public boolean createShiftWithAssignments(
            WorkShift ca,
            List<ShiftAssignment> danhSachPhanCong
    ) throws SQLException {
        return workShiftService.createShiftWithAssignments(
                ca, danhSachPhanCong
        );
    }

    // Lấy danh sách ca mà tài khoản đăng nhập được phép xem.

    public List<WorkShift> getWorkShiftsForUser(long userId) throws SQLException {
        return workShiftService.getWorkShiftsForUser(userId);
    }
    // Chuyển yêu cầu bắt đầu ca đã phân công xuống tầng service.
    public boolean openShift(long shiftId, long userId) throws SQLException {
        return workShiftService.openShift(shiftId, userId);
    }

    // Chuyển yêu cầu kết thúc ca đang mở xuống tầng service.
    public boolean endShift(long shiftId, long userId) throws SQLException {
        return workShiftService.endShift(shiftId, userId);
    }
    // Tìm ca đang mở được phân công cho tài khoản.
    public Long getOpenShiftAssignedToUser(long userId) throws SQLException {
    return workShiftService.getOpenShiftAssignedToUser(userId);
}

}
