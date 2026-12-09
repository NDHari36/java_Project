/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package hello.smartpark.view.panel;

import hello.smartpark.dao.ticket;
import hello.smartpark.model.ticketinfor;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author owner
 */
public class tracuuve extends javax.swing.JPanel {

    /**
     * Creates new form tracuuve
     */
    private final ticket ticket = new ticket();

    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DecimalFormat MONEY_FMT =
            new DecimalFormat("#,##0.##");

    private static final Color PRIMARY_BLUE = new Color(25, 118, 210);
    private static final Color SOFT_BLUE_BG = new Color(235, 243, 254);

    // Label chứa icon xe lớn bên trái thông tin vé
    private JLabel lblBigVehicleIcon;
    public tracuuve() {
        initComponents();
        setupIconsAndStyle();
        setupCombo();
        clearResult();
    }
    private void setupIconsAndStyle() {
        // 1. Icon kính lúp ở tiêu đề "TRA CỨU THÔNG TIN VÉ"
        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 16));
        jLabel1.setIcon(new SmartParkIcon(SmartParkIcon.Type.SEARCH, 20, PRIMARY_BLUE));
        jLabel1.setIconTextGap(8);

        // 2. Icon kính lúp & màu xanh cho nút "Tìm kiếm"
        btntimkiem.setBackground(PRIMARY_BLUE);
        btntimkiem.setForeground(Color.WHITE);
        btntimkiem.setFocusPainted(false);
        btntimkiem.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btntimkiem.setIcon(new SmartParkIcon(SmartParkIcon.Type.SEARCH, 15, Color.WHITE));
        btntimkiem.setIconTextGap(6);

        // 3. Khung icon xe lớn
        lblBigVehicleIcon = new JLabel();
        lblBigVehicleIcon.setHorizontalAlignment(SwingConstants.CENTER);
        lblBigVehicleIcon.setVerticalAlignment(SwingConstants.CENTER);
        lblBigVehicleIcon.setOpaque(true);
        lblBigVehicleIcon.setBackground(SOFT_BLUE_BG);
        lblBigVehicleIcon.setBorder(BorderFactory.createLineBorder(new Color(200, 222, 250), 1));
        lblBigVehicleIcon.setIcon(new SmartParkIcon(SmartParkIcon.Type.CAR, 68, PRIMARY_BLUE));

        // 4. Icon nhỏ ở dòng Loại xe & làm nổi bật Tổng tiền / Trạng thái
        jLabel16.setIconTextGap(6);
        lbltongtien.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbltrangthai.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // 5. Cập nhật lại GroupLayout của jPanel1 để đặt lblBigVehicleIcon bên trái thông tin vé
        rebuildLayoutWithVehicleIcon();
    }
    private JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 234), 1),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));
        return card;
    }

    private void addInfoRow(JPanel panel, GridBagConstraints gbc, int row, JLabel keyLabel, JLabel valueLabel) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 0, 4, 12);
        keyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        keyLabel.setForeground(new Color(90, 98, 110));
        panel.add(keyLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);
        if (valueLabel != lbltongtien && valueLabel != lbltrangthai) {
            valueLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        }
        panel.add(valueLabel, gbc);
    }

    private void rebuildLayoutWithVehicleIcon() {
        // Căn toàn bộ panel lên trên-trái, tránh bị tụt xuống giữa
        this.removeAll();
        this.setLayout(new BorderLayout());
        this.setBackground(new Color(242, 244, 248));

        jPanel1.removeAll();
        jPanel1.setOpaque(false);
        jPanel1.setLayout(new BorderLayout(0, 16));
        jPanel1.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // 1. Tiêu đề + Ô tìm kiếm ở phía trên
        JPanel topWrapper = new JPanel(new BorderLayout(0, 12));
        topWrapper.setOpaque(false);
        topWrapper.add(jLabel1, BorderLayout.NORTH);

        JPanel searchCard = createCardPanel();
        searchCard.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 4));
        jLabel2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbotimtheo.setPreferredSize(new Dimension(120, 36));
        txttukhoa.setPreferredSize(new Dimension(260, 36));
        btntimkiem.setPreferredSize(new Dimension(120, 36));
        searchCard.add(jLabel2);
        searchCard.add(cbotimtheo);
        searchCard.add(txttukhoa);
        searchCard.add(btntimkiem);
        topWrapper.add(searchCard, BorderLayout.CENTER);

        jPanel1.add(topWrapper, BorderLayout.NORTH);

        // 2. Hai ô thông tin: Thông tin vé (trái) & Lịch sử giao dịch (phải)
        JPanel contentGrid = new JPanel(new GridBagLayout());
        contentGrid.setOpaque(false);
        GridBagConstraints gridGbc = new GridBagConstraints();
        gridGbc.gridy = 0;
        gridGbc.fill = GridBagConstraints.BOTH;
        gridGbc.anchor = GridBagConstraints.NORTHWEST;

        // Ô trái: Thông tin vé
        JPanel ticketCard = createCardPanel();
        ticketCard.setLayout(new BorderLayout(20, 0));

        JPanel iconWrap = new JPanel(new BorderLayout());
        iconWrap.setOpaque(false);
        lblBigVehicleIcon.setPreferredSize(new Dimension(110, 130));
        iconWrap.add(lblBigVehicleIcon, BorderLayout.NORTH);
        ticketCard.add(iconWrap, BorderLayout.WEST);

        JPanel ticketInfoPanel = new JPanel(new GridBagLayout());
        ticketInfoPanel.setOpaque(false);
        GridBagConstraints tGbc = new GridBagConstraints();
        addInfoRow(ticketInfoPanel, tGbc, 0, jLabel3, lblmave);
        addInfoRow(ticketInfoPanel, tGbc, 1, jLabel4, lblbienso);
        addInfoRow(ticketInfoPanel, tGbc, 2, lblloaixe, jLabel16);
        addInfoRow(ticketInfoPanel, tGbc, 3, jLabel6, lbltimein);
        addInfoRow(ticketInfoPanel, tGbc, 4, jLabel7, lbltimeout);
        addInfoRow(ticketInfoPanel, tGbc, 5, jLabel8, lbltongtien);
        addInfoRow(ticketInfoPanel, tGbc, 6, jLabel9, lbltrangthai);
        ticketCard.add(ticketInfoPanel, BorderLayout.CENTER);

        gridGbc.gridx = 0;
        gridGbc.weightx = 0.6;
        gridGbc.insets = new Insets(0, 0, 0, 16);
        contentGrid.add(ticketCard, gridGbc);

        // Ô phải: Lịch sử giao dịch
        JPanel historyCard = createCardPanel();
        historyCard.setLayout(new BorderLayout(0, 12));
        jLabel10.setFont(new Font("Segoe UI", Font.BOLD, 14));
        jLabel10.setForeground(new Color(30, 41, 59));
        historyCard.add(jLabel10, BorderLayout.NORTH);

        JPanel historyInfoPanel = new JPanel(new GridBagLayout());
        historyInfoPanel.setOpaque(false);
        GridBagConstraints hGbc = new GridBagConstraints();
        addInfoRow(historyInfoPanel, hGbc, 0, jLabel11, lblthanhtoan);
        addInfoRow(historyInfoPanel, hGbc, 1, lblphuongthuc, jLabel22);
        addInfoRow(historyInfoPanel, hGbc, 2, jLabel13, lbltime);
        hGbc.gridx = 0;
        hGbc.gridy = 3;
        hGbc.weighty = 1.0;
        historyInfoPanel.add(Box.createVerticalGlue(), hGbc);
        historyCard.add(historyInfoPanel, BorderLayout.CENTER);

        gridGbc.gridx = 1;
        gridGbc.weightx = 0.4;
        gridGbc.insets = new Insets(0, 0, 0, 0);
        contentGrid.add(historyCard, gridGbc);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.add(contentGrid, BorderLayout.NORTH);
        jPanel1.add(centerWrapper, BorderLayout.CENTER);

        this.add(jPanel1, BorderLayout.CENTER);
        this.revalidate();
        this.repaint();
    }
    private void setupCombo() {
        cbotimtheo.removeAllItems();
        cbotimtheo.addItem("Mã vé");
        cbotimtheo.addItem("Biển số");
        txttukhoa.setText("");
    }
    private void clearResult() {
        lblmave.setText("-");
        lblbienso.setText("-");
        jLabel16.setText("-");
        jLabel16.setIcon(null);
        lbltimein.setText("-");
        lbltimeout.setText("-");
        lbltongtien.setText("-");
        lbltongtien.setForeground(Color.BLACK);
        lbltrangthai.setText("-");
        lbltrangthai.setForeground(Color.BLACK);
        lblthanhtoan.setText("-");
        jLabel22.setText("-");
        lbltime.setText("-");
        lblBigVehicleIcon.setIcon(new SmartParkIcon(SmartParkIcon.Type.CAR, 68, PRIMARY_BLUE));
    }
    private void doSearch() {
        String keyword = txttukhoa.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập từ khóa tìm kiếm!",
                    "Thông báo", JOptionPane.WARNING_MESSAGE);
            txttukhoa.requestFocus();
            return;
        }

        String loaiTim = (String) cbotimtheo.getSelectedItem();

        try {
            ticketinfor info;
            if ("Mã vé".equals(loaiTim)) {
                info = ticket.findByTicketCode(keyword);
            } else {
                info = ticket.findByLicensePlate(keyword);
            }

            if (info == null) {
                clearResult();
                JOptionPane.showMessageDialog(this,
                        "Không tìm thấy vé phù hợp!",
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            displayResult(info);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Lỗi kết nối database:\n" + e.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void displayResult(ticketinfor info) {
        lblmave.setText(nullSafe(info.getTicketCode()));
        lblbienso.setText(nullSafe(info.getLicensePlate()));

        String vehicleType = nullSafe(info.getVehicleTypeName());
        jLabel16.setText(vehicleType);
        SmartParkIcon.Type vIconType = vehicleType.toLowerCase().contains("máy")
                ? SmartParkIcon.Type.MOTORBIKE
                : SmartParkIcon.Type.CAR;

        jLabel16.setIcon(new SmartParkIcon(vIconType, 16, PRIMARY_BLUE));
        lblBigVehicleIcon.setIcon(new SmartParkIcon(vIconType, 68, PRIMARY_BLUE));

        lbltimein.setText(formatDT(info.getEntryTime()));
        lbltimeout.setText(formatDT(info.getExitTime()));
        lbltrangthai.setText(mapStatus(info.getStatus()));

        if ("PAID".equals(info.getStatus())) {
            lbltrangthai.setForeground(new Color(46, 125, 50));
        } else if ("PARKING".equals(info.getStatus())) {
            lbltrangthai.setForeground(PRIMARY_BLUE);
        } else {
            lbltrangthai.setForeground(new Color(198, 40, 40));
        }

        if (info.getAmount() != null) {
            lbltongtien.setText(formatMoney(info.getAmount()) + " đ");
            lbltongtien.setForeground(new Color(211, 47, 47));
            lblthanhtoan.setText(formatMoney(info.getAmount()) + " đ");
            jLabel22.setText(mapPayMethod(info.getPaymentMethod()));
            lbltime.setText(formatDT(info.getPaidAt()));
        } else {
            lbltongtien.setText("PARKING".equals(info.getStatus()) ? "Chưa tính" : "-");
            lbltongtien.setForeground(Color.DARK_GRAY);
            lblthanhtoan.setText("Chưa thanh toán");
            jLabel22.setText("-");
            lbltime.setText("-");
        }
    }

    private String nullSafe(String s) {
        return (s == null || s.isBlank()) ? "-" : s;
    }

    private String formatDT(LocalDateTime dt) {
        return dt == null ? "-" : dt.format(DT_FMT);
    }

    private String formatMoney(BigDecimal amount) {
        return amount == null ? "-" : MONEY_FMT.format(amount);
    }

    private String mapStatus(String status) {
        if (status == null) return "-";
        return switch (status) {
            case "PARKING" -> "Đang gửi";
            case "PAID" -> "Đã thanh toán";
            case "CANCELLED" -> "Đã hủy";
            default -> status;
        };
    }

    private String mapPayMethod(String method) {
        if (method == null) return "-";
        return switch (method) {
            case "CASH" -> "Tiền mặt";
            case "TRANSFER" -> "Chuyển khoản";
            case "CARD" -> "Thẻ";
            default -> method;
        };
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        cbotimtheo = new javax.swing.JComboBox<>();
        txttukhoa = new javax.swing.JTextField();
        btntimkiem = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        lblloaixe = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        lblphuongthuc = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        lblmave = new javax.swing.JLabel();
        lblbienso = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        lbltimein = new javax.swing.JLabel();
        lbltimeout = new javax.swing.JLabel();
        lbltongtien = new javax.swing.JLabel();
        lbltrangthai = new javax.swing.JLabel();
        lblthanhtoan = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        lbltime = new javax.swing.JLabel();

        jLabel1.setText("TRA CỨU THÔNG TIN VÉ");

        jLabel2.setText("Tìm theo:");

        cbotimtheo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbotimtheoActionPerformed(evt);
            }
        });

        txttukhoa.setText("jTextField1");
        txttukhoa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txttukhoaActionPerformed(evt);
            }
        });

        btntimkiem.setText("Tìm kiếm");
        btntimkiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btntimkiemActionPerformed(evt);
            }
        });

        jLabel3.setText("Mã vé:");

        jLabel4.setText("Biển số:");

        lblloaixe.setText("Loại xe:");

        jLabel6.setText("Thời gian vào:");

        jLabel7.setText("Thời gian ra:");

        jLabel8.setText("Tổng tiền:");

        jLabel9.setText("Trạng thái:");

        jLabel10.setText("Lịch sử giao dịch");

        jLabel11.setText("Thanh toán:");

        lblphuongthuc.setText("Phương thức:");

        jLabel13.setText("Thời gian:");

        lblmave.setText("jLabel14");

        lblbienso.setText("jLabel15");

        jLabel16.setText("jLabel16");

        lbltimein.setText("jLabel17");

        lbltimeout.setText("jLabel18");

        lbltongtien.setText("jLabel19");

        lbltrangthai.setText("jLabel20");

        lblthanhtoan.setText("jLabel21");

        jLabel22.setText("jLabel22");

        lbltime.setText("jLabel23");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(451, 451, 451)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lbltime, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblthanhtoan, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(lblphuongthuc, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(cbotimtheo, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(34, 34, 34)
                        .addComponent(txttukhoa, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(44, 44, 44)
                        .addComponent(btntimkiem, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(114, 114, 114)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lbltrangthai, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblbienso, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblmave, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(lblloaixe, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lbltimein, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lbltimeout, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lbltongtien, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(144, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbotimtheo, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btntimkiem, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txttukhoa, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(40, 40, 40)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblmave, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblbienso, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblthanhtoan, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblphuongthuc, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblloaixe, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lbltimein, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lbltime, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbltimeout, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbltongtien, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbltrangthai, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(27, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(21, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(26, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btntimkiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btntimkiemActionPerformed
        // TODO add your handling code here:
        doSearch();
    }//GEN-LAST:event_btntimkiemActionPerformed

    private void cbotimtheoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbotimtheoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbotimtheoActionPerformed

    private void txttukhoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txttukhoaActionPerformed
        // TODO add your handling code here:
        doSearch();
    }//GEN-LAST:event_txttukhoaActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btntimkiem;
    private javax.swing.JComboBox<String> cbotimtheo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblbienso;
    private javax.swing.JLabel lblloaixe;
    private javax.swing.JLabel lblmave;
    private javax.swing.JLabel lblphuongthuc;
    private javax.swing.JLabel lblthanhtoan;
    private javax.swing.JLabel lbltime;
    private javax.swing.JLabel lbltimein;
    private javax.swing.JLabel lbltimeout;
    private javax.swing.JLabel lbltongtien;
    private javax.swing.JLabel lbltrangthai;
    private javax.swing.JTextField txttukhoa;
    // End of variables declaration//GEN-END:variables
}
