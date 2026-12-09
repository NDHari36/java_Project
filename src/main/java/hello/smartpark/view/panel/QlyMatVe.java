/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package hello.smartpark.view.panel;
import hello.smartpark.dao.MatVeDAO;
import hello.smartpark.model.MatVe;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
/**
 *
 * @author owner
 */
public class QlyMatVe extends javax.swing.JPanel {

    /**
     * Creates new form e
     */
    private final MatVeDAO dao = new MatVeDAO();
    private final DecimalFormat moneyFmt = new DecimalFormat("#,##0");
    private final SimpleDateFormat dateFmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    private MatVe currentTicket = null;
    private BigDecimal currentTotalFee = BigDecimal.ZERO;

    private JPanel pnlTicketCard;
    private JPanel pnlFeeCard;
    private JLabel lblBigCarIcon;
    public QlyMatVe() {
        initComponents();
        setupInitialUI();
    }
    private void setupInitialUI() {
        Color primaryBlue = new Color(25, 118, 210);
        Color darkText = new Color(23, 37, 63);
        Color moneyRed = new Color(220, 38, 38);
        Color cardBorderColor = new Color(216, 224, 236);

        txtbienso.setText("");
        txtbienso.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtbienso.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        btntracuu.setText("Tra cứu");

        // 1. Tiêu đề "Xử lý mất vé" kèm icon bánh răng xanh giống ảnh mẫu
        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 18));
        jLabel1.setForeground(darkText);
        jLabel1.setIcon(new SmartParkIcon(SmartParkIcon.Type.SETTINGS, 22, primaryBlue));
        jLabel1.setIconTextGap(10);

        // 2. Nút "Tra cứu" màu xanh dương + icon kính lúp
        styleBlueButton(btntracuu, new SmartParkIcon(SmartParkIcon.Type.SEARCH, 15, Color.WHITE));

        // 3. Nút "Xác nhận xử lý" màu xanh dương + icon túi/vé trắng
        styleBlueButton(btnxacnhan, new SmartParkIcon(SmartParkIcon.Type.CHECK, 16, Color.WHITE));

        // 4. Tiêu đề khung "Thông tin vé" có icon xe nhỏ màu xanh
        jLabel3.setFont(new Font("Segoe UI", Font.BOLD, 14));
        jLabel3.setForeground(darkText);
        jLabel3.setIcon(new SmartParkIcon(SmartParkIcon.Type.CAR, 18, primaryBlue));
        jLabel3.setIconTextGap(8);

        // 5. Icon ô tô lớn bên trái khung Thông tin vé
        lblBigCarIcon = new JLabel(new SmartParkIcon(SmartParkIcon.Type.CAR, 54, primaryBlue));
        lblBigCarIcon.setHorizontalAlignment(SwingConstants.CENTER);
        lblBigCarIcon.setVerticalAlignment(SwingConstants.CENTER);

        // 6. Định dạng nhãn & số tiền đỏ in đậm
        jLabel5.setText("Vào lúc:");
        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        jLabel4.setFont(labelFont);
        jLabel5.setFont(labelFont);
        jLabel6.setFont(labelFont);
        jLabel7.setFont(labelFont);
        jLabel8.setFont(labelFont);

        Font valueFont = new Font("Segoe UI", Font.PLAIN, 13);
        lblMaVe.setFont(valueFont);
        lblTgianvao.setFont(valueFont);
        lblVitri.setFont(valueFont);

        Font moneyFont = new Font("Segoe UI", Font.BOLD, 17);
        lblphimatve.setFont(moneyFont);
        lblphimatve.setForeground(moneyRed);
        lblphimatve.setHorizontalAlignment(SwingConstants.RIGHT);
        lbltongtien.setFont(moneyFont);
        lbltongtien.setForeground(moneyRed);
        lbltongtien.setHorizontalAlignment(SwingConstants.RIGHT);

        // 7. Đóng khung 2 thẻ (Thông tin vé bên trái & Phí xử lý bên phải) giống ảnh mẫu
        buildCardsLayout(cardBorderColor);

        resetDisplay();
    }
    private void styleBlueButton(JButton btn, Icon icon) {
        btn.setBackground(new Color(25, 118, 210));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setIcon(icon);
        btn.setIconTextGap(6);
    }
    private void buildCardsLayout(Color borderColor) {
        // Thẻ bên trái: Thông tin vé
        pnlTicketCard = new JPanel(new BorderLayout(12, 10));
        pnlTicketCard.setBackground(new Color(248, 250, 253));
        pnlTicketCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1),
                BorderFactory.createEmptyBorder(12, 14, 14, 14)
        ));
        pnlTicketCard.add(jLabel3, BorderLayout.NORTH);

        JPanel pnlTicketBody = new JPanel(new BorderLayout(14, 0));
        pnlTicketBody.setOpaque(false);
        lblBigCarIcon.setPreferredSize(new Dimension(78, 95));
        pnlTicketBody.add(lblBigCarIcon, BorderLayout.WEST);

        JPanel pnlRows = new JPanel(new GridLayout(3, 1, 0, 0));
        pnlRows.setOpaque(false);
        pnlRows.add(createInfoRow(jLabel4, lblMaVe, true));
        pnlRows.add(createInfoRow(jLabel5, lblTgianvao, true));
        pnlRows.add(createInfoRow(jLabel6, lblVitri, false));
        pnlTicketBody.add(pnlRows, BorderLayout.CENTER);
        pnlTicketCard.add(pnlTicketBody, BorderLayout.CENTER);

        // Thẻ bên phải: Phí xử lý mất vé & Tổng tiền
        pnlFeeCard = new JPanel();
        pnlFeeCard.setLayout(new BoxLayout(pnlFeeCard, BoxLayout.Y_AXIS));
        pnlFeeCard.setBackground(new Color(248, 250, 253));
        pnlFeeCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        JPanel rowLostFee = new JPanel(new BorderLayout());
        rowLostFee.setOpaque(false);
        rowLostFee.add(jLabel7, BorderLayout.WEST);
        rowLostFee.add(lblphimatve, BorderLayout.EAST);

        JPanel rowTotal = new JPanel(new BorderLayout());
        rowTotal.setOpaque(false);
        rowTotal.add(jLabel8, BorderLayout.WEST);
        rowTotal.add(lbltongtien, BorderLayout.EAST);

        JPanel rowBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rowBtn.setOpaque(false);
        btnxacnhan.setPreferredSize(new Dimension(175, 38));
        rowBtn.add(btnxacnhan);

        pnlFeeCard.add(rowLostFee);
        pnlFeeCard.add(Box.createVerticalStrut(14));
        pnlFeeCard.add(rowTotal);
        pnlFeeCard.add(Box.createVerticalStrut(22));
        pnlFeeCard.add(rowBtn);

        // Cập nhật lại GroupLayout của jPanel1
        jPanel1.removeAll();
        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);

        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtbienso, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(16, 16, 16)
                        .addComponent(btntracuu, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(pnlTicketCard, javax.swing.GroupLayout.PREFERRED_SIZE, 345, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(pnlFeeCard, javax.swing.GroupLayout.PREFERRED_SIZE, 285, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(26, Short.MAX_VALUE))
        );

        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtbienso, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btntracuu, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlTicketCard, javax.swing.GroupLayout.DEFAULT_SIZE, 175, Short.MAX_VALUE)
                    .addComponent(pnlFeeCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(30, Short.MAX_VALUE))
        );
    }
    private JPanel createInfoRow(JLabel title, JLabel value, boolean bottomBorder) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 7));
        row.setOpaque(false);
        if (bottomBorder) {
            Border line = BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240));
            row.setBorder(line);
        }
        row.add(title);
        row.add(value);
        return row;
    }
    private void resetDisplay() {
        currentTicket = null;
        currentTotalFee = BigDecimal.ZERO;
        lblMaVe.setText("---");
        lblTgianvao.setText("---");
        lblVitri.setText("---");
        lblphimatve.setText("0 đ");
        lbltongtien.setText("0 đ");
        btnxacnhan.setEnabled(false);
    }
    private void handleSearch() {
        String plate = txtbienso.getText().trim();
        if (plate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập biển số xe cần tra cứu!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            txtbienso.requestFocus();
            return;
        }

        try {
            MatVe info = dao.findParkingTicketByPlate(plate);
            if (info == null) {
                resetDisplay();
                JOptionPane.showMessageDialog(this,
                        "Không tìm thấy xe có biển số \"" + plate + "\" đang gửi trong bãi!",
                        "Không tìm thấy", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            currentTicket = info;
            BigDecimal parkingFee = dao.calculateParkingFee(info);
            BigDecimal lostFee = info.getLostTicketFee() != null ? info.getLostTicketFee() : BigDecimal.ZERO;
            currentTotalFee = parkingFee.add(lostFee);

            lblMaVe.setText(info.getTicketCode());
            lblTgianvao.setText(info.getEntryTime() != null ? dateFmt.format(info.getEntryTime()) : "N/A");
            lblVitri.setText(info.getSlotCode() != null ? info.getSlotCode() : "Chưa gán");
            lblphimatve.setText(moneyFmt.format(lostFee) + " đ");
            lbltongtien.setText(moneyFmt.format(currentTotalFee) + " đ");
            btnxacnhan.setEnabled(true);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tra cứu dữ liệu:\n" + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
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

        jLabel9 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtbienso = new javax.swing.JTextField();
        btntracuu = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        lblMaVe = new javax.swing.JLabel();
        lblTgianvao = new javax.swing.JLabel();
        lblVitri = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        lblphimatve = new javax.swing.JLabel();
        lbltongtien = new javax.swing.JLabel();
        btnxacnhan = new javax.swing.JButton();

        jLabel9.setText("jLabel9");

        jLabel1.setText("Xử lý mất vé");

        jLabel2.setText("Biển số xe:");

        txtbienso.setText("jTextField1");
        txtbienso.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtbiensoActionPerformed(evt);
            }
        });

        btntracuu.setText("jButton1");
        btntracuu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btntracuuActionPerformed(evt);
            }
        });

        jLabel3.setText("Thông tin vé");

        jLabel4.setText("Mã vé:");

        jLabel5.setText("Thời gian vào:");

        jLabel6.setText("Vị trí:");

        lblMaVe.setText("jLabel7");

        lblTgianvao.setText("jLabel8");

        lblVitri.setText("jLabel10");

        jLabel7.setText("Phí xử lý mất vé:");

        jLabel8.setText("Tổng tiền:");

        lblphimatve.setText("jLabel10");

        lbltongtien.setText("jLabel11");

        btnxacnhan.setText("Xác nhận xử lý");
        btnxacnhan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnxacnhanActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtbienso, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(50, 50, 50))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(175, 175, 175)))
                        .addComponent(btntracuu, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(222, 222, 222))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(69, 69, 69)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 80, Short.MAX_VALUE))
                            .addComponent(jLabel5))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblMaVe, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblTgianvao, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(lblVitri, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, 105, Short.MAX_VALUE)
                                    .addComponent(jLabel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(lblphimatve, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE)
                                    .addComponent(lbltongtien, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(79, 79, 79))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(86, 86, 86)
                                .addComponent(btnxacnhan, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(133, Short.MAX_VALUE))))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtbienso, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btntracuu, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(37, 37, 37)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(lblMaVe, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(lblphimatve, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(lblTgianvao, javax.swing.GroupLayout.DEFAULT_SIZE, 35, Short.MAX_VALUE)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(27, 27, 27)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lbltongtien, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblVitri, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(70, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnxacnhan, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(45, 45, 45))))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(23, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(12, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    
    private void txtbiensoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtbiensoActionPerformed
        // TODO add your handling code here:
        handleSearch();
    }//GEN-LAST:event_txtbiensoActionPerformed

    private void btntracuuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btntracuuActionPerformed
        // TODO add your handling code here:
        handleSearch();
    }//GEN-LAST:event_btntracuuActionPerformed

    private void btnxacnhanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnxacnhanActionPerformed
        // TODO add your handling code here:
        if (currentTicket == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận xử lý mất vé cho xe " + currentTicket.getLicensePlate() +
                "\nTổng tiền thu: " + moneyFmt.format(currentTotalFee) + " đ?",
                "Xác nhận xử lý mất vé", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            dao.confirmLostTicket(currentTicket.getTicketId(), currentTotalFee);
            JOptionPane.showMessageDialog(this, "Đã xử lý mất vé và giải phóng vị trí đỗ thành công!");
            txtbienso.setText("");
            resetDisplay();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi xử lý mất vé:\n" + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnxacnhanActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btntracuu;
    private javax.swing.JButton btnxacnhan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblMaVe;
    private javax.swing.JLabel lblTgianvao;
    private javax.swing.JLabel lblVitri;
    private javax.swing.JLabel lblphimatve;
    private javax.swing.JLabel lbltongtien;
    private javax.swing.JTextField txtbienso;
    // End of variables declaration//GEN-END:variables
}
