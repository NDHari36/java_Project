/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package hello.smartpark.view.ticket;

import hello.smartpark.controller.ParkingPaymentController;
import hello.smartpark.dao.ParkingPaymentDAO;
import hello.smartpark.model.ParkingPayment;
import hello.smartpark.model.User;
import hello.smartpark.service.ParkingPaymentService;
import hello.smartpark.session.UserSession;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.JOptionPane;

/**
 *
 * @author PC
 */
public class PayingPanel extends javax.swing.JPanel {

    private final ParkingPaymentController controller = new ParkingPaymentController(
            new ParkingPaymentService(new ParkingPaymentDAO())
    );
    private ParkingPayment currentPayment;
    private static final DateTimeFormatter dateTime
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final NumberFormat VietName
            = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("vi-VN"));

    /**
     * Creates new form PayingPanel
     */
    public PayingPanel() {
        initComponents();
        jTextFieldTimKiem.setText("");
        xoaChiTietVe();
        capNhatNutThanhToan();
    }

    private void timKiemVe() {
        String ticketCode = jTextFieldTimKiem.getText().trim();
        currentPayment = null;
        xoaChiTietVe();
        capNhatNutThanhToan();
        User user = UserSession.getCurrentUser();
        if (user == null) {
            return;
        }
        try {
            currentPayment = controller.findActiveTicket(
                    ticketCode, user.getUserId()
            );
            if (currentPayment == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Không tìm thấy vé đang gửi với mã: " + ticketCode
                );
                return;
            }
            hienThiThanhToan(currentPayment);
            capNhatNutThanhToan();
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tra cứu vé: " + e.getMessage()
            );
        }
    }

    private void hienThiThanhToan(ParkingPayment payment) {
        jLabelType.setText(payment.getVehicleTypeName());
        jLabelBienSo.setText(payment.getLicensePlate());
        jLabelViTri.setText(payment.getLotName() + " - " + payment.getSlotCode());
        jLabelThoiGianVao.setText(payment.getEntryTime().format(dateTime));
        jLabelGui.setText(dinhDangThoiLuongGui(payment.getParkingSeconds()));
        jLabelSoGio.setText(payment.getBillableHours()
                .stripTrailingZeros().toPlainString());
        jLabelDongia.setText(VietName.format(payment.getHourlyRate()) + " / giờ");
        jLabelTien.setText(VietName.format(payment.getAmount()));
    }

    private String dinhDangThoiLuongGui(long seconds) {
        Duration duration = Duration.ofSeconds(seconds);
        long days = duration.toDays();
        long hours = duration.toHoursPart();
        long minutes = duration.toMinutesPart();
        if (days > 0) {
            return days + " ngày " + hours + " giờ " + minutes + " phút";
        }
        if (hours > 0) {
            return hours + " giờ " + minutes + " phút";
        }
        return minutes + " phút";
    }
    private void xoaChiTietVe() {
        jLabelType.setText("---");
        jLabelBienSo.setText("---");
        jLabelViTri.setText("---");
        jLabelThoiGianVao.setText("---");
        jLabelGui.setText("---");
        jLabelSoGio.setText("---");
        jLabelDongia.setText("---");
        jLabelTien.setText("---");
    }

    private void capNhatNutThanhToan() {
        User user = UserSession.getCurrentUser();
        boolean laNhanVien = user != null
                && "EMPLOYEE".equalsIgnoreCase(user.getRoleName());
        boolean coCaDangMoDungGio = false;
        if (laNhanVien) {
            try {
                coCaDangMoDungGio = controller.hasOpenShiftForUser(
                        user.getUserId()
                );
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "Không thể kiểm tra ca làm việc: " + e.getMessage()
                );
            }
        }
        jCheckBox1.setEnabled(laNhanVien && coCaDangMoDungGio);
        jButtonThanhToan.setEnabled(
                laNhanVien
                && coCaDangMoDungGio
                && currentPayment != null
                && jCheckBox1.isSelected()
        );
    }

    private void xuLyThanhToan() {
        User user = UserSession.getCurrentUser();
        if (user == null) {
            capNhatNutThanhToan();
            JOptionPane.showMessageDialog(this, "Phiên đăng nhập không hợp lệ.");
            return;
        }
        if (!"EMPLOYEE".equalsIgnoreCase(user.getRoleName())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Quản trị viên chỉ được tra cứu và xem thông tin vé."
            );
            return;
        }
        try {
            if (!controller.hasOpenShiftForUser(user.getUserId())) {
                jCheckBox1.setEnabled(false);
                jButtonThanhToan.setEnabled(false);
                JOptionPane.showMessageDialog(
                        this,
                        "Chỉ được thanh toán trong ca OPEN và đúng khung giờ làm việc."
                );
                return;
            }
        } catch (SQLException e) {
            jCheckBox1.setEnabled(false);
            jButtonThanhToan.setEnabled(false);
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể kiểm tra ca làm việc: " + e.getMessage()
            );
            return;
        }
        if (currentPayment == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng tra cứu vé trước.");
            return;
        }
        if (!jCheckBox1.isSelected()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phương thức tiền mặt.");
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Xác nhận thanh toán " + VietName.format(currentPayment.getAmount())
                + " cho vé " + currentPayment.getTicketCode() + "?",
                "Xác nhận thanh toán",
                JOptionPane.YES_NO_OPTION
        );
        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            ParkingPayment thanhToanDaLuu = controller.payCash(
                    currentPayment.getTicketCode(),
                    user.getUserId()
            );
            currentPayment = null;
            hienThiThanhToan(thanhToanDaLuu);
            capNhatNutThanhToan();
            JOptionPane.showMessageDialog(
                    this,
                    "Thanh toán thành công."
                    + "\nMã vé: " + thanhToanDaLuu.getTicketCode()
                    + "\nBiển số: " + thanhToanDaLuu.getLicensePlate()
                    + "\nSố tiền: " + VietName.format(thanhToanDaLuu.getAmount())
                    + "\nThời gian ra: " + thanhToanDaLuu.getExitTime().format(dateTime)
            );
        } catch (SQLException | IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Thanh toán thất bại: " + e.getMessage()
            );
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

        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabelType = new javax.swing.JLabel();
        jLabelBienSo = new javax.swing.JLabel();
        jLabelViTri = new javax.swing.JLabel();
        jLabelThoiGianVao = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabelGui = new javax.swing.JLabel();
        jLabelSoGio = new javax.swing.JLabel();
        jLabelDongia = new javax.swing.JLabel();
        jLabelTien = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel21 = new javax.swing.JLabel();
        jCheckBox1 = new javax.swing.JCheckBox();
        jButtonThanhToan = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jTextFieldTimKiem = new javax.swing.JTextField();
        jButtonTraCuu = new javax.swing.JButton();

        setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("Xử lý xe ra - Thanh toán ");

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(210, 225, 245), 3));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setText("Thông tin vẽ");

        jLabel5.setText("Biển Số Xe");

        jLabel6.setText("Loại xe");

        jLabel7.setText("Thời gian vào");

        jLabel8.setText("Vị trí đỗ");

        jLabelType.setText("---");

        jLabelBienSo.setText("---");

        jLabelViTri.setText("---");

        jLabelThoiGianVao.setText("---");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6)
                            .addComponent(jLabel5)
                            .addComponent(jLabel8)
                            .addComponent(jLabel7))
                        .addGap(53, 53, 53)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabelViTri, javax.swing.GroupLayout.DEFAULT_SIZE, 197, Short.MAX_VALUE)
                            .addComponent(jLabelBienSo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabelType, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabelThoiGianVao, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(83, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel3)
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jLabelType))
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(jLabelBienSo))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(jLabelViTri))
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jLabelThoiGianVao))
                .addContainerGap(78, Short.MAX_VALUE))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(210, 225, 245), 3));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setText("Tính Phí");

        jLabel9.setText("Thời gian gửi");

        jLabel10.setText("Số giờ tính phí");

        jLabel11.setText("Đơn giá");

        jLabel12.setText("Thành tiền");

        jLabelGui.setText("---");

        jLabelSoGio.setText("---");

        jLabelDongia.setText("---");

        jLabelTien.setText("---");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jLabel10)
                        .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.LEADING))
                    .addComponent(jLabel12))
                .addGap(67, 67, 67)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabelGui, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jLabelTien, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 173, Short.MAX_VALUE)
                        .addComponent(jLabelDongia, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabelSoGio, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap(42, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel4)
                .addGap(41, 41, 41)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(jLabelGui))
                .addGap(32, 32, 32)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(jLabelSoGio))
                .addGap(27, 27, 27)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(jLabelDongia))
                .addGap(32, 32, 32)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel12)
                    .addComponent(jLabelTien))
                .addContainerGap(54, Short.MAX_VALUE))
        );

        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(210, 225, 245), 3));

        jLabel21.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel21.setText("Phương thức thanh toán");

        jCheckBox1.setText("Tiền mặt");
        jCheckBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox1ActionPerformed(evt);
            }
        });

        jButtonThanhToan.setBackground(new java.awt.Color(51, 102, 255));
        jButtonThanhToan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButtonThanhToan.setForeground(new java.awt.Color(255, 255, 255));
        jButtonThanhToan.setText("Thanh toán");
        jButtonThanhToan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonThanhToanActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel21)
                        .addGap(0, 252, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jCheckBox1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButtonThanhToan)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jButtonThanhToan)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel21)
                        .addGap(18, 18, 18)
                        .addComponent(jCheckBox1)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(210, 225, 245), 3));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Nhập mã vẽ");

        jTextFieldTimKiem.setText("Tìm kiếm");
        jTextFieldTimKiem.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTextFieldTimKiemMouseClicked(evt);
            }
        });

        jButtonTraCuu.setBackground(new java.awt.Color(51, 102, 255));
        jButtonTraCuu.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButtonTraCuu.setForeground(new java.awt.Color(255, 255, 255));
        jButtonTraCuu.setText("Tra Cứu");
        jButtonTraCuu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonTraCuuActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jTextFieldTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 444, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButtonTraCuu)
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jButtonTraCuu)
                    .addComponent(jTextFieldTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(67, 67, 67)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 118, Short.MAX_VALUE)
                                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(259, 259, 259)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(116, 116, 116))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(51, 51, 51)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(51, 51, 51)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(45, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void jButtonTraCuuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonTraCuuActionPerformed
        // TODO add your handling code here:
        timKiemVe();
    }//GEN-LAST:event_jButtonTraCuuActionPerformed

    private void jButtonThanhToanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonThanhToanActionPerformed
        // TODO add your handling code here:
        xuLyThanhToan();
    }//GEN-LAST:event_jButtonThanhToanActionPerformed

    private void jCheckBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox1ActionPerformed
        // TODO add your handling code here:
        capNhatNutThanhToan();
    }//GEN-LAST:event_jCheckBox1ActionPerformed

    private void jTextFieldTimKiemMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTextFieldTimKiemMouseClicked
        // TODO add your handling code here:
        jTextFieldTimKiem.setText("");
    }//GEN-LAST:event_jTextFieldTimKiemMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButtonThanhToan;
    private javax.swing.JButton jButtonTraCuu;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabelBienSo;
    private javax.swing.JLabel jLabelDongia;
    private javax.swing.JLabel jLabelGui;
    private javax.swing.JLabel jLabelSoGio;
    private javax.swing.JLabel jLabelThoiGianVao;
    private javax.swing.JLabel jLabelTien;
    private javax.swing.JLabel jLabelType;
    private javax.swing.JLabel jLabelViTri;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JTextField jTextFieldTimKiem;
    // End of variables declaration//GEN-END:variables
}
