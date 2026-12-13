/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package hello.smartpark.view.statistics;

import hello.smartpark.dao.StatisticsDAO;
import hello.smartpark.dao.StatisticsDAO.ChartPeriod;
import hello.smartpark.dao.StatisticsDAO.RevenuePoint;
import java.awt.BorderLayout;
import java.awt.Color;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.util.HashMap;
import java.util.Map;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.swing.ButtonGroup;
import javax.swing.JOptionPane;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.text.TextBlock;
import org.jfree.chart.ui.RectangleEdge;
import org.jfree.chart.title.TextTitle;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
/**
 *
 * @author Ạdjfj
 */
public class StatisticsPanel extends javax.swing.JPanel {
    private final StatisticsDAO statisticsDAO = new StatisticsDAO();
    private ChartPeriod currentPeriod = ChartPeriod.DAY;
    /**
     * Creates new form StatisticsPanel
     */
    public StatisticsPanel() {
        initComponents();
        
        // Gom 3 nút vào cùng một nhóm
        ButtonGroup group = new ButtonGroup();

        group.add(btnDay);
        group.add(btnWeek);
        group.add(btnMonth);

        // Mặc định chọn Theo ngày
        btnDay.setSelected(true);
        currentPeriod = ChartPeriod.DAY;

        // Giá trị mặc định cho các thẻ
        lblEntryValue.setText("0");
        lblExitValue.setText("0");
        lblRevenueValue.setText("0 đ");

        // Chỉ chạy truy vấn khi ứng dụng chạy thật
        if (!java.beans.Beans.isDesignTime()) {

            // Từ ngày đầu tháng đến ngày hiện tại
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.DAY_OF_MONTH, 1);

            dateFrom.setDate(calendar.getTime());
            dateTo.setDate(new Date());

            loadStatistics();
        }
    }
    
    
    private void loadStatistics() {
        Date fromDate = dateFrom.getDate();
        Date toDate = dateTo.getDate();
        if (fromDate == null || toDate == null) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc!");
            return;
        }

        ZoneId zone = ZoneId.systemDefault();
        LocalDate from = fromDate.toInstant().atZone(zone).toLocalDate();
        LocalDate to = toDate.toInstant().atZone(zone).toLocalDate();
        if (from.isAfter(to)) {
            JOptionPane.showMessageDialog(this,
                    "Ngày bắt đầu không được lớn hơn ngày kết thúc!");
            return;
        }

        try {
            StatisticsDAO.Statistics data =
                    statisticsDAO.getStatistics(from, to, currentPeriod);

            NumberFormat format = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
            lblEntryValue.setText(format.format(data.entries()));
            lblExitValue.setText(format.format(data.exits()));
            lblRevenueValue.setText(format.format(data.revenue()) + " đ");
            updateRevenueChart(data.points(), from, to);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi thống kê: " + ex.getMessage());
        }
    }
    
    private void updateRevenueChart(List<RevenuePoint> points,LocalDate from,LocalDate to) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        boolean showYear = from.getYear() != to.getYear();
        DateTimeFormatter dayFormat = DateTimeFormatter.ofPattern(showYear ? "dd/MM/yyyy" : "dd/MM");
        DateTimeFormatter monthFormat = DateTimeFormatter.ofPattern("MM/yyyy");
        DateTimeFormatter fullDate = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        boolean allZero = true;
        for (RevenuePoint point : points) {
            LocalDate date = point.firstDate();
            String label = switch (currentPeriod) {
                case DAY -> date.format(dayFormat);
                case WEEK -> {
                    LocalDate first = date.isBefore(from) ? from : date;
                    LocalDate last = date.plusDays(6).isAfter(to) ? to : date.plusDays(6);
                    yield first.equals(last) ? first.format(dayFormat)
                            : first.format(dayFormat) + "–" + last.format(dayFormat);
                }
                case MONTH -> date.format(monthFormat);
            };
            dataset.addValue(point.amount(), "Doanh thu", label);
            if (point.amount().signum() != 0) allZero = false;
        }
        
        String chartTitle = switch (currentPeriod) {
            case DAY -> "Doanh thu theo ngày";
            case WEEK -> "Doanh thu theo tuần";
            case MONTH -> "Doanh thu theo tháng";
        };

        // TẠO BIỂU ĐỒ CỘT
        JFreeChart chart = ChartFactory.createBarChart(
                chartTitle,
                "Thời gian",
                "Doanh thu (VNĐ)",
                dataset,
                PlotOrientation.VERTICAL,
                false,
                true,
                false
        );
        
        String range = from.format(fullDate) + " – " + to.format(fullDate);
        if (allZero) range += "   •   Doanh thu 0 đ";
        chart.addSubtitle(new TextTitle(range, new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13)));
        chart.setBackgroundPaint(Color.WHITE);
        chart.setAntiAlias(true);

        // Lấy vùng biểu đồ
        CategoryPlot plot = chart.getCategoryPlot();

        plot.setBackgroundPaint(Color.WHITE);

        plot.setRangeGridlinePaint(
                new Color(220, 227, 237)
        );

        plot.setDomainGridlinePaint(
                new Color(220, 227, 237)
        );

        // Giữ đủ cột. Khi trục hẹp, chỉ hiện một số nhãn, luôn giữ hai đầu.
        CategoryAxis domainAxis = createTimeAxis(dataset);
        plot.setDomainAxis(domainAxis);
        domainAxis.setTickLabelFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 11));
        domainAxis.setTickLabelPaint(Color.DARK_GRAY);
        domainAxis.setCategoryMargin(0.15);

        // CẤU HÌNH TRỤC TUNG
        NumberAxis rangeAxis =
                (NumberAxis) plot.getRangeAxis();

        rangeAxis.setVisible(true);
        rangeAxis.setAutoRangeIncludesZero(true);

        NumberFormat money = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
        rangeAxis.setNumberFormatOverride(money);
        if (allZero) rangeAxis.setRange(0, 1000);

        // CẤU HÌNH CỘT
        BarRenderer renderer =
                (BarRenderer) plot.getRenderer();

        renderer.setSeriesPaint(
                0,
                new Color(52, 132, 220)
        );

        // Không vẽ đường viền quanh cột
        renderer.setDrawBarOutline(false);

        // Khoảng cách giữa các nhóm cột
        renderer.setItemMargin(0.15);
        // Hiển thị vùng biểu đồ trong JPanel
        renderer.setMaximumBarWidth(0.16);
        // Đọc được cả giá trị 0 khi rê chuột trong vùng vẽ.
        ChartPanel chartPanel = new ChartPanel(chart) {
            @Override
            public String getToolTipText(MouseEvent event) {
                Rectangle2D area = getScreenDataArea();
                int count = dataset.getColumnCount();
                if (!area.contains(event.getPoint()) || count == 0) return null;
                double left = domainAxis.getCategoryStart(0, count, area, RectangleEdge.BOTTOM);
                double right = domainAxis.getCategoryEnd(count - 1, count, area, RectangleEdge.BOTTOM);
                if (event.getX() < left || event.getX() >= right) return null;
                int index = (int) ((event.getX() - left) * count / (right - left));
                return dataset.getColumnKey(index) + "  •  "
                        + money.format(dataset.getValue(0, index)) + " đ";
            }
        };

        chartPanel.setMouseWheelEnabled(true);

        // Đặt kích thước ưu tiên
        chartPanel.setPreferredSize(
                new java.awt.Dimension(850, 400)
        );

        // Xóa biểu đồ cũ
        pnlRevenueChart.removeAll();

        // Thay bằng biểu đồ mới
        pnlRevenueChart.setLayout(new BorderLayout());

        pnlRevenueChart.add(
                chartPanel,
                BorderLayout.CENTER
        );

        // Cập nhật giao diện
        pnlRevenueChart.revalidate();
        pnlRevenueChart.repaint();
    
    }
    
    private CategoryAxis createTimeAxis(DefaultCategoryDataset dataset) {
        int count = dataset.getColumnCount();
        Map<Comparable<?>, Integer> positions = new HashMap<>();
        int maxLength = 0;
        for (int i = 0; i < count; i++) {
            String key = dataset.getColumnKey(i).toString();
            positions.put(key, i);
            maxLength = Math.max(maxLength, key.length());
        }
        int labelWidth = maxLength * 7 + 12;
        boolean rotate = currentPeriod == ChartPeriod.WEEK && count > 8;
        CategoryAxis axis = new CategoryAxis("Thời gian") {
            @Override
            protected TextBlock createLabel(Comparable key, float width,
                                            RectangleEdge edge, Graphics2D g) {
                int index = positions.get(key);
                int step = Math.max(1, (int) Math.ceil(labelWidth / Math.max(1f, width)));
                if (rotate) step = Math.max(1, (count + 25) / 26);
                if (index != 0 && index != count - 1
                        && (index % step != 0 || count - 1 - index < step)) {
                    return new TextBlock();
                }
                return super.createLabel(key, Math.max(labelWidth, width), edge, g);
            }
        };
        if (rotate) axis.setCategoryLabelPositions(CategoryLabelPositions.UP_90);
        return axis;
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
        pnlPeriod = new javax.swing.JPanel();
        btnDay = new javax.swing.JToggleButton();
        btnWeek = new javax.swing.JToggleButton();
        btnMonth = new javax.swing.JToggleButton();
        pnlFilter = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        dateFrom = new com.toedter.calendar.JDateChooser();
        jLabel3 = new javax.swing.JLabel();
        dateTo = new com.toedter.calendar.JDateChooser();
        btnStatistics = new javax.swing.JButton();
        pnlEntryCard = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lblEntryValue = new javax.swing.JLabel();
        pnlExitCard = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblExitValue = new javax.swing.JLabel();
        pnlRevenueCard = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        lblRevenueValue = new javax.swing.JLabel();
        pnlRevenueChart = new javax.swing.JPanel();
        lblChartTitle = new javax.swing.JLabel();

        jLabel1.setBackground(new java.awt.Color(204, 255, 255));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel1.setText("THỐNG KÊ BÁO CÁO");

        btnDay.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnDay.setSelected(true);
        btnDay.setText("Theo ngày");
        btnDay.addActionListener(this::btnDayActionPerformed);

        btnWeek.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnWeek.setText("Theo tuần");
        btnWeek.addActionListener(this::btnWeekActionPerformed);

        btnMonth.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnMonth.setText("Theo tháng");
        btnMonth.addActionListener(this::btnMonthActionPerformed);

        javax.swing.GroupLayout pnlPeriodLayout = new javax.swing.GroupLayout(pnlPeriod);
        pnlPeriod.setLayout(pnlPeriodLayout);
        pnlPeriodLayout.setHorizontalGroup(
            pnlPeriodLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPeriodLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnDay, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnWeek, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnMonth, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(117, Short.MAX_VALUE))
        );
        pnlPeriodLayout.setVerticalGroup(
            pnlPeriodLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(btnWeek, javax.swing.GroupLayout.DEFAULT_SIZE, 50, Short.MAX_VALUE)
            .addComponent(btnDay, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnMonth, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setText("Từ ngày:");

        dateFrom.setDateFormatString("dd/MM/yyyy");
        dateFrom.setPreferredSize(new java.awt.Dimension(120, 28));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setText("Đến ngày:");

        dateTo.setDateFormatString("dd/MM/yyyy");
        dateTo.setPreferredSize(new java.awt.Dimension(120, 28));

        btnStatistics.setBackground(new java.awt.Color(36, 120, 212));
        btnStatistics.setFont(new java.awt.Font("Segoe UI", 0, 16)); // NOI18N
        btnStatistics.setForeground(new java.awt.Color(255, 255, 255));
        btnStatistics.setText("Thống kê");
        btnStatistics.addActionListener(this::btnStatisticsActionPerformed);

        javax.swing.GroupLayout pnlFilterLayout = new javax.swing.GroupLayout(pnlFilter);
        pnlFilter.setLayout(pnlFilterLayout);
        pnlFilterLayout.setHorizontalGroup(
            pnlFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(dateFrom, javax.swing.GroupLayout.PREFERRED_SIZE, 266, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(jLabel3)
                .addGap(45, 45, 45)
                .addComponent(dateTo, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(60, 60, 60)
                .addComponent(btnStatistics, javax.swing.GroupLayout.PREFERRED_SIZE, 332, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlFilterLayout.setVerticalGroup(
            pnlFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFilterLayout.createSequentialGroup()
                .addContainerGap(9, Short.MAX_VALUE)
                .addGroup(pnlFilterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(dateFrom, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(dateTo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnStatistics, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel4.setText("Lượt vào");

        lblEntryValue.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblEntryValue.setText("jLabel7");

        javax.swing.GroupLayout pnlEntryCardLayout = new javax.swing.GroupLayout(pnlEntryCard);
        pnlEntryCard.setLayout(pnlEntryCardLayout);
        pnlEntryCardLayout.setHorizontalGroup(
            pnlEntryCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 142, Short.MAX_VALUE)
            .addComponent(lblEntryValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlEntryCardLayout.setVerticalGroup(
            pnlEntryCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEntryCardLayout.createSequentialGroup()
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblEntryValue, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 30, Short.MAX_VALUE))
        );

        pnlExitCard.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel5.setText("Lượt ra");

        lblExitValue.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblExitValue.setText("jLabel8");

        javax.swing.GroupLayout pnlExitCardLayout = new javax.swing.GroupLayout(pnlExitCard);
        pnlExitCard.setLayout(pnlExitCardLayout);
        pnlExitCardLayout.setHorizontalGroup(
            pnlExitCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, 134, Short.MAX_VALUE)
            .addComponent(lblExitValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlExitCardLayout.setVerticalGroup(
            pnlExitCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlExitCardLayout.createSequentialGroup()
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblExitValue, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 34, Short.MAX_VALUE))
        );

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel6.setText("Doanh thu");

        lblRevenueValue.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblRevenueValue.setText("jLabel9");

        javax.swing.GroupLayout pnlRevenueCardLayout = new javax.swing.GroupLayout(pnlRevenueCard);
        pnlRevenueCard.setLayout(pnlRevenueCardLayout);
        pnlRevenueCardLayout.setHorizontalGroup(
            pnlRevenueCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 118, Short.MAX_VALUE)
            .addComponent(lblRevenueValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlRevenueCardLayout.setVerticalGroup(
            pnlRevenueCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRevenueCardLayout.createSequentialGroup()
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblRevenueValue, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 30, Short.MAX_VALUE))
        );

        pnlRevenueChart.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        javax.swing.GroupLayout pnlRevenueChartLayout = new javax.swing.GroupLayout(pnlRevenueChart);
        pnlRevenueChart.setLayout(pnlRevenueChartLayout);
        pnlRevenueChartLayout.setHorizontalGroup(
            pnlRevenueChartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 998, Short.MAX_VALUE)
        );
        pnlRevenueChartLayout.setVerticalGroup(
            pnlRevenueChartLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        lblChartTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblChartTitle.setText("Biểu đồ doanh thu");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlFilter, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlPeriod, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlEntryCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlExitCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlRevenueCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlRevenueChart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblChartTitle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlPeriod, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblChartTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(pnlRevenueChart, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 38, Short.MAX_VALUE)
                        .addComponent(pnlEntryCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40)
                        .addComponent(pnlExitCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(29, 29, 29)
                        .addComponent(pnlRevenueCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(83, 83, 83))))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnStatisticsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStatisticsActionPerformed
        loadStatistics();
    }//GEN-LAST:event_btnStatisticsActionPerformed

    private void btnDayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDayActionPerformed
        currentPeriod = ChartPeriod.DAY;

        loadStatistics();
    }//GEN-LAST:event_btnDayActionPerformed

    private void btnWeekActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnWeekActionPerformed
        currentPeriod = ChartPeriod.WEEK;

        loadStatistics();
    }//GEN-LAST:event_btnWeekActionPerformed

    private void btnMonthActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMonthActionPerformed
        currentPeriod = ChartPeriod.MONTH;

        loadStatistics();
    }//GEN-LAST:event_btnMonthActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JToggleButton btnDay;
    private javax.swing.JToggleButton btnMonth;
    private javax.swing.JButton btnStatistics;
    private javax.swing.JToggleButton btnWeek;
    private com.toedter.calendar.JDateChooser dateFrom;
    private com.toedter.calendar.JDateChooser dateTo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel lblChartTitle;
    private javax.swing.JLabel lblEntryValue;
    private javax.swing.JLabel lblExitValue;
    private javax.swing.JLabel lblRevenueValue;
    private javax.swing.JPanel pnlEntryCard;
    private javax.swing.JPanel pnlExitCard;
    private javax.swing.JPanel pnlFilter;
    private javax.swing.JPanel pnlPeriod;
    private javax.swing.JPanel pnlRevenueCard;
    private javax.swing.JPanel pnlRevenueChart;
    // End of variables declaration//GEN-END:variables
}
