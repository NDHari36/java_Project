/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package hello.smartpark.view.history;
import hello.smartpark.dao.JDBCConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author Ạdjfj
 */
public class ActivityHistoryPanel extends javax.swing.JPanel {

    /**
     * Creates new form ActivityHistoryPanel
     */
    public ActivityHistoryPanel() {
        initComponents();

        tblActivity.setModel(new DefaultTableModel(
            new Object[][]{},
            new String[]{
                "Thời gian",
                "Người thực hiện",
                "Chi tiết hoạt động"
            }
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });


        tblActivity.setAutoCreateRowSorter(true);


        Calendar firstDay = Calendar.getInstance();
        firstDay.set(Calendar.DAY_OF_MONTH, 1);

        dateFrom.setDate(firstDay.getTime());
        dateTo.setDate(new Date());


        if (!java.beans.Beans.isDesignTime()) {
            loadActivityData(dateFrom.getDate(), dateTo.getDate());
        }
    }
    
    private Calendar startOfDay(Date date) {

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);

        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        return calendar;
    }
    
    private void loadActivityData(Date fromDate, Date toDate) {

    // Xóa dữ liệu cũ trên bảng
        DefaultTableModel model =
                (DefaultTableModel) tblActivity.getModel();

        model.setRowCount(0);

        // Chuyển ngày bắt đầu về 00:00:00
        Calendar from = startOfDay(fromDate);

        // Chuyển ngày kết thúc sang ngày tiếp theo 00:00:00
        Calendar to = startOfDay(toDate);
        to.add(Calendar.DAY_OF_MONTH, 1);

        String sql = """
            SELECT log_id, created_at, actor_name,
                   action_type, entity_type, entity_id, description
            FROM activity_logs
            WHERE created_at >= ?
              AND created_at < ?
            ORDER BY created_at DESC, log_id DESC
            """;

        try (Connection conn = JDBCConnection.getConnection()) {

            if (conn == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "Không thể kết nối database!"
                );
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                // Truyền ngày bắt đầu và ngày kết thúc
                ps.setTimestamp(
                    1,
                    new Timestamp(from.getTimeInMillis())
                );

                ps.setTimestamp(
                    2,
                    new Timestamp(to.getTimeInMillis())
                );

                try (ResultSet rs = ps.executeQuery()) {

                    SimpleDateFormat sdf =
                            new SimpleDateFormat("dd/MM/yyyy HH:mm");

                    while (rs.next()) {

                        // Lấy thời gian
                        Timestamp createdAt =
                                rs.getTimestamp("created_at");

                        String time = createdAt == null
                                ? ""
                                : sdf.format(createdAt);

                        // Lấy người thực hiện
                        String actorName =
                                rs.getString("actor_name");

                        // Lấy nội dung hoạt động
                        String description =
                                rs.getString("description");

                        // Nếu description trống thì lấy action_type
                        if (description == null ||
                                description.trim().isEmpty()) {

                            description =
                                    rs.getString("action_type");

                            String entityType =
                                    rs.getString("entity_type");

                            String entityId =
                                    rs.getString("entity_id");

                            if (entityType != null &&
                                    !entityType.trim().isEmpty()) {
                                description += " - " + entityType;
                            }

                            if (entityId != null &&
                                    !entityId.trim().isEmpty()) {
                                description += " #" + entityId;
                            }
                        }

                        // Thêm dữ liệu vào JTable
                        model.addRow(new Object[]{
                            time,
                            actorName,
                            description
                        });
                    }
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Lỗi tải lịch sử hoạt động: " + e.getMessage()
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
        scrollActivity = new javax.swing.JScrollPane();
        tblActivity = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        dateFrom = new com.toedter.calendar.JDateChooser();
        jLabel3 = new javax.swing.JLabel();
        dateTo = new com.toedter.calendar.JDateChooser();
        btnSearch = new javax.swing.JButton();

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel1.setText("LỊCH SỬ HOẠT ĐỘNG");

        scrollActivity.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        tblActivity.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Thời gian", "Người thực hiện", "Chi tiết hoạt động"
            }
        ));
        tblActivity.setGridColor(new java.awt.Color(220, 227, 237));
        tblActivity.setRowHeight(30);
        tblActivity.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        scrollActivity.setViewportView(tblActivity);

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Từ ngày:");

        dateFrom.setDateFormatString("dd/MM/yyyy");
        dateFrom.setMaximumSize(new java.awt.Dimension(164, 30));
        dateFrom.setPreferredSize(new java.awt.Dimension(164, 30));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("Đến ngày:");

        dateTo.setDateFormatString("dd/MM/yyyy");
        dateTo.setMaximumSize(new java.awt.Dimension(164, 30));
        dateTo.setPreferredSize(new java.awt.Dimension(164, 30));

        btnSearch.setBackground(new java.awt.Color(102, 204, 255));
        btnSearch.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        btnSearch.setText("Xem");
        btnSearch.addActionListener(this::btnSearchActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(dateFrom, javax.swing.GroupLayout.DEFAULT_SIZE, 203, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(35, 35, 35)
                .addComponent(dateTo, javax.swing.GroupLayout.PREFERRED_SIZE, 211, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap(20, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(dateFrom, javax.swing.GroupLayout.DEFAULT_SIZE, 39, Short.MAX_VALUE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(dateTo, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(29, 29, 29))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(scrollActivity, javax.swing.GroupLayout.DEFAULT_SIZE, 1150, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollActivity, javax.swing.GroupLayout.DEFAULT_SIZE, 509, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        Date fromDate = dateFrom.getDate();
        Date toDate = dateTo.getDate();

        // Kiểm tra đã chọn đủ ngày
        if (fromDate == null || toDate == null) {
            JOptionPane.showMessageDialog(
                this,
                "Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc!"
            );
            return;
        }

        // Chuẩn hóa ngày để so sánh, bỏ qua giờ phút giây
        Calendar from = startOfDay(fromDate);
        Calendar to = startOfDay(toDate);

        // Kiểm tra khoảng thời gian
        if (to.before(from)) {
            JOptionPane.showMessageDialog(
                this,
                "Ngày kết thúc không được nhỏ hơn ngày bắt đầu!"
            );
            return;
        }

        // Tải dữ liệu theo khoảng thời gian
        loadActivityData(fromDate, toDate);
    }//GEN-LAST:event_btnSearchActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnSearch;
    private com.toedter.calendar.JDateChooser dateFrom;
    private com.toedter.calendar.JDateChooser dateTo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane scrollActivity;
    private javax.swing.JTable tblActivity;
    // End of variables declaration//GEN-END:variables
}
