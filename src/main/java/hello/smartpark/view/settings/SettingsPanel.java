/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package hello.smartpark.view.settings;

import hello.smartpark.dao.SettingsDAO;
import hello.smartpark.util.DatabaseBackup;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.nio.file.Path;
import java.sql.SQLException;
import java.sql.Time;
import java.text.ParseException;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
/**
 *
 * @author Ạdjfj
 */
public class SettingsPanel extends javax.swing.JPanel {

    /**
     * Creates new form SettingsPanel
     */
    private final SettingsDAO dao = new SettingsDAO();
    private Integer currentParkingLotId;
    private boolean dataLoaded;
    private boolean busy;
    
    public SettingsPanel() {
        initComponents();
        configureTime(spnOpenTime);
        configureTime(spnCloseTime);
        txtParkingName.setText("");
        txtAddress.setText("");
        lblCapicity.setText("—");
        if (!java.beans.Beans.isDesignTime()) loadParkingLot();
        
    }
    private void configureTime(JSpinner spinner) {
        spinner.setModel(new SpinnerDateModel(new Date(), null, null, Calendar.MINUTE));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "HH:mm");
        editor.getFormat().setLenient(false);
        editor.getTextField().setFocusLostBehavior(JFormattedTextField.PERSIST);
        spinner.setEditor(editor);
    }
    
    private Time readTime(JSpinner spinner) throws ParseException {
        String text = ((JSpinner.DateEditor) spinner.getEditor()).getTextField().getText();
        if (!text.matches("([01][0-9]|2[0-3]):[0-5][0-9]")) {
            throw new ParseException("Giờ không hợp lệ", 0);
        }
        spinner.commitEdit();
        Date date = (Date) spinner.getValue();
        LocalTime time = new Time(date.getTime()).toLocalTime();
        return Time.valueOf(time.withSecond(0));
    }
    
    private void setTime(JSpinner spinner, Time time) {
        Date value = new Date(time.getTime());
        spinner.setValue(value);
        // Xóa cả phần nhập sai chưa được ghi vào model khi người dùng nhấn Khôi phục.
        ((JSpinner.DateEditor) spinner.getEditor()).getTextField().setValue(value);
    }
    
    private void loadParkingLot() {
        try {
            SettingsDAO.ParkingInfo lot = dao.load();
            currentParkingLotId = lot.id();
            txtParkingName.setText(lot.name());
            txtAddress.setText(lot.address());
            lblCapicity.setText(lot.capacity() + " vị trí");
            setTime(spnOpenTime, lot.opening());
            setTime(spnCloseTime, lot.closing());
            dataLoaded = true;
        } catch (SQLException ex) {
            dataLoaded = false;
            currentParkingLotId = null;
            lblCapicity.setText("—");
            message("Không tải được thông tin bãi xe. " + ex.getMessage());
        }
        updateButtons();
    }
    
    private void updateButtons() {
        btnAddSlot.setEnabled(!busy && dataLoaded && currentParkingLotId != null);
        btnSaveInfo.setEnabled(!busy && dataLoaded);
        btnRestoreInfo.setEnabled(!busy);
        btnBackup.setEnabled(!busy);
        btnRestoreDatabase.setEnabled(!busy);
        btnBrowseBackup.setEnabled(!busy);
        btnChooseRestore.setEnabled(!busy);
    }
    
    private void message(String text) {
        JOptionPane.showMessageDialog(this, text);
    }

    private boolean confirm(String text) {
        return JOptionPane.showConfirmDialog(this, text, "Xác nhận",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }
    
    // Sao lưu và khôi phục dùng chung một tác vụ nền để không treo giao diện.
    private void runDatabaseTask(File file, boolean restore) {
        busy = true;
        updateButtons();
        tabSetting.setEnabledAt(0, false);
        JButton button = restore ? btnRestoreDatabase : btnBackup;
        String label = button.getText();
        button.setText(restore ? "Đang khôi phục…" : "Đang sao lưu…");
        new SwingWorker<Path, Void>() {
            @Override
            protected Path doInBackground() throws Exception {
                return restore ? DatabaseBackup.restore(file.toPath())
                               : DatabaseBackup.backup(file.toPath());
            }

            @Override
            protected void done() {
                try {
                    Path result = get();
                    if (restore) loadParkingLot();
                    message((restore ? "Đã khôi phục. Bản trước khi khôi phục nằm ở\n"
                                     : "Đã sao lưu vào\n") + result);
                } catch (ExecutionException ex) {
                    if (restore) {
                        dataLoaded = false;
                        lblCapicity.setText("—");
                    }
                    message(ex.getCause().getMessage()
                            + (restore ? "\nKiểm tra dữ liệu rồi nhấn Khôi phục ở tab Thông tin bãi xe để tải lại." : ""));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    message("Tác vụ bị gián đoạn. Hãy kiểm tra lại dữ liệu.");
                } finally {
                    button.setText(label);
                    tabSetting.setEnabledAt(0, true);
                    busy = false;
                    updateButtons();
                }
            }
        }.execute();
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
        jLabel5 = new javax.swing.JLabel();
        spnOpenTime = new javax.swing.JSpinner();
        jLabel7 = new javax.swing.JLabel();
        spnCloseTime = new javax.swing.JSpinner();
        btnSaveInfo = new javax.swing.JButton();
        btnRestoreInfo = new javax.swing.JButton();
        btnAddSlot = new javax.swing.JButton();
        lblCapicity = new javax.swing.JLabel();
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

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("Giờ hoạt động:");

        spnOpenTime.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spnOpenTime.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.HOUR_OF_DAY));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setText("Đến");

        spnCloseTime.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spnCloseTime.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.HOUR_OF_DAY));

        btnSaveInfo.setBackground(new java.awt.Color(102, 204, 255));
        btnSaveInfo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnSaveInfo.setText("Lưu thay đổi");
        btnSaveInfo.addActionListener(this::btnSaveInfoActionPerformed);

        btnRestoreInfo.setBackground(new java.awt.Color(204, 204, 204));
        btnRestoreInfo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnRestoreInfo.setText("Khôi phục");
        btnRestoreInfo.addActionListener(this::btnRestoreInfoActionPerformed);

        btnAddSlot.setBackground(new java.awt.Color(255, 255, 102));
        btnAddSlot.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnAddSlot.setText("Thêm vị trí");
        btnAddSlot.addActionListener(this::btnAddSlotActionPerformed);

        lblCapicity.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblCapicity.setText("jLabel6");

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
                                .addComponent(btnRestoreInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jpanel5Layout.createSequentialGroup()
                        .addGroup(jpanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jpanel5Layout.createSequentialGroup()
                                .addComponent(lblCapicity, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(34, 34, 34)
                                .addComponent(btnAddSlot))
                            .addComponent(txtParkingName, javax.swing.GroupLayout.PREFERRED_SIZE, 241, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtAddress, javax.swing.GroupLayout.PREFERRED_SIZE, 241, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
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
                    .addComponent(btnAddSlot)
                    .addComponent(lblCapicity, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE))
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
                .addContainerGap(206, Short.MAX_VALUE))
        );

        tabSetting.addTab("Thông tin bãi xe", jpanel5);

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setText("Đường dẫn lưu:");

        txtBackupPath.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBackupPath.addActionListener(this::txtBackupPathActionPerformed);

        btnBrowseBackup.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnBrowseBackup.setText("Chọn thư mục");
        btnBrowseBackup.addActionListener(this::btnBrowseBackupActionPerformed);

        btnBackup.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnBackup.setText("Sao lưu dữ liệu");
        btnBackup.addActionListener(this::btnBackupActionPerformed);

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel9.setText("File cần khôi phục:");

        txtRestorePath.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        btnChooseRestore.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnChooseRestore.setText("Chọn file");
        btnChooseRestore.addActionListener(this::btnChooseRestoreActionPerformed);

        btnRestoreDatabase.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnRestoreDatabase.setText("Khôi phục dữ liệu");
        btnRestoreDatabase.addActionListener(this::btnRestoreDatabaseActionPerformed);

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
            .addComponent(tabSetting)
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
        btnBackup.requestFocusInWindow();
    }//GEN-LAST:event_txtBackupPathActionPerformed

    private void btnAddSlotActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddSlotActionPerformed
        if (currentParkingLotId == null || busy) return;
        AddSlotDialog form = new AddSlotDialog(
                SwingUtilities.getWindowAncestor(this), currentParkingLotId);
        busy = true;
        updateButtons();
        form.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                busy = false;
                updateButtons();
                Integer capacity = form.getCapacityAfterSave();
                if (capacity != null) {
                    // Không làm mất tên, địa chỉ hay giờ người dùng đang sửa.
                    lblCapicity.setText(capacity + " vị trí");
                    firePropertyChange("slotAdded", null, currentParkingLotId);
                }
            }
        });
        form.setVisible(true);
    }//GEN-LAST:event_btnAddSlotActionPerformed

    private void btnSaveInfoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveInfoActionPerformed
        String name = txtParkingName.getText().strip();
        String address = txtAddress.getText().strip();
        if (name.isEmpty() || name.length() > 100) {
            message("Tên bãi xe phải có từ 1 đến 100 ký tự.");
            txtParkingName.requestFocusInWindow();
            return;
        }
        if (address.length() > 255) {
            message("Địa chỉ không được dài quá 255 ký tự.");
            txtAddress.requestFocusInWindow();
            return;
        }
        try {
            Time opening = readTime(spnOpenTime);
            Time closing = readTime(spnCloseTime);
            if (opening.equals(closing)) {
                message("Giờ mở cửa và đóng cửa không được trùng nhau.");
                return;
            }
            dao.save(currentParkingLotId, name, address, opening, closing);
            loadParkingLot();
            if (dataLoaded) message("Đã lưu thông tin bãi xe.");
        } catch (ParseException ex) {
            message("Hãy nhập giờ theo định dạng HH:mm, ví dụ 06:30.");
        } catch (SQLException ex) {
            message("Không lưu được thông tin bãi xe. " + ex.getMessage());
        }
    }//GEN-LAST:event_btnSaveInfoActionPerformed

    private void btnRestoreInfoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRestoreInfoActionPerformed
        if (confirm("Bỏ thay đổi chưa lưu và tải lại thông tin bãi xe?")) {
            loadParkingLot();
        }
    }//GEN-LAST:event_btnRestoreInfoActionPerformed

    private void btnBrowseBackupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBrowseBackupActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn thư mục lưu bản sao");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txtBackupPath.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }//GEN-LAST:event_btnBrowseBackupActionPerformed

    private void btnBackupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackupActionPerformed
        File directory = new File(txtBackupPath.getText().strip());
        if (!directory.isDirectory()) {
            message("Hãy chọn thư mục lưu hợp lệ.");
            return;
        }
        runDatabaseTask(directory, false);
    }//GEN-LAST:event_btnBackupActionPerformed

    private void btnChooseRestoreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChooseRestoreActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn bản sao lưu SmartPark");
        chooser.setFileFilter(new FileNameExtensionFilter("Tệp SQL (*.sql)", "sql"));
        chooser.setAcceptAllFileFilterUsed(false);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txtRestorePath.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }//GEN-LAST:event_btnChooseRestoreActionPerformed

    private void btnRestoreDatabaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRestoreDatabaseActionPerformed
        File source = new File(txtRestorePath.getText().strip());
        if (!source.isFile() || !source.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".sql")) {
            message("Hãy chọn file sao lưu .sql.");
            return;
        }
        if (confirm("Khôi phục có thể ghi đè dữ liệu SmartPark và bỏ thay đổi chưa lưu.\n"
                + "Chỉ dùng bản sao đáng tin cậy. Hãy tạm ngừng các thao tác ghi khác.\n"
                + "Bản sao an toàn sẽ được lưu cùng thư mục trước khi khôi phục.\n"
                + "Tiếp tục với file sau?\n" + source.getAbsolutePath())) {
            runDatabaseTask(source, true);
        }
    }//GEN-LAST:event_btnRestoreDatabaseActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddSlot;
    private javax.swing.JButton btnBackup;
    private javax.swing.JButton btnBrowseBackup;
    private javax.swing.JButton btnChooseRestore;
    private javax.swing.JButton btnRestoreDatabase;
    private javax.swing.JButton btnRestoreInfo;
    private javax.swing.JButton btnSaveInfo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jpanel5;
    private javax.swing.JLabel lblCapicity;
    private javax.swing.JSpinner spnCloseTime;
    private javax.swing.JSpinner spnOpenTime;
    private javax.swing.JTabbedPane tabSetting;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JTextField txtBackupPath;
    private javax.swing.JTextField txtParkingName;
    private javax.swing.JTextField txtRestorePath;
    // End of variables declaration//GEN-END:variables
}
