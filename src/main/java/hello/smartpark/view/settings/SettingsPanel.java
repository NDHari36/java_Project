/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package hello.smartpark.view.settings;

import hello.smartpark.dao.JDBCConnection;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Date;
import java.util.Locale;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SpinnerDateModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author Ạdjfj
 */
public class SettingsPanel extends javax.swing.JPanel {

    /**
     * Creates new form SettingsPanel
     */
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "smartpark";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    private Integer currentParkingLotId = null;
    private boolean rateEditMode = false;
    private DefaultTableModel ratesModel;

    private static final int COL_RATE_ID = 0;
    private static final int COL_VEHICLE_NAME = 1;
    private static final int COL_HOURLY_RATE = 2;
    private static final int COL_LOST_FEE = 3;
    private static final int COL_MIN_HOURS = 4;
    private static final int COL_ACTIVE = 5;
    private static final int COL_ROUNDING = 6;       // Cột kỹ thuật, ẩn trên giao diện
    private static final int COL_VEHICLE_TYPE_ID = 7; // Cột kỹ thuật, ẩn trên giao diện
    
    public SettingsPanel() {
        initComponents();
        configureTimeSpinners();
        initializeRateTable();
        registerActions();

        // Xóa chữ mẫu do GUI Builder tạo.
        txtParkingName.setText("");
        txtAddress.setText("");

        if (!java.beans.Beans.isDesignTime()) {
            loadParkingLot();
            loadRatesData();
        }
    }
    private void configureTimeSpinners() {
        spnOpenTime.setModel(new SpinnerDateModel(
                createSpinnerTime(6, 0), null, null, Calendar.MINUTE));
        spnOpenTime.setEditor(new JSpinner.DateEditor(spnOpenTime, "HH:mm"));

        spnCloseTime.setModel(new SpinnerDateModel(
                createSpinnerTime(22, 0), null, null, Calendar.MINUTE));
        spnCloseTime.setEditor(new JSpinner.DateEditor(spnCloseTime, "HH:mm"));
    }
    
    private Date createSpinnerTime(int hour, int minute) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, 2000);
        calendar.set(Calendar.MONTH, Calendar.JANUARY);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }
    
    private void registerActions() {
        btnSaveInfo.addActionListener(e -> saveParkingInfo());
        btnRestoreInfo.addActionListener(e -> loadParkingLotWithMessage());

        btnAddRate.addActionListener(e -> addRate());
        btnEditRate.addActionListener(e -> enableRateEditing());
        btnSaveRate.addActionListener(e -> saveRateChanges());

        btnBrowseBackup.addActionListener(e -> chooseBackupDirectory());
        btnBackup.addActionListener(e -> backupDatabase());
        btnChooseRestore.addActionListener(e -> chooseRestoreFile());
        btnRestoreDatabase.addActionListener(e -> restoreDatabase());
    }
    
          //THÔNG TIN BÃI XE
    private void loadParkingLot() {
        String sql = "SELECT parking_lot_id, lot_name, address, capacity, "
                + "opening_time, closing_time FROM parking_lots "
                + "ORDER BY parking_lot_id LIMIT 1";

        try (Connection conn = JDBCConnection.getConnection()) {
            if (conn == null) {
                showError("Không thể kết nối database.");
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    currentParkingLotId = rs.getInt("parking_lot_id");
                    txtParkingName.setText(rs.getString("lot_name"));
                    txtAddress.setText(rs.getString("address") == null
                            ? "" : rs.getString("address"));
                    spnCapacity.setValue(rs.getInt("capacity"));

                    Time opening = rs.getTime("opening_time");
                    Time closing = rs.getTime("closing_time");
                    if (opening != null) {
                        spnOpenTime.setValue(createSpinnerTime(
                                opening.toLocalTime().getHour(),
                                opening.toLocalTime().getMinute()));
                    }
                    if (closing != null) {
                        spnCloseTime.setValue(createSpinnerTime(
                                closing.toLocalTime().getHour(),
                                closing.toLocalTime().getMinute()));
                    }
                } else {
                    // Database chưa có bãi xe: giữ form ở trạng thái tạo mới.
                    currentParkingLotId = null;
                    txtParkingName.setText("");
                    txtAddress.setText("");
                    spnCapacity.setValue(100);
                    spnOpenTime.setValue(createSpinnerTime(6, 0));
                    spnCloseTime.setValue(createSpinnerTime(22, 0));
                }
            }
        } catch (SQLException ex) {
            showError("Lỗi tải thông tin bãi xe: " + ex.getMessage());
        }
        
    }
    private void loadParkingLotWithMessage() {
        int answer = JOptionPane.showConfirmDialog(
                this,
                "Khôi phục các ô nhập về thông tin đang lưu trong database?",
                "Khôi phục thông tin bãi xe",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (answer == JOptionPane.YES_OPTION) {
            loadParkingLot();
        }
    }
    
    private void saveParkingInfo() {
        String name = txtParkingName.getText().trim();
        String address = txtAddress.getText().trim();
        int capacity = ((Number) spnCapacity.getValue()).intValue();

        if (name.isEmpty()) {
            showWarning("Vui lòng nhập tên bãi xe.");
            txtParkingName.requestFocus();
            return;
        }
        if (capacity <= 0) {
            showWarning("Sức chứa phải lớn hơn 0.");
            return;
        }

        Time openingTime = getSpinnerTime(spnOpenTime);
        Time closingTime = getSpinnerTime(spnCloseTime);
        if (openingTime.equals(closingTime)) {
            showWarning("Giờ mở cửa và giờ đóng cửa không được trùng nhau.");
            return;
        }

        String updateSql = "UPDATE parking_lots SET lot_name=?, address=?, "
                + "capacity=?, opening_time=?, closing_time=? WHERE parking_lot_id=?";
        String insertSql = "INSERT INTO parking_lots "
                + "(lot_name, address, capacity, opening_time, closing_time, status) "
                + "VALUES (?, ?, ?, ?, ?, 'OPEN')";

        try (Connection conn = JDBCConnection.getConnection()) {
            if (conn == null) {
                showError("Không thể kết nối database.");
                return;
            }

            if (currentParkingLotId == null) {
                try (PreparedStatement ps = conn.prepareStatement(
                        insertSql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                    bindParkingInfo(ps, name, address, capacity, openingTime, closingTime);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            currentParkingLotId = keys.getInt(1);
                        }
                    }
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    bindParkingInfo(ps, name, address, capacity, openingTime, closingTime);
                    ps.setInt(6, currentParkingLotId);
                    int affected = ps.executeUpdate();
                    if (affected == 0) {
                        // Có thể bản ghi đã bị xóa từ một cửa sổ khác.
                        currentParkingLotId = null;
                        showWarning("Không tìm thấy bãi xe đã chọn. Hãy tải lại rồi lưu lại.");
                        loadParkingLot();
                        return;
                    }
                }
            }

            JOptionPane.showMessageDialog(this,
                    "Đã lưu thông tin bãi xe.",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            showError("Lỗi lưu thông tin bãi xe: " + ex.getMessage());
        }
    }
    
    private void bindParkingInfo(PreparedStatement ps, String name,
            String address, int capacity, Time opening, Time closing)
            throws SQLException {
        ps.setString(1, name);
        if (address.isEmpty()) {
            ps.setNull(2, java.sql.Types.VARCHAR);
        } else {
            ps.setString(2, address);
        }
        ps.setInt(3, capacity);
        ps.setTime(4, opening);
        ps.setTime(5, closing);
    }
    
    private Time getSpinnerTime(JSpinner spinner) {
        Date value = (Date) spinner.getValue();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(value);
        LocalTime time = LocalTime.of(
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE), 0);
        return Time.valueOf(time);
    }
    
    //BẢNG GIÁ
    
    private void initializeRateTable() {
        ratesModel = new DefaultTableModel(
                new Object[]{
                    "Mã giá", "Loại xe", "Giá mỗi giờ", "Phí mất vé",
                    "Số giờ tối thiểu", "Trạng thái",
                    "rounding_method", "vehicle_type_id"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return rateEditMode && column >= COL_HOURLY_RATE
                        && column <= COL_ACTIVE;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                switch (column) {
                    case COL_RATE_ID:
                    case COL_MIN_HOURS:
                    case COL_VEHICLE_TYPE_ID:
                        return Integer.class;
                    case COL_HOURLY_RATE:
                    case COL_LOST_FEE:
                        return BigDecimal.class;
                    case COL_ACTIVE:
                        return Boolean.class;
                    default:
                        return String.class;
                }
            }
        };

        tblRates.setModel(ratesModel);
        tblRates.setRowHeight(28);
        tblRates.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblRates.setAutoCreateRowSorter(true);

        // Ẩn hai cột kỹ thuật, nhưng vẫn giữ chúng trong TableModel để cập nhật DB.
        tblRates.getColumnModel().removeColumn(
                tblRates.getColumnModel().getColumn(COL_VEHICLE_TYPE_ID));
        tblRates.getColumnModel().removeColumn(
                tblRates.getColumnModel().getColumn(COL_ROUNDING));

        if (tblRates.getColumnModel().getColumnCount() >= 6) {
            tblRates.getColumnModel().getColumn(0).setPreferredWidth(65);
            tblRates.getColumnModel().getColumn(1).setPreferredWidth(150);
            tblRates.getColumnModel().getColumn(2).setPreferredWidth(130);
            tblRates.getColumnModel().getColumn(3).setPreferredWidth(130);
            tblRates.getColumnModel().getColumn(4).setPreferredWidth(130);
            tblRates.getColumnModel().getColumn(5).setPreferredWidth(110);
        }
    }
    
    private void loadRatesData() {
        String sql = "SELECT pr.rate_id, vt.type_name, pr.hourly_rate, "
                + "pr.lost_ticket_fee, pr.min_billable_hours, pr.is_active, "
                + "pr.rounding_method, pr.vehicle_type_id "
                + "FROM parking_rates pr "
                + "JOIN vehicle_types vt ON vt.vehicle_type_id = pr.vehicle_type_id "
                + "ORDER BY vt.type_name";

        try (Connection conn = JDBCConnection.getConnection()) {
            if (conn == null) {
                showError("Không thể kết nối database.");
                return;
            }

            ratesModel.setRowCount(0);
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ratesModel.addRow(new Object[]{
                        rs.getInt("rate_id"),
                        rs.getString("type_name"),
                        rs.getBigDecimal("hourly_rate"),
                        rs.getBigDecimal("lost_ticket_fee"),
                        rs.getInt("min_billable_hours"),
                        rs.getBoolean("is_active"),
                        rs.getString("rounding_method"),
                        rs.getInt("vehicle_type_id")
                    });
                }
            }
            rateEditMode = false;
            ratesModel.fireTableDataChanged();

        } catch (SQLException ex) {
            showError("Lỗi tải bảng giá: " + ex.getMessage());
        }
    }
    
    private List<VehicleTypeOption> loadAvailableVehicleTypes() throws SQLException {
        List<VehicleTypeOption> result = new ArrayList<>();
        String sql = "SELECT vt.vehicle_type_id, vt.type_name "
                + "FROM vehicle_types vt "
                + "LEFT JOIN parking_rates pr "
                + "ON pr.vehicle_type_id = vt.vehicle_type_id "
                + "WHERE vt.is_active = 1 AND pr.rate_id IS NULL "
                + "ORDER BY vt.type_name";

        try (Connection conn = JDBCConnection.getConnection()) {
            if (conn == null) {
                throw new SQLException("Không thể kết nối database.");
            }
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new VehicleTypeOption(
                            rs.getInt("vehicle_type_id"),
                            rs.getString("type_name")));
                }
            }
        }
        return result;
    }
    
    private void addRate() {
        if (rateEditMode) {
            showWarning("Hãy lưu hoặc hủy chế độ sửa giá trước khi thêm bảng giá mới.");
            return;
        }

        List<VehicleTypeOption> vehicleTypes;
        try {
            vehicleTypes = loadAvailableVehicleTypes();
        } catch (SQLException ex) {
            showError("Lỗi tải loại xe: " + ex.getMessage());
            return;
        }

        if (vehicleTypes.isEmpty()) {
            showWarning("Không còn loại xe chưa có bảng giá. "
                    + "Hãy kiểm tra dữ liệu trong bảng vehicle_types.");
            return;
        }

        JComboBox<VehicleTypeOption> cboType = new JComboBox<>(
                vehicleTypes.toArray(new VehicleTypeOption[0]));
        JTextField txtHourly = new JTextField("5000", 12);
        JTextField txtLostFee = new JTextField("50000", 12);
        JSpinner spnMinHours = new JSpinner(new SpinnerNumberModel(1, 1, 255, 1));
        JComboBox<String> cboRounding = new JComboBox<>(
                new String[]{"ROUND_UP", "PROPORTIONAL"});
        JCheckBox chkActive = new JCheckBox("Đang áp dụng", true);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Loại xe:"));
        form.add(cboType);
        form.add(new JLabel("Giá mỗi giờ (VNĐ):"));
        form.add(txtHourly);
        form.add(new JLabel("Phí mất vé (VNĐ):"));
        form.add(txtLostFee);
        form.add(new JLabel("Số giờ tối thiểu:"));
        form.add(spnMinHours);
        form.add(new JLabel("Cách làm tròn:"));
        form.add(cboRounding);
        form.add(new JLabel("Trạng thái:"));
        form.add(chkActive);

        int answer = JOptionPane.showConfirmDialog(
                this, form, "Thêm bảng giá",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            BigDecimal hourly = parseMoney(txtHourly.getText(), "Giá mỗi giờ");
            BigDecimal lostFee = parseMoney(txtLostFee.getText(), "Phí mất vé");
            int minHours = ((Number) spnMinHours.getValue()).intValue();
            VehicleTypeOption type = (VehicleTypeOption) cboType.getSelectedItem();

            if (type == null) {
                showWarning("Vui lòng chọn loại xe.");
                return;
            }

            String sql = "INSERT INTO parking_rates "
                    + "(vehicle_type_id, hourly_rate, lost_ticket_fee, "
                    + "rounding_method, min_billable_hours, is_active) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

            try (Connection conn = JDBCConnection.getConnection()) {
                if (conn == null) {
                    showError("Không thể kết nối database.");
                    return;
                }
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, type.id);
                    ps.setBigDecimal(2, hourly);
                    ps.setBigDecimal(3, lostFee);
                    ps.setString(4, String.valueOf(cboRounding.getSelectedItem()));
                    ps.setInt(5, minHours);
                    ps.setBoolean(6, chkActive.isSelected());
                    ps.executeUpdate();
                }
            }

            loadRatesData();
            JOptionPane.showMessageDialog(this, "Đã thêm bảng giá.",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Lỗi thêm bảng giá: " + ex.getMessage());
        }
    }
    
    private void enableRateEditing() {
        if (ratesModel.getRowCount() == 0) {
            showWarning("Chưa có bảng giá để sửa.");
            return;
        }
        rateEditMode = true;
        ratesModel.fireTableDataChanged();
        showInfo("Đã bật chế độ sửa. Bạn có thể chỉnh Giá mỗi giờ, Phí mất vé, "
                + "Số giờ tối thiểu và Trạng thái trực tiếp trong bảng. "
                + "Nhấn Lưu giá để ghi thay đổi vào database.");
    }
    
    private void saveRateChanges() {
        // Lấy giá trị cuối cùng nếu người dùng vẫn đang sửa một ô trong JTable.
        if (tblRates.isEditing()
                && !tblRates.getCellEditor().stopCellEditing()) {
            return;
        }

        if (!rateEditMode) {
            showInfo("Hãy nhấn Sửa giá trước, chỉnh dữ liệu trong bảng rồi nhấn Lưu giá.");
            return;
        }
        if (ratesModel.getRowCount() == 0) {
            rateEditMode = false;
            return;
        }

        String sql = "UPDATE parking_rates SET hourly_rate=?, lost_ticket_fee=?, "
                + "min_billable_hours=?, is_active=?, rounding_method=? "
                + "WHERE rate_id=? AND vehicle_type_id=?";

        try (Connection conn = JDBCConnection.getConnection()) {
            if (conn == null) {
                showError("Không thể kết nối database.");
                return;
            }

            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (int row = 0; row < ratesModel.getRowCount(); row++) {
                    BigDecimal hourly = parseMoney(
                            String.valueOf(ratesModel.getValueAt(row, COL_HOURLY_RATE)),
                            "Giá mỗi giờ ở dòng " + (row + 1));
                    BigDecimal lostFee = parseMoney(
                            String.valueOf(ratesModel.getValueAt(row, COL_LOST_FEE)),
                            "Phí mất vé ở dòng " + (row + 1));
                    int minHours = Integer.parseInt(
                            String.valueOf(ratesModel.getValueAt(row, COL_MIN_HOURS)));
                    if (minHours < 1 || minHours > 255) {
                        throw new NumberFormatException(
                                "Số giờ tối thiểu ở dòng " + (row + 1)
                                + " phải từ 1 đến 255.");
                    }

                    boolean active = Boolean.TRUE.equals(
                            ratesModel.getValueAt(row, COL_ACTIVE));
                    String rounding = String.valueOf(
                            ratesModel.getValueAt(row, COL_ROUNDING));
                    int rateId = ((Number) ratesModel.getValueAt(row, COL_RATE_ID)).intValue();
                    int vehicleTypeId = ((Number) ratesModel.getValueAt(
                            row, COL_VEHICLE_TYPE_ID)).intValue();

                    ps.setBigDecimal(1, hourly);
                    ps.setBigDecimal(2, lostFee);
                    ps.setInt(3, minHours);
                    ps.setBoolean(4, active);
                    ps.setString(5, rounding);
                    ps.setInt(6, rateId);
                    ps.setInt(7, vehicleTypeId);
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }

            rateEditMode = false;
            loadRatesData();
            JOptionPane.showMessageDialog(this, "Đã lưu các thay đổi bảng giá.",
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            showWarning(ex.getMessage());
        } catch (SQLException ex) {
            showError("Lỗi lưu bảng giá: " + ex.getMessage());
        } catch (Exception ex) {
            showError("Không thể lưu bảng giá: " + ex.getMessage());
        }
    }
    
    private BigDecimal parseMoney(String raw, String fieldName) {
        try {
            String normalized = raw.trim().replace(" ", "").replace(",", ".");
            BigDecimal value = new BigDecimal(normalized);
            if (value.signum() < 0) {
                throw new NumberFormatException(fieldName + " không được âm.");
            }
            return value.setScale(2, java.math.RoundingMode.HALF_UP);
        } catch (NumberFormatException ex) {
            if (ex.getMessage() != null && ex.getMessage().contains("không được âm")) {
                throw ex;
            }
            throw new NumberFormatException(fieldName + " không hợp lệ.");
        }
    }
    
    private static class VehicleTypeOption {
        private final int id;
        private final String name;

        VehicleTypeOption(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
    
    //SAO LƯU / KHÔI PHỤC
    private void chooseBackupDirectory() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn thư mục lưu bản sao lưu");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txtBackupPath.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void chooseRestoreFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn file backup SQL");
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setFileFilter(new FileNameExtensionFilter("SQL backup (*.sql)", "sql"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txtRestorePath.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }
    
    private void backupDatabase() {
        String directoryText = txtBackupPath.getText().trim();
        if (directoryText.isEmpty()) {
            showWarning("Vui lòng chọn thư mục lưu backup.");
            return;
        }

        File directory = new File(directoryText);
        if (!directory.isDirectory()) {
            showWarning("Thư mục lưu backup không tồn tại hoặc không hợp lệ.");
            return;
        }

        String timestamp = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss")
                .format(new Date());
        File output = new File(directory, "smartpark_backup_" + timestamp + ".sql");

        setBackupButtonsEnabled(false);
        try {
            runDatabaseDump(output);
            JOptionPane.showMessageDialog(this,
                    "Sao lưu thành công!\nFile: " + output.getAbsolutePath(),
                    "Sao lưu dữ liệu", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showError("Sao lưu thất bại: " + ex.getMessage());
        } finally {
            setBackupButtonsEnabled(true);
        }
    }
    
    private void restoreDatabase() {
        String fileText = txtRestorePath.getText().trim();
        if (fileText.isEmpty()) {
            showWarning("Vui lòng chọn file SQL cần khôi phục.");
            return;
        }

        File source = new File(fileText);
        if (!source.isFile() || !source.getName().toLowerCase(Locale.ROOT).endsWith(".sql")) {
            showWarning("File khôi phục không tồn tại hoặc không phải file .sql.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Khôi phục sẽ ghi đè các bảng/dữ liệu tương ứng trong database smartpark.\n"
                + "Ứng dụng sẽ tạo một bản sao lưu an toàn trước khi khôi phục.\n\n"
                + "Bạn có chắc chắn muốn tiếp tục?",
                "Xác nhận khôi phục database",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        setBackupButtonsEnabled(false);
        try {
            String timestamp = new java.text.SimpleDateFormat("yyyyMMdd_HHmmss")
                    .format(new Date());
            File safetyBackup = new File(source.getParentFile(),
                    "smartpark_before_restore_" + timestamp + ".sql");

            // Không khôi phục nếu chưa sao lưu được dữ liệu hiện tại.
            runDatabaseDump(safetyBackup);
            runDatabaseRestore(source);

            loadParkingLot();
            loadRatesData();

            JOptionPane.showMessageDialog(this,
                    "Khôi phục database thành công.\n"
                    + "Bản backup an toàn trước khi khôi phục: "
                    + safetyBackup.getAbsolutePath(),
                    "Khôi phục dữ liệu", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            showError("Khôi phục thất bại: " + ex.getMessage());
        } finally {
            setBackupButtonsEnabled(true);
        }
    }
    
    private void setBackupButtonsEnabled(boolean enabled) {
        btnBackup.setEnabled(enabled);
        btnRestoreDatabase.setEnabled(enabled);
        btnBrowseBackup.setEnabled(enabled);
        btnChooseRestore.setEnabled(enabled);
    }
    
    private void runDatabaseDump(File outputFile) throws IOException, InterruptedException {
        File dumpExecutable = findMysqlExecutable("mysqldump.exe", "mysqldump");
        if (dumpExecutable == null) {
            throw new IOException("Không tìm thấy mysqldump.exe. Hãy thêm thư mục MySQL/bin "
                    + "(hoặc XAMPP/mysql/bin) vào PATH của Windows rồi mở lại ứng dụng.");
        }

        Path parent = outputFile.toPath().toAbsolutePath().getParent();
        if (parent == null || !Files.isDirectory(parent)) {
            throw new IOException("Thư mục đích backup không tồn tại.");
        }

        List<String> command = new ArrayList<>();
        command.add(dumpExecutable.getAbsolutePath());
        command.add("--host=" + DB_HOST);
        command.add("--port=" + DB_PORT);
        command.add("--user=" + DB_USER);
        command.add("--default-character-set=utf8mb4");
        command.add("--single-transaction");
        command.add("--routines");
        command.add("--triggers");
        command.add("--events");
        command.add("--databases");
        command.add(DB_NAME);
        command.add("--result-file=" + outputFile.getAbsolutePath());

        File logFile = File.createTempFile("smartpark_dump_", ".log");
        try {
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            builder.redirectOutput(logFile);
            if (!DB_PASSWORD.isEmpty()) {
                builder.environment().put("MYSQL_PWD", DB_PASSWORD);
            }

            int exitCode = builder.start().waitFor();
            String log = Files.readString(logFile.toPath());
            if (exitCode != 0 || !outputFile.isFile() || outputFile.length() == 0) {
                throw new IOException("mysqldump trả mã " + exitCode + ". " + log);
            }
        } finally {
            Files.deleteIfExists(logFile.toPath());
        }
    }
    
    private void runDatabaseRestore(File sqlFile) throws IOException, InterruptedException {
        File mysqlExecutable = findMysqlExecutable("mysql.exe", "mysql");
        if (mysqlExecutable == null) {
            throw new IOException("Không tìm thấy mysql.exe. Hãy thêm thư mục MySQL/bin "
                    + "(hoặc XAMPP/mysql/bin) vào PATH của Windows rồi mở lại ứng dụng.");
        }

        List<String> command = new ArrayList<>();
        command.add(mysqlExecutable.getAbsolutePath());
        command.add("--host=" + DB_HOST);
        command.add("--port=" + DB_PORT);
        command.add("--user=" + DB_USER);
        command.add("--default-character-set=utf8mb4");

        File logFile = File.createTempFile("smartpark_restore_", ".log");
        try {
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            builder.redirectInput(sqlFile);
            builder.redirectOutput(logFile);
            if (!DB_PASSWORD.isEmpty()) {
                builder.environment().put("MYSQL_PWD", DB_PASSWORD);
            }

            int exitCode = builder.start().waitFor();
            String log = Files.readString(logFile.toPath());
            if (exitCode != 0) {
                throw new IOException("mysql trả mã " + exitCode + ". " + log);
            }
        } finally {
            Files.deleteIfExists(logFile.toPath());
        }
    }
    
    private File findMysqlExecutable(String windowsName, String commandName) {
        String pathValue = System.getenv("PATH");
        if (pathValue != null) {
            for (String folder : pathValue.split(java.util.regex.Pattern.quote(File.pathSeparator))) {
                if (folder == null || folder.isBlank()) {
                    continue;
                }
                File candidate = new File(folder, windowsName);
                if (candidate.isFile()) {
                    return candidate;
                }
                candidate = new File(folder, commandName);
                if (candidate.isFile()) {
                    return candidate;
                }
            }
        }

        String[] commonLocations = {
            "C:\\xampp\\mysql\\bin",
            "D:\\xampp\\mysql\\bin",
            "C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin",
            "C:\\Program Files\\MySQL\\MySQL Server 8.4\\bin",
            "D:\\Program Files\\MySQL\\MySQL Server 8.0\\bin",
            "D:\\Program Files\\MySQL\\MySQL Server 8.4\\bin"
        };

        for (String folder : commonLocations) {
            File candidate = new File(folder, windowsName);
            if (candidate.isFile()) {
                return candidate;
            }
            candidate = new File(folder, commandName);
            if (candidate.isFile()) {
                return candidate;
            }
        }
        return null;
    }
    
    // Tien ich
    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Thông báo", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message,
                "Thông báo", JOptionPane.INFORMATION_MESSAGE);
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
        tabSetting = new javax.swing.JTabbedPane();
        jpanel5 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txtAddress = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtParkingName = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        spnCapacity = new javax.swing.JSpinner();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        spnOpenTime = new javax.swing.JSpinner();
        jLabel7 = new javax.swing.JLabel();
        spnCloseTime = new javax.swing.JSpinner();
        btnSaveInfo = new javax.swing.JButton();
        btnRestoreInfo = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRates = new javax.swing.JTable();
        btnAddRate = new javax.swing.JButton();
        btnEditRate = new javax.swing.JButton();
        btnSaveRate = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        txtBackupPath = new javax.swing.JTextField();
        btnBrowseBackup = new javax.swing.JButton();
        btnBackup = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        txtRestorePath = new javax.swing.JTextField();
        btnChooseRestore = new javax.swing.JButton();
        btnRestoreDatabase = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();

        jLabel1.setBackground(new java.awt.Color(204, 255, 255));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel1.setText("\tCÀI ĐẶT HỆ THỐNG");

        tabSetting.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Tên bãi xe:");

        txtAddress.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtAddress.setText("jTextField1");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("Địa chỉ:");

        txtParkingName.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtParkingName.setText("jTextField1");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setText("Sức chứa tối đa:");

        spnCapacity.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spnCapacity.setModel(new javax.swing.SpinnerNumberModel(100, 1, 100000, 1));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("Giờ hoạt động:");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setText("xe");

        spnOpenTime.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spnOpenTime.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.HOUR_OF_DAY));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setText("Đến");

        spnCloseTime.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spnCloseTime.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.HOUR_OF_DAY));

        btnSaveInfo.setBackground(new java.awt.Color(102, 204, 255));
        btnSaveInfo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnSaveInfo.setText("Lưu thay đổi");

        btnRestoreInfo.setBackground(new java.awt.Color(204, 204, 204));
        btnRestoreInfo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnRestoreInfo.setText("Khôi phục");

        javax.swing.GroupLayout jpanel5Layout = new javax.swing.GroupLayout(jpanel5);
        jpanel5.setLayout(jpanel5Layout);
        jpanel5Layout.setHorizontalGroup(
            jpanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpanel5Layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addGroup(jpanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(jLabel2)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5))
                .addGap(44, 44, 44)
                .addGroup(jpanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jpanel5Layout.createSequentialGroup()
                        .addComponent(spnCapacity, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel6))
                    .addComponent(txtParkingName, javax.swing.GroupLayout.PREFERRED_SIZE, 241, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtAddress, javax.swing.GroupLayout.PREFERRED_SIZE, 241, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jpanel5Layout.createSequentialGroup()
                        .addGroup(jpanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jpanel5Layout.createSequentialGroup()
                                .addComponent(spnOpenTime, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel7))
                            .addComponent(btnSaveInfo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(jpanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jpanel5Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(spnCloseTime, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jpanel5Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 47, Short.MAX_VALUE)
                                .addComponent(btnRestoreInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(585, Short.MAX_VALUE))
        );
        jpanel5Layout.setVerticalGroup(
            jpanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jpanel5Layout.createSequentialGroup()
                .addGap(78, 78, 78)
                .addGroup(jpanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtParkingName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addGap(18, 18, 18)
                .addGroup(jpanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtAddress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(31, 31, 31)
                .addGroup(jpanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(spnCapacity, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addGap(27, 27, 27)
                .addGroup(jpanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(spnOpenTime, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7)
                    .addComponent(spnCloseTime, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(54, 54, 54)
                .addGroup(jpanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSaveInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnRestoreInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(207, Short.MAX_VALUE))
        );

        tabSetting.addTab("Thông tin bãi xe", jpanel5);

        jScrollPane1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        tblRates.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Mã giá", "Loại xe", "Giá mỗi giờ", "Phí mất vé", "Số giờ tối thiểu", "Trạng thái"
            }
        ));
        jScrollPane1.setViewportView(tblRates);

        btnAddRate.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnAddRate.setText("Thêm giá");

        btnEditRate.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnEditRate.setText("Sửa giá");

        btnSaveRate.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnSaveRate.setText("Lưu giá");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(289, 289, 289)
                .addComponent(btnAddRate)
                .addGap(129, 129, 129)
                .addComponent(btnEditRate)
                .addGap(131, 131, 131)
                .addComponent(btnSaveRate)
                .addContainerGap(313, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 480, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 20, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddRate)
                    .addComponent(btnEditRate)
                    .addComponent(btnSaveRate))
                .addGap(21, 21, 21))
        );

        tabSetting.addTab("Bảng gía chung", jPanel1);

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setText("Đường dẫn lưu:");

        txtBackupPath.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBackupPath.addActionListener(this::txtBackupPathActionPerformed);

        btnBrowseBackup.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnBrowseBackup.setText("Chọn thư mục");

        btnBackup.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnBackup.setText("Sao lưu dữ liệu");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel9.setText("File cần khôi phục:");

        txtRestorePath.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        btnChooseRestore.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnChooseRestore.setText("Chọn file");

        btnRestoreDatabase.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnRestoreDatabase.setText("Khôi phục dữ liệu");

        jPanel4.setBackground(new java.awt.Color(204, 204, 204));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 23, Short.MAX_VALUE)
        );

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 102, 0));
        jLabel10.setText("!!Lưu ý: Khôi phục dữ liệu có thể ghi đè dữ liệu hiện tại. Hãy sao lưu trước khi thực hiện.");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 1009, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel8)
                            .addComponent(jLabel9))
                        .addGap(43, 43, 43)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtBackupPath, javax.swing.GroupLayout.DEFAULT_SIZE, 446, Short.MAX_VALUE)
                            .addComponent(txtRestorePath))
                        .addGap(96, 96, 96)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnChooseRestore)
                            .addComponent(btnRestoreDatabase)
                            .addComponent(btnBackup)
                            .addComponent(btnBrowseBackup))))
                .addContainerGap(98, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(49, 49, 49)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtBackupPath, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBrowseBackup))
                .addGap(35, 35, 35)
                .addComponent(btnBackup)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 74, Short.MAX_VALUE)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(73, 73, 73)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtRestorePath, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnChooseRestore))
                .addGap(31, 31, 31)
                .addComponent(btnRestoreDatabase)
                .addGap(112, 112, 112)
                .addComponent(jLabel10)
                .addGap(30, 30, 30))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        tabSetting.addTab("Sao lưu dữ liệu", jPanel2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(tabSetting, javax.swing.GroupLayout.DEFAULT_SIZE, 1150, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(tabSetting)
                .addGap(12, 12, 12))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtBackupPathActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBackupPathActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBackupPathActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddRate;
    private javax.swing.JButton btnBackup;
    private javax.swing.JButton btnBrowseBackup;
    private javax.swing.JButton btnChooseRestore;
    private javax.swing.JButton btnEditRate;
    private javax.swing.JButton btnRestoreDatabase;
    private javax.swing.JButton btnRestoreInfo;
    private javax.swing.JButton btnSaveInfo;
    private javax.swing.JButton btnSaveRate;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel jpanel5;
    private javax.swing.JSpinner spnCapacity;
    private javax.swing.JSpinner spnCloseTime;
    private javax.swing.JSpinner spnOpenTime;
    private javax.swing.JTabbedPane tabSetting;
    private javax.swing.JTable tblRates;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JTextField txtBackupPath;
    private javax.swing.JTextField txtParkingName;
    private javax.swing.JTextField txtRestorePath;
    // End of variables declaration//GEN-END:variables
}
