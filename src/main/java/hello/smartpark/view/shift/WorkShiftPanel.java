/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package hello.smartpark.view.shift;

import hello.smartpark.controller.WorkShiftController;
import hello.smartpark.dao.WorkShiftDAO;
import hello.smartpark.dao.UserDAO;
import hello.smartpark.model.User;
import hello.smartpark.model.WorkShift;
import hello.smartpark.service.WorkShiftService;
import hello.smartpark.session.UserSession;

import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author PC
 */
public class WorkShiftPanel extends javax.swing.JPanel {

    private static final DateTimeFormatter time
            = DateTimeFormatter.ofPattern("H:mm");
    private static final DateTimeFormatter dateTime
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final WorkShiftController workShiftController;
    private List<WorkShift> danhSachCa = new ArrayList<>();

    /**
     * Creates new form WorkShiftPanel
     */
    public WorkShiftPanel() {
        initComponents();
        WorkShiftDAO dao = new WorkShiftDAO();
        WorkShiftService service = new WorkShiftService(dao, new UserDAO());
        workShiftController = new WorkShiftController(service);
        capNhatQuyenThaoTacCa();
        loadWorkShifts();
    }

    private boolean laNhanVien() {
        User user = UserSession.getCurrentUser();
        return user != null
                && "EMPLOYEE".equalsIgnoreCase(user.getRoleName());
    }

    private void capNhatQuyenThaoTacCa() {
        boolean duocThaoTac = laNhanVien();
        jButtonStart.setEnabled(false);
        jButtonEnd.setEnabled(false);
        jButtonKTca.setEnabled(false);
        jButtonStart.setVisible(duocThaoTac);
        jButtonEnd.setVisible(duocThaoTac);
        jButtonKTca.setVisible(duocThaoTac);
    }

    // Tải danh sách ca được phép xem vào bảng quản lý ca.
    private void loadWorkShifts() {
        User user = UserSession.getCurrentUser();
        if (user == null) {
            return;
        }
        capNhatQuyenThaoTacCa();
        try {
            danhSachCa = workShiftController.getWorkShiftsForUser(user.getUserId());
            DefaultTableModel model = (DefaultTableModel) jTableList.getModel();
            // Xóa dữ liệu cũ
            model.setRowCount(0);
            // Đổ dữ liệu
            for (WorkShift ca : danhSachCa) {
                model.addRow(new Object[]{
                    ca.getShiftId(),
                    ca.getShiftName(),
                    dinhDangLichCa(ca),
                    ca.getOpenedAt() != null ? dateTime.format(ca.getOpenedAt())
                    : "Chưa mở",
                    ca.getStatus(),
                    ca.getEmployeeNames(),});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải danh sách ca: " + e.getMessage()
            );
        }
    }

    private void hienThiChiTietCa() {
        int dongChon = jTableList.getSelectedRow();
        if (dongChon == -1) {
            jLabelMaCa.setText("---");
            jLabelName.setText("---");
            jLabelTime.setText("---");
            jLabelTgianLam.setText("---");
            jLabelStatus.setText("---");
            jLabelNhanVien.setText("---");
            return;
        }
        int dongModel = jTableList.convertRowIndexToModel(dongChon);
        if (dongModel < 0 || dongModel >= danhSachCa.size()) {
            return;
        }
        WorkShift ca = danhSachCa.get(dongModel);
        boolean duocThaoTac = laNhanVien();
        jButtonStart.setEnabled(
                duocThaoTac && "PLANNED".equals(ca.getStatus())
        );
        jButtonEnd.setEnabled(
                duocThaoTac && "OPEN".equals(ca.getStatus())
        );
        jButtonKTca.setEnabled(
                duocThaoTac && "OPEN".equals(ca.getStatus())
        );
        jLabelMaCa.setText(String.valueOf(ca.getShiftId()));
        jLabelName.setText(ca.getShiftName());
        jLabelTime.setText(dinhDangLichCa(ca));
        jLabelTgianLam.setText(dinhDangThoiGianLam(ca));
        jLabelStatus.setText(ca.getStatus());
        jLabelNhanVien.setText(ca.getEmployeeNames());
    }

    private String dinhDangLichCa(WorkShift ca) {
        return dinhDangThoiGian(ca.getStartAt(), time)
                + " - "
                + dinhDangThoiGian(ca.getEndAt(), time);
    }

    private String dinhDangThoiGianLam(WorkShift ca) {
        if (ca.getOpenedAt() == null) {
            return "Chưa bắt đầu";
        }
        if (ca.getClosedAt() == null) {
            return "<html>"
                    + dateTime.format(ca.getOpenedAt())
                    + "<br>"
                    + "Đang làm"
                    + "</html>";
        }
        return "<html>"
                + dateTime.format(ca.getOpenedAt())
                + "<br>"
                + dateTime.format(ca.getClosedAt())
                + "</html>";
    }

    private String dinhDangThoiGian(LocalDateTime thoiGian, DateTimeFormatter dinhDang) {
        if (thoiGian == null) {
            return "---";
        }
        return dinhDang.format(thoiGian);
    }

    private WorkShift getCaDangChon() {
        int dongChon = jTableList.getSelectedRow();
        if (dongChon == -1) {
            return null;
        }
        int dongModel = jTableList.convertRowIndexToModel(dongChon);
        if (dongModel < 0 || dongModel >= danhSachCa.size()) {
            return null;
        }
        return danhSachCa.get(dongModel);
    }

    private void taiLaiVaChonCa(long shiftId) {
        loadWorkShifts();
        for (int i = 0; i < danhSachCa.size(); i++) {
            if (danhSachCa.get(i).getShiftId() == shiftId) {
                int dongHienThi = jTableList.convertRowIndexToView(i);
                if (dongHienThi != -1) {
                    jTableList.setRowSelectionInterval(
                            dongHienThi, dongHienThi
                    );
                }
                break;
            }
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabelTitle = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabelMaCa = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabelName = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabelTime = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabelTgianLam = new javax.swing.JLabel();
        jButtonKTca = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();
        jLabelStatus = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabelNhanVien = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTableList = new javax.swing.JTable();
        jButtonCreate = new javax.swing.JButton();
        jButtonStart = new javax.swing.JButton();
        jButtonEnd = new javax.swing.JButton();
        jButtonLoad = new javax.swing.JButton();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(jTable1);

        setBackground(new java.awt.Color(255, 255, 255));

        jLabelTitle.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabelTitle.setText("Quản lý ca");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(210, 225, 245), 3));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Thông Tin Chi Tiết");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Mã Ca");

        jLabelMaCa.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabelMaCa.setText("---");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("Tên Ca");

        jLabelName.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabelName.setText("---");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setText("Lịch");

        jLabelTime.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabelTime.setText("---");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setText("Thời Gian Làm");

        jLabelTgianLam.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabelTgianLam.setText("---");

        jButtonKTca.setBackground(new java.awt.Color(51, 102, 255));
        jButtonKTca.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jButtonKTca.setForeground(new java.awt.Color(255, 255, 255));
        jButtonKTca.setText("Kết thúc ca");
        jButtonKTca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonKTcaActionPerformed(evt);
            }
        });

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel10.setText("Trạng Thái");

        jLabelStatus.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabelStatus.setText("---");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel12.setText("Nhân Viên");

        jLabelNhanVien.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabelNhanVien.setText("---");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(54, 54, 54)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel8)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 90, Short.MAX_VALUE))
                            .addComponent(jLabel10)
                            .addComponent(jLabel12))
                        .addGap(50, 50, 50)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabelName)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabelTgianLam, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabelStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabelNhanVien, javax.swing.GroupLayout.DEFAULT_SIZE, 142, Short.MAX_VALUE)
                                .addComponent(jLabelTime, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jLabelMaCa)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(98, 98, 98)
                        .addComponent(jLabel1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(116, 116, 116)
                        .addComponent(jButtonKTca, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(19, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(jLabel1)
                .addGap(47, 47, 47)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabelMaCa))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jLabelName))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jLabelTime))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(jLabelTgianLam, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(jLabelStatus))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(jLabelNhanVien))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 31, Short.MAX_VALUE)
                .addComponent(jButtonKTca)
                .addGap(38, 38, 38))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(210, 225, 245), 3));

        jTableList.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Mã Ca", "Tên Ca", "Lịch Làm Việc", "Thời Gian Làm", "Trạng Thái", "Nhân Viên"
            }
        ));
        jTableList.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTableListMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(jTableList);
        if (jTableList.getColumnModel().getColumnCount() > 0) {
            jTableList.getColumnModel().getColumn(3).setPreferredWidth(150);
        }

        jButtonCreate.setBackground(new java.awt.Color(51, 102, 255));
        jButtonCreate.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jButtonCreate.setForeground(new java.awt.Color(255, 255, 255));
        jButtonCreate.setText("Thêm Ca");
        jButtonCreate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonCreateActionPerformed(evt);
            }
        });

        jButtonStart.setBackground(new java.awt.Color(51, 102, 255));
        jButtonStart.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jButtonStart.setForeground(new java.awt.Color(255, 255, 255));
        jButtonStart.setText("Bắt đầu ca");
        jButtonStart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonStartActionPerformed(evt);
            }
        });

        jButtonEnd.setBackground(new java.awt.Color(51, 102, 255));
        jButtonEnd.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jButtonEnd.setForeground(new java.awt.Color(255, 255, 255));
        jButtonEnd.setText("Kết thúc ca");
        jButtonEnd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonEndActionPerformed(evt);
            }
        });

        jButtonLoad.setBackground(new java.awt.Color(51, 102, 255));
        jButtonLoad.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jButtonLoad.setForeground(new java.awt.Color(255, 255, 255));
        jButtonLoad.setText("Load");
        jButtonLoad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonLoadActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jButtonCreate, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(54, 54, 54)
                        .addComponent(jButtonStart, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButtonEnd, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(43, 43, 43)
                        .addComponent(jButtonLoad, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 608, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(36, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButtonCreate)
                    .addComponent(jButtonStart)
                    .addComponent(jButtonEnd)
                    .addComponent(jButtonLoad))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(59, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(30, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(47, 47, 47))
            .addGroup(layout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addComponent(jLabelTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(65, 65, 65)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabelTitle)
                        .addGap(77, 77, 77)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(52, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void jButtonCreateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonCreateActionPerformed
        // Mở biểu mẫu tạo ca làm việc và phân công nhân viên.
        AddWorkShift add = new AddWorkShift();
        add.setVisible(true);
    }//GEN-LAST:event_jButtonCreateActionPerformed

    private void jButtonLoadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonLoadActionPerformed
        // Tải lại danh sách ca làm việc từ cơ sở dữ liệu.
        loadWorkShifts();
    }//GEN-LAST:event_jButtonLoadActionPerformed

    private void jTableListMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTableListMouseClicked
        // Hiển thị chi tiết và thao tác khả dụng của ca được chọn.
        hienThiChiTietCa();
    }//GEN-LAST:event_jTableListMouseClicked

    private void jButtonKTcaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonKTcaActionPerformed
        // Xác nhận và kết thúc ca đang mở được chọn.
        // Kiểm tra dòng đang chọn
        User user = UserSession.getCurrentUser();
        WorkShift ca = getCaDangChon();
        if (user == null) {
            return;
        }
        if (ca == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn ca cần kết thúc.");
            return;
        }
        int xacNhan = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn kết thúc ca " + ca.getShiftName() + " không?",
                "Xác nhận kết thúc ca",
                JOptionPane.YES_NO_OPTION
        );

        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            boolean ketQua = workShiftController.endShift(
                    ca.getShiftId(),
                    user.getUserId()
            );
            if (ketQua) {
                JOptionPane.showMessageDialog(
                        this, "Kết thúc ca thành công!"
                );
                taiLaiVaChonCa(ca.getShiftId());
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Không thể kết thúc ca. Ca đã thay đổi trạng thái hoặc bạn không có quyền."
                );
            }
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this, "Không thể kết thúc ca: " + e.getMessage()
            );
        }
    }//GEN-LAST:event_jButtonKTcaActionPerformed

    private void jButtonStartActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonStartActionPerformed
        // Xác nhận và bắt đầu ca đã lên kế hoạch được chọn.
        User user = UserSession.getCurrentUser();
        if (user == null) {
            return;
        }
        WorkShift ca = getCaDangChon();
        if (ca == null) {
            JOptionPane.showMessageDialog(
                    this, "Vui lòng chọn ca cần bắt đầu."
            );
            return;
        }
        int xacNhan = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn bắt đầu ca " + ca.getShiftName() + " không?",
                "Xác nhận bắt đầu ca",
                JOptionPane.YES_NO_OPTION
        );
        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            boolean ketQua = workShiftController.openShift(
                    ca.getShiftId(),
                    user.getUserId()
            );
            if (ketQua) {
                JOptionPane.showMessageDialog(
                        this, "Bắt đầu ca thành công!"
                );
                taiLaiVaChonCa(ca.getShiftId());
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Không thể bắt đầu ca. Ca đã thay đổi trạng thái hoặc bạn không có quyền."
                );
            }
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this, "Không thể bắt đầu ca: " + e.getMessage()
            );
        }

    }//GEN-LAST:event_jButtonStartActionPerformed

    private void jButtonEndActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonEndActionPerformed
        // Xác nhận và kết thúc ca đang mở được chọn.
        User user = UserSession.getCurrentUser();
        WorkShift ca = getCaDangChon();
        if (user == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không tìm thấy tài khoản đăng nhập."
            );
            return;
        }
        if (ca == null) {
            JOptionPane.showMessageDialog(
                    this, "Vui lòng chọn ca cần kết thúc."
            );
            return;
        }
        int xacNhan = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn kết thúc ca " + ca.getShiftName() + " không?",
                "Xác nhận kết thúc ca",
                JOptionPane.YES_NO_OPTION
        );

        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            boolean ketQua = workShiftController.endShift(
                    ca.getShiftId(),
                    user.getUserId()
            );
            if (ketQua) {
                JOptionPane.showMessageDialog(
                        this, "Kết thúc ca thành công!"
                );
                taiLaiVaChonCa(ca.getShiftId());
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Không thể kết thúc ca. Ca đã thay đổi trạng thái hoặc bạn không có quyền."
                );
            }
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this, "Không thể kết thúc ca: " + e.getMessage()
            );
        }

    }//GEN-LAST:event_jButtonEndActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButtonCreate;
    private javax.swing.JButton jButtonEnd;
    private javax.swing.JButton jButtonKTca;
    private javax.swing.JButton jButtonLoad;
    private javax.swing.JButton jButtonStart;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabelMaCa;
    private javax.swing.JLabel jLabelName;
    private javax.swing.JLabel jLabelNhanVien;
    private javax.swing.JLabel jLabelStatus;
    private javax.swing.JLabel jLabelTgianLam;
    private javax.swing.JLabel jLabelTime;
    private javax.swing.JLabel jLabelTitle;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTableList;
    // End of variables declaration//GEN-END:variables
}
