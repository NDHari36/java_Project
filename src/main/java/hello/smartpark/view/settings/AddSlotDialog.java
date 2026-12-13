/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package hello.smartpark.view.settings;
import hello.smartpark.dao.JDBCConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;

/**
 *
 * @author Ạdjfj
 */
public class AddSlotDialog extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AddSlotDialog.class.getName());
    
    private int parkingLotId;
    private Integer capacityAfterSave;
    private final List<Integer> vehicleIds = new ArrayList<>();
    private final Map<String, String> areaPrefixes = new LinkedHashMap<>();
    private final Map<String, Integer> lastNumbers = new HashMap<>();
    private final Map<String, Integer> areaVehicles = new HashMap<>();
    /**
     * Creates new form AddSlotDialog
     */
    public AddSlotDialog() {
        this(null, 0);
    }
    
    public AddSlotDialog(java.awt.Window parent, int lotId) {
        initComponents();
        setTitle("Thêm vị trí đỗ");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        lblParkingName.setText("Thông tin bãi xe");
        lblCurrentCapacity.setText("Chưa tải dữ liệu");
        cboArea.removeAllItems();
        cboArea.setEditable(true);
        cboVehicleType.removeAllItems();
        txtPrefix.setText("");
        spnStartNumber.setModel(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
        spnStartNumber.setEditor(new JSpinner.NumberEditor(spnStartNumber, "00"));
        spnQuantity.setModel(new SpinnerNumberModel(2, 2, 1000, 1));
        spnQuantity.setEditor(new JSpinner.NumberEditor(spnQuantity, "0"));
        rdoSingle.setSelected(true);
        updateMode();
        btnAdd.setEnabled(false);
        try {
            loadData(lotId);
            suggestCode();
            cboArea.addActionListener(e -> suggestCode());
            btnAdd.setEnabled(true);
        } catch (SQLException ex) {
            showWarning("Không tải được dữ liệu bãi xe. " + ex.getMessage());
        }
        pack();
        setLocationRelativeTo(parent);
    }
    
    public Integer getCapacityAfterSave() {
        return capacityAfterSave;
    }
    
    private void updateMode() {
        boolean multiple = rdoMultiple.isSelected();
        jLabel5.setVisible(multiple); // Nhãn Số lượng trong form
        spnQuantity.setVisible(multiple);
        btnAdd.setText(multiple ? "Thêm nhiều" : "Thêm vị trí");
        revalidate();
        repaint();
    }
    
    private void loadData(int lotId) throws SQLException {
        String sql = "SELECT parking_lot_id, lot_name FROM parking_lots "
                + (lotId == 0 ? "ORDER BY parking_lot_id LIMIT 1" : "WHERE parking_lot_id = ?");
        try (Connection conn = JDBCConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (lotId != 0) ps.setInt(1, lotId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("Không tìm thấy bãi xe.");
                    parkingLotId = rs.getInt("parking_lot_id");
                    lblParkingName.setText(rs.getString("lot_name"));
                }
            }
            cboVehicleType.addItem("Mọi loại xe");
            vehicleIds.add(null);
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT vehicle_type_id, type_name FROM vehicle_types "
                    + "WHERE is_active = 1 ORDER BY vehicle_type_id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cboVehicleType.addItem(rs.getString("type_name"));
                    vehicleIds.add(rs.getInt("vehicle_type_id"));
                }
            }

            // Mã đã vô hiệu hóa vẫn phải duy nhất, nhưng không cộng vào sức chứa.
            Pattern pattern = Pattern.compile("^(.+?)([0-9]+)$");
            int capacity = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT area_name, slot_code, slot_status, allowed_vehicle_type_id "
                    + "FROM parking_slots WHERE parking_lot_id = ? ORDER BY area_name, slot_id")) {
                ps.setInt(1, parkingLotId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        if (!"DISABLED".equals(rs.getString("slot_status"))) capacity++;
                        String area = rs.getString("area_name");
                        String code = rs.getString("slot_code").toUpperCase(Locale.ROOT);
                        Matcher m = pattern.matcher(code);
                        String prefix = "";
                        if (m.matches() && m.group(2).length() <= 9) {
                            prefix = m.group(1);
                            lastNumbers.merge(prefix, Integer.valueOf(m.group(2)), Math::max);
                        }
                        if (area == null || area.isBlank()) continue;
                        area = area.strip();
                        areaPrefixes.put(area, prefix);
                        areaVehicles.put(area, rs.getInt("allowed_vehicle_type_id"));
                    }
                }
            }
            for (String area : areaPrefixes.keySet()) cboArea.addItem(area);
            lblCurrentCapacity.setText(capacity + " vị trí hiện có");
        }
    }

    private void suggestCode() {
        String area = Objects.toString(cboArea.getSelectedItem(), "").strip();
        String prefix = areaPrefixes.get(area);
        if (prefix == null) return; // Giữ thông tin đã nhập nếu người dùng tạo khu mới.
        txtPrefix.setText(prefix);
        spnStartNumber.setValue(lastNumbers.getOrDefault(prefix, 0) + 1);
        int index = vehicleIds.indexOf(areaVehicles.get(area));
        cboVehicleType.setSelectedIndex(Math.max(0, index));
    }

    private String slotCode(String prefix, int number) {
        return prefix + String.format(Locale.ROOT, "%02d", number);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Thêm vị trí", JOptionPane.WARNING_MESSAGE);
    }
    
    // Lưu cả dãy và sức chứa trong cùng một giao dịch.
    private int saveSlots(String area, String prefix, int start, int quantity,
                          Integer vehicleId) throws SQLException {
        String insert = "INSERT INTO parking_slots "
                + "(parking_lot_id, area_name, slot_code, allowed_vehicle_type_id, slot_status) "
                + "VALUES (?, ?, ?, ?, 'ACTIVE')";
        try (Connection conn = JDBCConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT parking_lot_id FROM parking_lots WHERE parking_lot_id = ? FOR UPDATE")) {
                    ps.setInt(1, parkingLotId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Bãi xe không còn tồn tại.");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(insert)) {
                    ps.setInt(1, parkingLotId);
                    ps.setString(2, area);
                    ps.setObject(4, vehicleId, Types.INTEGER);
                    for (int i = 0; i < quantity; i++) {
                        String code = slotCode(prefix, start + i);
                        ps.setString(3, code);
                        try {
                            ps.executeUpdate();
                        } catch (SQLException ex) {
                            if (ex.getErrorCode() == 1062) {
                                throw new SQLException("Mã " + code
                                        + " đã tồn tại trong bãi. Chưa thêm vị trí nào.", ex);
                            }
                            throw ex;
                        }
                    }
                }
                int capacity;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT COUNT(*) FROM parking_slots "
                        + "WHERE parking_lot_id = ? AND slot_status <> 'DISABLED'")) {
                    ps.setInt(1, parkingLotId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        capacity = rs.getInt(1);
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE parking_lots SET capacity = ? WHERE parking_lot_id = ?")) {
                    ps.setInt(1, capacity);
                    ps.setInt(2, parkingLotId);
                    ps.executeUpdate();
                }
                conn.commit();
                return capacity;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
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

        groupMode = new javax.swing.ButtonGroup();
        jTextField1 = new javax.swing.JTextField();
        lblParkingName = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        rdoSingle = new javax.swing.JRadioButton();
        rdoMultiple = new javax.swing.JRadioButton();
        jLabel1 = new javax.swing.JLabel();
        cboArea = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        cboVehicleType = new javax.swing.JComboBox<>();
        lblCurrentCapacity = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtPrefix = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        spnStartNumber = new javax.swing.JSpinner();
        jLabel5 = new javax.swing.JLabel();
        spnQuantity = new javax.swing.JSpinner();
        btnCancel = new javax.swing.JButton();
        btnAdd = new javax.swing.JButton();

        jTextField1.setText("jTextField1");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblParkingName.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblParkingName.setText("jLabel1");

        jPanel1.setBackground(new java.awt.Color(204, 204, 204));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 9, Short.MAX_VALUE)
        );

        groupMode.add(rdoSingle);
        rdoSingle.setText("Một vị trí");
        rdoSingle.addActionListener(this::rdoSingleActionPerformed);

        groupMode.add(rdoMultiple);
        rdoMultiple.setText("Nhiều vị trí");
        rdoMultiple.addActionListener(this::rdoMultipleActionPerformed);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("Khu vực");

        cboArea.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboArea.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Loại xe");

        cboVehicleType.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cboVehicleType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblCurrentCapacity.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        lblCurrentCapacity.setText("jLabel3");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Tiền tố mã");

        txtPrefix.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtPrefix.setText("jTextField1");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Số bắt đầu");

        spnStartNumber.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Số lượng");

        btnCancel.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCancel.setText("Hủy");
        btnCancel.addActionListener(this::btnCancelActionPerformed);

        btnAdd.setBackground(new java.awt.Color(51, 102, 255));
        btnAdd.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setText("jButton1");
        btnAdd.addActionListener(this::btnAddActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(rdoSingle, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(45, 45, 45)
                                        .addComponent(rdoMultiple, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(cboArea, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(84, 84, 84)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(cboVehicleType, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtPrefix, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(44, 44, 44)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(spnStartNumber, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(44, 44, 44))
                                    .addComponent(spnQuantity))))
                        .addGap(0, 20, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lblParkingName, javax.swing.GroupLayout.PREFERRED_SIZE, 441, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblCurrentCapacity, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnCancel)
                .addGap(44, 44, 44)
                .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblParkingName, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCurrentCapacity, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rdoSingle)
                    .addComponent(rdoMultiple))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cboArea, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboVehicleType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtPrefix, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spnStartNumber, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(spnQuantity, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 51, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancel)
                    .addComponent(btnAdd))
                .addGap(22, 22, 22))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void rdoSingleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoSingleActionPerformed
        updateMode();
    }//GEN-LAST:event_rdoSingleActionPerformed

    private void rdoMultipleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rdoMultipleActionPerformed
        updateMode();
    }//GEN-LAST:event_rdoMultipleActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        dispose();
    }//GEN-LAST:event_btnCancelActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        String area = Objects.toString(cboArea.getEditor().getItem(), "").strip();
        String prefix = txtPrefix.getText().strip().toUpperCase(Locale.ROOT);
        if (area.isBlank() || area.length() > 50) {
            showWarning("Nhập tên khu vực từ 1 đến 50 ký tự.");
            cboArea.requestFocusInWindow();
            return;
        }
        if (prefix.isBlank() || prefix.matches(".*\\s.*")) {
            showWarning("Nhập tiền tố mã không chứa khoảng trắng, ví dụ A hoặc B.");
            txtPrefix.requestFocusInWindow();
            return;
        }

        boolean multiple = rdoMultiple.isSelected();
        try {
            spnStartNumber.commitEdit();
            if (multiple) spnQuantity.commitEdit();
        } catch (java.text.ParseException ex) {
            showWarning("Số bắt đầu phải từ 1 trở lên. Khi thêm nhiều, số lượng từ 2 đến 1000.");
            return;
        }
        int start = (Integer) spnStartNumber.getValue();
        int quantity = multiple ? (Integer) spnQuantity.getValue() : 1;
        if (start > Integer.MAX_VALUE - (quantity - 1)) {
            showWarning("Số cuối của dãy vượt giới hạn. Hãy giảm số bắt đầu.");
            return;
        }
        String first = slotCode(prefix, start);
        String last = slotCode(prefix, start + (quantity - 1));
        if (last.length() > 20) {
            showWarning("Mỗi mã vị trí chỉ được dài tối đa 20 ký tự.");
            return;
        }
        int index = cboVehicleType.getSelectedIndex();
        if (index < 0) {
            showWarning("Vui lòng chọn loại xe.");
            return;
        }
        Integer vehicleId = vehicleIds.get(index);
        String range = multiple ? first + " đến " + last : first;
        String message = "Thêm " + quantity + " vị trí (" + range + ") vào " + area
                + "?\nLoại xe: " + cboVehicleType.getSelectedItem();
        if (JOptionPane.showConfirmDialog(this, message, "Xác nhận thêm vị trí",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        // Chạy lệnh SQL ở luồng nền để giao diện vẫn phản hồi khi thêm nhiều chỗ.
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        btnAdd.setText("Đang lưu");
        for (java.awt.Component c : getContentPane().getComponents()) c.setEnabled(false);
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws SQLException {
                return saveSlots(area, prefix, start, quantity, vehicleId);
            }

            @Override
            protected void done() {
                setDefaultCloseOperation(DISPOSE_ON_CLOSE);
                for (java.awt.Component c : getContentPane().getComponents()) c.setEnabled(true);
                updateMode();
                try {
                    capacityAfterSave = get();
                    lblCurrentCapacity.setText(capacityAfterSave + " vị trí hiện có");
                    JOptionPane.showMessageDialog(AddSlotDialog.this,
                            "Đã thêm " + range + ".\nSức chứa mới: " + capacityAfterSave + " vị trí.",
                            "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                } catch (java.util.concurrent.ExecutionException ex) {
                    showWarning("Không thể thêm vị trí. " + ex.getCause().getMessage());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    showWarning("Quá trình lưu bị gián đoạn. Hãy kiểm tra lại danh sách vị trí.");
                }
            }
        }.execute();
    }//GEN-LAST:event_btnAddActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new AddSlotDialog().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnCancel;
    private javax.swing.JComboBox<String> cboArea;
    private javax.swing.JComboBox<String> cboVehicleType;
    private javax.swing.ButtonGroup groupMode;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JLabel lblCurrentCapacity;
    private javax.swing.JLabel lblParkingName;
    private javax.swing.JRadioButton rdoMultiple;
    private javax.swing.JRadioButton rdoSingle;
    private javax.swing.JSpinner spnQuantity;
    private javax.swing.JSpinner spnStartNumber;
    private javax.swing.JTextField txtPrefix;
    // End of variables declaration//GEN-END:variables
}
