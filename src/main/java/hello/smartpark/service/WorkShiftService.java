/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hello.smartpark.service;

import hello.smartpark.dao.WorkShiftDAO;
import hello.smartpark.dao.UserDAO;
import hello.smartpark.model.WorkShift;
import hello.smartpark.model.ShiftAssignment;
import hello.smartpark.model.User;
import java.sql.SQLException;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.Objects;

/**
 *
 * @author PC
 */
public class WorkShiftService {

    private final WorkShiftDAO workShiftDAO;
    private final UserDAO userDAO;

    public WorkShiftService(WorkShiftDAO workShiftDAO, UserDAO userDAO) {
        this.workShiftDAO = Objects.requireNonNull(
                workShiftDAO, "WorkShiftDAO không được null"
        );
        this.userDAO = Objects.requireNonNull(
                userDAO, "UserDAO không được null"
        );
    }

    // Lấy toàn bộ ca làm việc từ tầng truy cập dữ liệu.
    public List<WorkShift> getAllWorkShifts() throws SQLException {
        return workShiftDAO.getAllWorkShifts();
    }

    // Kiểm tra ca mới và danh sách nhân viên được phân công trước khi lưu.
    public boolean createShiftWithAssignments(
            WorkShift ca,
            List<ShiftAssignment> danhSachPhanCong
    ) throws SQLException {
        if (ca == null) {
            throw new IllegalArgumentException(
                    "Thông tin ca làm việc không hợp lệ."
            );
        }
        if (ca.getShiftName() == null
                || ca.getShiftName().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Tên ca làm việc không được để trống."
            );
        }
        if (ca.getStartAt() == null || ca.getEndAt() == null) {
            throw new IllegalArgumentException(
                    "Thời gian bắt đầu và kết thúc không được để trống."
            );
        }
        if (!ca.getStartAt().isBefore(ca.getEndAt())) {
            throw new IllegalArgumentException(
                    "Thời gian kết thúc phải sau thời gian bắt đầu."
            );
        }
        if (danhSachPhanCong == null
                || danhSachPhanCong.isEmpty()) {
            throw new IllegalArgumentException(
                    "Ca làm việc phải có ít nhất một nhân viên."
            );
        }
        Set<Long> assignedUserIds = new HashSet<>();
        for (ShiftAssignment assignment : danhSachPhanCong) {
            if (assignment == null || assignment.getUserId() <= 0) {
                throw new IllegalArgumentException(
                        "Thông tin nhân viên được phân công không hợp lệ."
                );
            }
            if (!assignedUserIds.add((long) assignment.getUserId())) {
                throw new IllegalArgumentException(
                        "Không thể phân công trùng một nhân viên trong cùng ca."
                );
            }
            User employee = userDAO.findById(assignment.getUserId());
            if (employee == null
                    || !"ACTIVE".equals(employee.getStatus())
                    || !"EMPLOYEE".equalsIgnoreCase(employee.getRoleName())) {
                throw new IllegalArgumentException(
                        "Chỉ có thể phân công nhân viên đang hoạt động."
                );
            }
        }
        ca.setShiftName(ca.getShiftName().trim());
        if (ca.getNote() != null) {
            ca.setNote(ca.getNote().trim());
        }
        return workShiftDAO.createShiftWithAssignments(
                ca, danhSachPhanCong
        );
    }

// Lấy danh sách ca theo tài khoản đăng nhập

    // Lấy danh sách ca mà tài khoản được phép xem.
    public List<WorkShift> getWorkShiftsForUser(long userId) throws SQLException {
        if (userId <= 0) {
            throw new IllegalArgumentException("Tài khoản không hợp lệ.");
        }
        return workShiftDAO.getWorkShiftsForUser(userId);
    }
// Bắt đầu ca
    // Bắt đầu ca đã lên kế hoạch sau khi kiểm tra nhân viên và trạng thái ca.
    public boolean openShift(long shiftId, long userId) throws SQLException {
        validateShiftTransition(shiftId, userId, "PLANNED");
        return workShiftDAO.openShift(shiftId, userId);
    }
// Kết thúc ca
    // Kết thúc ca đang mở sau khi kiểm tra nhân viên và trạng thái ca.
    public boolean endShift(long shiftId, long userId) throws SQLException {
        validateShiftTransition(shiftId, userId, "OPEN");
        return workShiftDAO.endShift(shiftId, userId);
    }

    // Kiểm tra tài khoản và trạng thái ca trước khi bắt đầu hoặc kết thúc.
    private void validateShiftTransition(
            long shiftId,
            long userId,
            String expectedStatus
    ) throws SQLException {
        if (shiftId <= 0 || userId <= 0) {
            throw new IllegalArgumentException(
                    "Thông tin ca hoặc tài khoản không hợp lệ."
            );
        }
        User user = userDAO.findById(userId);
        if (user == null
                || !"ACTIVE".equals(user.getStatus())
                || !"EMPLOYEE".equalsIgnoreCase(user.getRoleName())) {
            throw new IllegalArgumentException(
                    "Chỉ nhân viên đang hoạt động mới được bắt đầu hoặc kết thúc ca."
            );
        }
        String currentStatus = workShiftDAO.getShiftStatus(shiftId);
        if (currentStatus == null || !expectedStatus.equals(currentStatus)) {
            throw new IllegalArgumentException(
                    "Không thể thực hiện thao tác với ca ở trạng thái hiện tại."
            );
        }
    }
    // Tìm ca đang mở được phân công cho tài khoản.
    public Long getOpenShiftAssignedToUser(long userId) throws SQLException {

    if (userId <= 0) {
        throw new IllegalArgumentException("Tài khoản không hợp lệ.");
    }

    return workShiftDAO.getOpenShiftAssignedToUser(userId);
}

}
