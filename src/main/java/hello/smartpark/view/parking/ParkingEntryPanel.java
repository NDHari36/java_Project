/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package hello.smartpark.view.parking;

import hello.smartpark.controller.ParkingEntryController;
import hello.smartpark.controller.WorkShiftController;
import hello.smartpark.dao.ParkingEntryDAO;
import hello.smartpark.dao.UserDAO;
import hello.smartpark.dao.WorkShiftDAO;
import hello.smartpark.model.ParkedVehicleInfo;
import hello.smartpark.model.ParkingSlot;
import hello.smartpark.model.ParkingTicket;
import hello.smartpark.model.User;
import hello.smartpark.model.Vehicle;
import hello.smartpark.model.VehicleType;
import hello.smartpark.service.ParkingEntryService;
import hello.smartpark.service.WorkShiftService;
import hello.smartpark.session.UserSession;
import java.awt.Color;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JOptionPane;

/**
 *
 * @author PC
 */
public class ParkingEntryPanel extends javax.swing.JPanel {

    private final ParkingEntryController controller = new ParkingEntryController(
            new ParkingEntryService(new ParkingEntryDAO(), new WorkShiftDAO(), new UserDAO())
    );
    private final WorkShiftController workShiftController = new WorkShiftController(
            new WorkShiftService(new WorkShiftDAO(), new UserDAO())
    );

    private List<VehicleType> danhSachLoaiXe = new ArrayList<>();
    private List<ParkingSlot> danhSachViTri = new ArrayList<>();
    private final List<ParkingSlot> viTriTheoBai = new ArrayList<>();
    private final Map<String, Integer> danhSachBaiXe = new LinkedHashMap<>();
    private final JButton[] nutViTri = new JButton[12];
    private final ParkingSlot[] slotTrenNut = new ParkingSlot[12];

    private ParkingSlot viTriDangChon;
    private Vehicle vehicleFound;
    private Long caDangMoId;
    private boolean dangNapLoaiXe = false;
    private boolean dangNapViTri = false;
    private boolean dangNapBaiXe = false;
    private boolean daTimKiem = false;
    private String trangThaiLoc = "ALL";
    private String bienSoDaTim;

    /**
     * Creates new form NewJPanel
     */
    public ParkingEntryPanel() {
        initComponents();
        jTextFieldBienSo.setText("");

        nutViTri[0] = jButton1;
        nutViTri[1] = jButton2;
        nutViTri[2] = jButton3;
        nutViTri[3] = jButton4;
        nutViTri[4] = jButton5;
        nutViTri[5] = jButton6;
        nutViTri[6] = jButton7;
        nutViTri[7] = jButton8;
        nutViTri[8] = jButton9;
        nutViTri[9] = jButton10;
        nutViTri[10] = jButton11;
        nutViTri[11] = jButton12;

        loadVehicleTypes();
        kiemTraCaDangMo();
    }

    private void locTheoTrangThai(String trangThai) {
        trangThaiLoc = trangThai.equals(trangThaiLoc) ? "ALL" : trangThai;
        viTriDangChon = null;
        jComboBoxViTri.setSelectedIndex(-1);
        jLabelViTri.setText("Chưa chọn vị trí");
        capNhatNutXacNhan();
        hienThiViTriTheoBai();
    }

    // Tải loại xe đang hoạt động vào các danh sách chọn trên giao diện.
    private void loadVehicleTypes() {
        try {
            dangNapLoaiXe = true;
            danhSachLoaiXe.clear();
            jComboBoxType.removeAllItems();
            jComboBoxBaiDo.removeAllItems();
            danhSachLoaiXe = controller.getActiveVehicleTypes();
            for (VehicleType type : danhSachLoaiXe) {
                jComboBoxType.addItem(type.getTypeName());
                jComboBoxBaiDo.addItem(type.getTypeName());
            }
            // Tự chọn loại xe đầu tiên
            if (!danhSachLoaiXe.isEmpty()) {
                jComboBoxType.setSelectedIndex(0);
                jComboBoxBaiDo.setSelectedIndex(0);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải loại xe: " + e.getMessage()
            );
        } finally {
            dangNapLoaiXe = false;
        }
        if (!danhSachLoaiXe.isEmpty()) {
            loadParkingSlots();
        }
    }

    private VehicleType getLoaiXeDangChon() {
        int i = jComboBoxType.getSelectedIndex();
        if (i == -1 || i >= danhSachLoaiXe.size()) {
            return null;
        }
        return danhSachLoaiXe.get(i);
    }

    private void kiemTraCaDangMo() {
        User user = UserSession.getCurrentUser();
        caDangMoId = null;
        if (user == null) {
            return;
        }
        if ("ADMIN".equalsIgnoreCase(user.getRoleName())) {
            jLabelCaLamViec.setText("Quản trị viên - Chỉ xem");
            capNhatNutXacNhan();
            return;
        }
        try {
            caDangMoId = workShiftController.getOpenShiftAssignedToUser(
                    user.getUserId()
            );
            if (caDangMoId == null) {
                jLabelCaLamViec.setText("Bạn chưa có ca làm việc");
            } else {
                jLabelCaLamViec.setText("Đang có ca làm");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi kiểm tra ca làm việc: " + e.getMessage()
            );
        }
        capNhatNutXacNhan();
    }

    private void capNhatNutXacNhan() {
        User user = UserSession.getCurrentUser();

        boolean laNhanVien = user != null
                && "EMPLOYEE".equalsIgnoreCase(user.getRoleName());
        boolean coCaLam = caDangMoId != null;

        boolean duocPhepGhiNhan = laNhanVien && coCaLam;
        jTextFieldBienSo.setEnabled(duocPhepGhiNhan);
        jComboBoxType.setEnabled(true);
        jComboBoxViTri.setEnabled(true);

        boolean coBienSo = !jTextFieldBienSo.getText().trim().isEmpty();
        boolean coLoaiXe = jComboBoxType.getSelectedIndex() != -1;
        boolean coViTri = viTriDangChon != null;

        boolean viTriTrong = coViTri
                && "AVAILABLE".equals(viTriDangChon.getAvailabilityStatus());

        jButtonXacNhan.setEnabled(
                duocPhepGhiNhan && coCaLam
                && coBienSo && coLoaiXe && coViTri && viTriTrong
        );
    }

    private void timXe(String bienSo) throws SQLException {
        vehicleFound = controller.findVehicleByLicensePlate(bienSo);
        // Reset trạng thái tìm kiếm và vị trí đang chọn
        daTimKiem = false;
        bienSoDaTim = null;
        viTriDangChon = null;
        jComboBoxType.setEnabled(true);
        jComboBoxType.setSelectedIndex(-1);
        jLabelBienSo.setText("");
        jLabelType.setText("");
        jLabelViTri.setText("");
        jLabelViTri.setToolTipText(null);
        jLabelTime.setText("");

        // tìm thấy xe đã đăng ký
        if (vehicleFound != null) {
            jLabelBienSo.setText(vehicleFound.getLicensePlate());
            jLabelType.setText(vehicleFound.getVehicleTypeName());
            // Chọn loại xe tương ứng trong CmboBox
            for (int i = 0; i < jComboBoxType.getItemCount(); i++) {
                String tenLoaiXe = jComboBoxType.getItemAt(i);
                if (tenLoaiXe.equalsIgnoreCase(vehicleFound.getVehicleTypeName())) {
                    jComboBoxType.setSelectedIndex(i);
                    break;
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "không tìm thấy xe");
            return;
        }

        bienSoDaTim = bienSo;
        daTimKiem = true;

        // Tải danh sách vị trí theo loại xe
        if (jComboBoxType.getSelectedIndex() != -1) {
            loadParkingSlots();
        }
        hienThiViTriXeDangGui(bienSo);
        capNhatNutXacNhan();
    }

    // Hiển thị vị trí và thời gian vào nếu xe đã có vé đang gửi.
    private void hienThiViTriXeDangGui(String bienSo) throws SQLException {
        ParkedVehicleInfo xeDangGui
                = controller.findParkedVehicleByLicensePlate(bienSo);
        if (xeDangGui == null) {
            return;
        }

        jLabelBienSo.setText(xeDangGui.getLicensePlate());
        jLabelType.setText(xeDangGui.getVehicleTypeName());
        String viTri = xeDangGui.getParkingLotName()
                + " - " + xeDangGui.getSlotCode();
        jLabelViTri.setText(viTri);
        jLabelViTri.setToolTipText(viTri);
        jLabelTime.setText(xeDangGui.getEntryTime() == null
                ? "---"
                : xeDangGui.getEntryTime().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
                ));
    }

    // Tải và hiển thị vị trí đỗ phù hợp với loại xe đang chọn.
    private void loadParkingSlots() {
        VehicleType type = getLoaiXeDangChon();

        if (type == null) {
            danhSachViTri.clear();
            anTatCaNutViTri();
            return;
        }

        try {
            danhSachViTri = controller.getParkingSlots(
                    type.getVehicleTypeId()
            );

            viTriDangChon = null;
            jLabelViTri.setText("Chưa chọn vị trí");

            dangNapBaiXe = true;

            jComboBoxViTriDo.removeAllItems();
            danhSachBaiXe.clear();

            for (ParkingSlot slot : danhSachViTri) {

                String tenBai = slot.getLotName()
                        + " (#" + slot.getParkingLotId() + ")";

                if (!danhSachBaiXe.containsKey(tenBai)) {

                    danhSachBaiXe.put(
                            tenBai,
                            slot.getParkingLotId()
                    );

                    jComboBoxViTriDo.addItem(tenBai);
                }
            }

            jComboBoxViTriDo.setSelectedIndex(
                    danhSachBaiXe.isEmpty() ? -1 : 0
            );

            dangNapBaiXe = false;

            hienThiViTriTheoBai();

        } catch (SQLException e) {

            dangNapBaiXe = false;

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải danh sách vị trí: " + e.getMessage()
            );
        }
    }

    private void hienThiViTriTheoBai() {
        String tenBaiXe = (String) jComboBoxViTriDo.getSelectedItem();
        viTriTheoBai.clear();
        dangNapViTri = true;
        jComboBoxViTri.removeAllItems();
        if (tenBaiXe == null) {
            dangNapViTri = false;
            anTatCaNutViTri();
            capNhatNutXacNhan();
            return;
        }
        Integer baiXeId = danhSachBaiXe.get(tenBaiXe);
        if (baiXeId == null) {
            dangNapViTri = false;
            anTatCaNutViTri();
            capNhatNutXacNhan();
            return;
        }
        for (ParkingSlot slot : danhSachViTri) {
            if (slot.getParkingLotId() == baiXeId) {
                viTriTheoBai.add(slot);
            }
        }
        for (ParkingSlot slot : viTriTheoBai) {
            if ("AVAILABLE".equals(slot.getAvailabilityStatus())) {
                jComboBoxViTri.addItem(slot.getSlotCode());
            }
        }
        jComboBoxViTri.setSelectedIndex(-1);
        dangNapViTri = false;
        for (int i = 0; i < nutViTri.length; i++) {
            nutViTri[i].setVisible(false);
            nutViTri[i].setEnabled(false);
            slotTrenNut[i] = null;
        }
        int indexNut = 0;
        for (ParkingSlot slot : viTriTheoBai) {
            String trangThai = slot.getAvailabilityStatus();
            if (!"ALL".equals(trangThaiLoc)
                    && !trangThaiLoc.equals(trangThai)) {
                continue;
            }
            if (indexNut >= nutViTri.length) {
                break;
            }
            JButton button = nutViTri[indexNut];
            slotTrenNut[indexNut] = slot;
            button.setText(slot.getSlotCode());
            button.setVisible(true);
            button.setEnabled(true);
            switch (trangThai) {
                case "AVAILABLE":
                    button.setBackground(new Color(46, 204, 113));
                    break;
                case "OCCUPIED":
                    button.setBackground(new Color(52, 152, 219));
                    break;
                case "MAINTENANCE":
                    button.setBackground(new Color(230, 126, 34));
                    break;
                default:
                    button.setBackground(Color.LIGHT_GRAY);
                    break;
            }
            button.setOpaque(true);
            button.setBorderPainted(false);
            indexNut++;
        }
        capNhatMauNutViTri();
        capNhatNutXacNhan();
    }

    private void anTatCaNutViTri() {
        for (int i = 0; i < 12; i++) {
            nutViTri[i].setVisible(false);
            nutViTri[i].setEnabled(false);
            slotTrenNut[i] = null;
        }
    }

    private void chonViTri(int i) {
        if (i < 0 || i >= slotTrenNut.length) {
            return;
        }
        ParkingSlot slot = slotTrenNut[i];
        if (slot == null) {
            return;
        }
        switch (slot.getAvailabilityStatus()) {
            case "AVAILABLE":
                xoaThongTinXeQuanSat();
                viTriDangChon = slot;
                dangNapViTri = true;
                jComboBoxViTri.setSelectedItem(slot.getSlotCode());
                dangNapViTri = false;
                jLabelViTri.setText(slot.getSlotCode());
                capNhatMauNutViTri();
                capNhatNutXacNhan();
                break;
            case "OCCUPIED":
                boChonViTriNhapXe();
                hienThiXeDangDo(slot);
                break;
            case "MAINTENANCE":
                boChonViTriNhapXe();
                xoaThongTinXeQuanSat();
                jLabelViTri.setText(slot.getSlotCode());
                capNhatNutXacNhan();
                JOptionPane.showMessageDialog(
                        this,
                        "Vị trí " + slot.getSlotCode() + " đang bảo trì."
                );
                break;
            default:
                break;
        }
    }

    private void boChonViTriNhapXe() {
        viTriDangChon = null;
        dangNapViTri = true;
        jComboBoxViTri.setSelectedIndex(-1);
        dangNapViTri = false;
        capNhatMauNutViTri();
        capNhatNutXacNhan();
    }

    private void xoaThongTinXeQuanSat() {
        jLabelBienSo.setText("");
        jLabelType.setText("");
        jLabelViTri.setText("");
        jLabelTime.setText("");
    }

    private void hienThiXeDangDo(ParkingSlot slot) {
        try {
            ParkedVehicleInfo phuongTien = controller.findParkedVehicleBySlot(
                    slot.getSlotId()
            );
            if (phuongTien == null) {
                xoaThongTinXeQuanSat();
                jLabelViTri.setText(slot.getSlotCode());
                JOptionPane.showMessageDialog(
                        this,
                        "Không tìm thấy thông tin xe đang đỗ tại vị trí "
                        + slot.getSlotCode() + "."
                );
                return;
            }
            jLabelBienSo.setText(phuongTien.getLicensePlate());
            jLabelType.setText(phuongTien.getVehicleTypeName());
            jLabelViTri.setText(slot.getSlotCode());
            jLabelTime.setText(phuongTien.getEntryTime() == null
                    ? "---"
                    : phuongTien.getEntryTime().format(
                            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
                    ));
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải thông tin xe đang đỗ: " + e.getMessage()
            );
        }
    }

    private void capNhatMauNutViTri() {
        for (int i = 0; i < nutViTri.length; i++) {
            ParkingSlot slot = slotTrenNut[i];
            if (slot == null) {
                continue;
            }
            switch (slot.getAvailabilityStatus()) {
                case "AVAILABLE":
                    nutViTri[i].setBackground(
                            new Color(190, 235, 205)
                    );
                    nutViTri[i].setForeground(Color.BLACK);
                    break;
                case "OCCUPIED":
                    nutViTri[i].setBackground(
                            new Color(90, 160, 230)
                    );
                    nutViTri[i].setForeground(Color.BLACK);
                    break;
                case "MAINTENANCE":
                    nutViTri[i].setBackground(
                            new Color(255, 190, 100)
                    );
                    nutViTri[i].setForeground(Color.BLACK);
                    break;
                default:
                    nutViTri[i].setBackground(Color.LIGHT_GRAY);
                    nutViTri[i].setForeground(Color.BLACK);
                    break;
            }
            if (viTriDangChon != null
                    && viTriDangChon.getSlotId() == slot.getSlotId()) {
                nutViTri[i].setBackground(
                        new Color(45, 110, 210)
                );
                nutViTri[i].setForeground(Color.WHITE);
            }
        }
    }

    private void xeVaoBai() {
        User user = UserSession.getCurrentUser();

        if (user == null) {
            return;
        }
        if (!"EMPLOYEE".equalsIgnoreCase(user.getRoleName())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Chỉ nhân viên được phân công ca đang mở mới được ghi nhận xe vào."
            );
            return;
        }

        try {
            caDangMoId = workShiftController.getOpenShiftAssignedToUser(
                    user.getUserId()
            );
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể kiểm tra ca làm việc: " + e.getMessage()
            );
            return;
        }
        if (caDangMoId == null) {
            capNhatNutXacNhan();
            JOptionPane.showMessageDialog(
                    this,
                    "Chỉ được xác nhận xe vào trong ca OPEN và đúng khung giờ làm việc."
            );
            return;
        }
        capNhatNutXacNhan();

        String bienSo = jTextFieldBienSo.getText();
        //Kiểm tra loại phương tiện
        VehicleType type = getLoaiXeDangChon();

        if (type == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn loại phương tiện."
            );
            return;
        }
        //  Kiểm tra vị trí đỗ
        if (viTriDangChon == null
                || !"AVAILABLE".equals(
                        viTriDangChon.getAvailabilityStatus())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn một vị trí đỗ còn trống."
            );
            return;
        }

        // Xác nhận trước khi ghi nhận
        int xacNhan = JOptionPane.showConfirmDialog(
                this,
                "Thông tin xe vào bãi:"
                + "\nBiển số: " + bienSo
                + "\nLoại xe: " + type.getTypeName()
                + "\nBãi xe: " + viTriDangChon.getLotName()
                + "\nVị trí: " + viTriDangChon.getSlotCode()
                + "\nMã ca: " + caDangMoId
                + "\n\nBạn có chắc chắn muốn xác nhận xe vào bãi không?",
                "Xác nhận xe vào bãi",
                JOptionPane.YES_NO_OPTION
        );
        if (xacNhan != JOptionPane.YES_OPTION) {
            return;
        }
        // Ghi nhận xe vào database
        try {
            String maViTriDaChon = viTriDangChon.getSlotCode();

            ParkingTicket ticket = controller.createVehicleEntry(
                    bienSo,
                    type.getVehicleTypeId(),
                    viTriDangChon.getSlotId(),
                    user.getUserId()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Ghi nhận xe vào bãi thành công!"
                    + "\nMã vé: " + ticket.getTicketCode()
                    + "\nBiển số: " + bienSo
                    + "\nVị trí: " + viTriDangChon.getSlotCode()
            );

            //Xóa thông tin xe vừa ghi nhận
            jTextFieldBienSo.setText("");
            jLabelBienSo.setText("---");
            jLabelType.setText("---");
            jLabelViTri.setText("---");
            vehicleFound = null;
            viTriDangChon = null;
            bienSoDaTim = null;
            daTimKiem = false;
            jComboBoxType.setEnabled(true);
            // Tải lại sơ đồ để cập nhật vị trí vừa có xe
            loadParkingSlots();

            jLabelBienSo.setText(bienSo);
            jLabelType.setText(type.getTypeName());
            jLabelViTri.setText(maViTriDaChon);
            jLabelTime.setText(ticket.getEntryTime() == null
                    ? "---"
                    : ticket.getEntryTime().format(
                            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
                    ));
            capNhatNutXacNhan();
        } catch (SQLException | IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Ghi nhận xe vào thất bại: " + e.getMessage()
            );
            loadParkingSlots();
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

        jPanel2 = new javax.swing.JPanel();
        jTextFieldTimkiem = new javax.swing.JTextField();
        jButtonTimKiem = new javax.swing.JButton();
        jButtonTrong = new javax.swing.JButton();
        jButtonCoXe = new javax.swing.JButton();
        jButtonBaoTri = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jButton9 = new javax.swing.JButton();
        jButton10 = new javax.swing.JButton();
        jButton11 = new javax.swing.JButton();
        jButton12 = new javax.swing.JButton();
        jComboBoxViTriDo = new javax.swing.JComboBox<>();
        jComboBoxBaiDo = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jButtonXacNhan = new javax.swing.JButton();
        jComboBoxViTri = new javax.swing.JComboBox<>();
        jComboBoxType = new javax.swing.JComboBox<>();
        jTextFieldBienSo = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jLabelTime = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabelBienSo = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabelType = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabelViTri = new javax.swing.JLabel();
        jLabelCaLamViec = new javax.swing.JLabel();

        setBackground(new java.awt.Color(255, 255, 255));

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(210, 225, 245), 3));

        jTextFieldTimkiem.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jTextFieldTimkiem.setText("Biển số xe");
        jTextFieldTimkiem.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTextFieldTimkiemMouseClicked(evt);
            }
        });

        jButtonTimKiem.setBackground(new java.awt.Color(51, 102, 255));
        jButtonTimKiem.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jButtonTimKiem.setForeground(new java.awt.Color(255, 255, 255));
        jButtonTimKiem.setText("Tìm Kiếm");
        jButtonTimKiem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonTimKiemActionPerformed(evt);
            }
        });

        jButtonTrong.setBackground(new java.awt.Color(190, 235, 205));
        jButtonTrong.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButtonTrong.setText("Trống");
        jButtonTrong.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonTrongActionPerformed(evt);
            }
        });

        jButtonCoXe.setBackground(new java.awt.Color(90, 160, 230));
        jButtonCoXe.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButtonCoXe.setText("Đã có xe");
        jButtonCoXe.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonCoXeActionPerformed(evt);
            }
        });

        jButtonBaoTri.setBackground(new java.awt.Color(255, 190, 100));
        jButtonBaoTri.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButtonBaoTri.setText("BaoTri");
        jButtonBaoTri.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonBaoTriActionPerformed(evt);
            }
        });

        jButton1.setText("jButton1");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("jButton2");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setText("jButton3");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setText("jButton4");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton5.setText("jButton5");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jButton6.setText("jButton6");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        jButton7.setText("jButton7");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        jButton8.setText("jButton8");
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });

        jButton9.setText("jButton9");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        jButton10.setText("jButton10");
        jButton10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton10ActionPerformed(evt);
            }
        });

        jButton11.setText("jButton11");
        jButton11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton11ActionPerformed(evt);
            }
        });

        jButton12.setText("jButton12");
        jButton12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton12ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jButton9)
                    .addComponent(jButton5)
                    .addComponent(jButton1))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel3Layout.createSequentialGroup()
                            .addGap(62, 62, 62)
                            .addComponent(jButton2))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jButton6)))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(62, 62, 62)
                        .addComponent(jButton10)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 53, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton7, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jButton11, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jButton3, javax.swing.GroupLayout.Alignment.TRAILING))
                .addGap(34, 34, 34)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton8)
                    .addComponent(jButton4)
                    .addComponent(jButton12))
                .addGap(25, 25, 25))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jButton4))
                .addGap(36, 36, 36)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton5)
                    .addComponent(jButton6)
                    .addComponent(jButton7)
                    .addComponent(jButton8))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 43, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton9)
                    .addComponent(jButton10)
                    .addComponent(jButton11)
                    .addComponent(jButton12))
                .addGap(21, 21, 21))
        );

        jComboBoxViTriDo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jComboBoxViTriDo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBoxViTriDo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBoxViTriDoActionPerformed(evt);
            }
        });

        jComboBoxBaiDo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jComboBoxBaiDo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBoxBaiDo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBoxBaiDoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addComponent(jTextFieldTimkiem, javax.swing.GroupLayout.PREFERRED_SIZE, 361, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(jButtonTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jComboBoxViTriDo, 0, 194, Short.MAX_VALUE)
                                .addComponent(jComboBoxBaiDo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGap(28, 28, 28)
                            .addComponent(jButtonTrong)
                            .addGap(26, 26, 26)
                            .addComponent(jButtonCoXe)
                            .addGap(18, 18, 18)
                            .addComponent(jButtonBaoTri))))
                .addGap(53, 53, 53))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButtonTimKiem)
                    .addComponent(jTextFieldTimkiem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButtonBaoTri)
                            .addComponent(jButtonCoXe)
                            .addComponent(jButtonTrong)
                            .addComponent(jComboBoxViTriDo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addComponent(jComboBoxBaiDo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 61, Short.MAX_VALUE)))
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28))
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("GHI NHẬN XE VÀO");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(210, 225, 245), 3));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("Biển Số");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Loại Xe");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Vị Trí Đỗ");

        jButtonXacNhan.setBackground(new java.awt.Color(51, 102, 255));
        jButtonXacNhan.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jButtonXacNhan.setForeground(new java.awt.Color(255, 255, 255));
        jButtonXacNhan.setText("Xác Nhận");
        jButtonXacNhan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonXacNhanActionPerformed(evt);
            }
        });

        jComboBoxViTri.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jComboBoxViTri.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBoxViTri.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBoxViTriActionPerformed(evt);
            }
        });

        jComboBoxType.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jComboBoxType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBoxType.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBoxTypeActionPerformed(evt);
            }
        });

        jTextFieldBienSo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jTextFieldBienSo.setText("Biển số");
        jTextFieldBienSo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTextFieldBienSoMouseClicked(evt);
            }
        });
        jTextFieldBienSo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextFieldBienSoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jButtonXacNhan, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 79, Short.MAX_VALUE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(28, 28, 28)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jTextFieldBienSo, javax.swing.GroupLayout.DEFAULT_SIZE, 136, Short.MAX_VALUE)
                            .addComponent(jComboBoxType, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jComboBoxViTri, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGap(0, 106, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jComboBoxType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(39, 39, 39)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jTextFieldBienSo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(38, 38, 38)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jComboBoxViTri, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(37, 37, 37)
                .addComponent(jButtonXacNhan)
                .addContainerGap(40, Short.MAX_VALUE))
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(210, 225, 245), 3));

        jLabelTime.setBackground(new java.awt.Color(255, 255, 255));
        jLabelTime.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabelTime.setText("---");

        jLabel5.setBackground(new java.awt.Color(255, 255, 255));
        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Thời Gian");

        jLabelBienSo.setBackground(new java.awt.Color(255, 255, 255));
        jLabelBienSo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabelBienSo.setText("---");

        jLabel7.setBackground(new java.awt.Color(255, 255, 255));
        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setText("Biển Số");

        jLabel6.setBackground(new java.awt.Color(255, 255, 255));
        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setText("Thông Tin Xe");

        jLabelType.setBackground(new java.awt.Color(255, 255, 255));
        jLabelType.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabelType.setText("---");

        jLabel8.setBackground(new java.awt.Color(255, 255, 255));
        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel8.setText("Loại Xe");

        jLabel9.setBackground(new java.awt.Color(255, 255, 255));
        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel9.setText("Vị Trí Đỗ");

        jLabelViTri.setBackground(new java.awt.Color(255, 255, 255));
        jLabelViTri.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabelViTri.setText("---");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap(103, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addGap(133, 133, 133))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel4Layout.createSequentialGroup()
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(45, 45, 45)
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabelViTri, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabelTime, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addContainerGap())
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(jPanel4Layout.createSequentialGroup()
                                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabelBienSo, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel4Layout.createSequentialGroup()
                                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(45, 45, 45)
                                    .addComponent(jLabelType, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGap(55, 55, 55)))))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(jLabel6)
                .addGap(29, 29, 29)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(jLabelType))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jLabelBienSo))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(jLabelViTri))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(jLabelTime))
                .addContainerGap(30, Short.MAX_VALUE))
        );

        jLabelCaLamViec.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabelCaLamViec.setText("CA");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(70, 70, 70)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jLabelCaLamViec, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 299, Short.MAX_VALUE))
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 586, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(39, 39, 39)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(43, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(48, 48, 48)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(18, 18, 18)
                        .addComponent(jLabelCaLamViec)
                        .addGap(63, 63, 63)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(30, Short.MAX_VALUE))))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void jButtonTimKiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonTimKiemActionPerformed
        // TODO add your handling code here:
        String bienSo = jTextFieldTimkiem.getText();
        if ("Tìm kiếm".equalsIgnoreCase(bienSo.trim())) {
            bienSo = "";
        }
        try {
            timXe(bienSo);
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi tìm kiếm xe: " + e.getMessage());
        }

    }//GEN-LAST:event_jButtonTimKiemActionPerformed

    private void jButtonXacNhanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonXacNhanActionPerformed
        // TODO add your handling code here:
        xeVaoBai();

    }//GEN-LAST:event_jButtonXacNhanActionPerformed

    private void jComboBoxTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBoxTypeActionPerformed
        // TODO add your handling code here:
        if (dangNapLoaiXe) {
            return;
        }
        VehicleType type = getLoaiXeDangChon();
        if (type == null) {
            return;
        }
        dangNapLoaiXe = true;
        jComboBoxBaiDo.setSelectedIndex(jComboBoxType.getSelectedIndex());
        dangNapLoaiXe = false;
        jLabelType.setText(type.getTypeName());
        loadParkingSlots();
    }//GEN-LAST:event_jComboBoxTypeActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        chonViTri(0);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        chonViTri(1);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jComboBoxViTriDoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBoxViTriDoActionPerformed
        // TODO add your handling code here:
        if (dangNapBaiXe) {
            return;
        }
        viTriDangChon = null;
        jLabelViTri.setText("Chưa chọn vị trí");
        hienThiViTriTheoBai();
    }//GEN-LAST:event_jComboBoxViTriDoActionPerformed

    private void jComboBoxViTriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBoxViTriActionPerformed
        // TODO add your handling code here:
        if (dangNapViTri) {
            return;
        }
        String maViTri = (String) jComboBoxViTri.getSelectedItem();
        if (maViTri == null) {
            return;
        }
        for (ParkingSlot slot : viTriTheoBai) {
            if (slot.getSlotCode().equals(maViTri)
                    && "AVAILABLE".equals(slot.getAvailabilityStatus())) {
                viTriDangChon = slot;
                jLabelViTri.setText(slot.getSlotCode());
                capNhatMauNutViTri();
                capNhatNutXacNhan();
                return;
            }
        }

    }//GEN-LAST:event_jComboBoxViTriActionPerformed

    private void jButtonTrongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonTrongActionPerformed
        // TODO add your handling code here:
        locTheoTrangThai("AVAILABLE");
    }//GEN-LAST:event_jButtonTrongActionPerformed

    private void jButtonCoXeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonCoXeActionPerformed
        // TODO add your handling code here:
        locTheoTrangThai("OCCUPIED");
    }//GEN-LAST:event_jButtonCoXeActionPerformed

    private void jButtonBaoTriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonBaoTriActionPerformed
        // TODO add your handling code here:
        locTheoTrangThai("MAINTENANCE");
    }//GEN-LAST:event_jButtonBaoTriActionPerformed

    private void jComboBoxBaiDoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBoxBaiDoActionPerformed
        // TODO add your handling code here:
        if (dangNapLoaiXe) {
            return;
        }
        int chiSoDuocChon = jComboBoxBaiDo.getSelectedIndex();
        if (chiSoDuocChon < 0 || chiSoDuocChon >= danhSachLoaiXe.size()) {
            return;
        }
        dangNapLoaiXe = true;
        jComboBoxType.setSelectedIndex(chiSoDuocChon);
        dangNapLoaiXe = false;
        VehicleType type = danhSachLoaiXe.get(chiSoDuocChon);
        jLabelType.setText(type.getTypeName());
        loadParkingSlots();
        capNhatNutXacNhan();
    }//GEN-LAST:event_jComboBoxBaiDoActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        chonViTri(2);
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        chonViTri(3);
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        // TODO add your handling code here:
        chonViTri(4);
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        // TODO add your handling code here:
        chonViTri(5);
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        // TODO add your handling code here:
        chonViTri(6);
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        // TODO add your handling code here:
        chonViTri(7);
    }//GEN-LAST:event_jButton8ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        // TODO add your handling code here:
        chonViTri(8);
    }//GEN-LAST:event_jButton9ActionPerformed

    private void jButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton10ActionPerformed
        // TODO add your handling code here:
        chonViTri(9);
    }//GEN-LAST:event_jButton10ActionPerformed

    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
        // TODO add your handling code here:
        chonViTri(10);
    }//GEN-LAST:event_jButton11ActionPerformed

    private void jButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton12ActionPerformed
        // TODO add your handling code here:
        chonViTri(11);
    }//GEN-LAST:event_jButton12ActionPerformed

    private void jTextFieldBienSoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextFieldBienSoActionPerformed
        // TODO add your handling code here:
        jTextFieldBienSo.setText("");
    }//GEN-LAST:event_jTextFieldBienSoActionPerformed

    private void jTextFieldTimkiemMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTextFieldTimkiemMouseClicked
        // TODO add your handling code here:
        jTextFieldTimkiem.setText("");
    }//GEN-LAST:event_jTextFieldTimkiemMouseClicked

    private void jTextFieldBienSoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTextFieldBienSoMouseClicked
        // TODO add your handling code here:
        jTextFieldBienSo.setText("");
    }//GEN-LAST:event_jTextFieldBienSoMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton10;
    private javax.swing.JButton jButton11;
    private javax.swing.JButton jButton12;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JButton jButtonBaoTri;
    private javax.swing.JButton jButtonCoXe;
    private javax.swing.JButton jButtonTimKiem;
    private javax.swing.JButton jButtonTrong;
    private javax.swing.JButton jButtonXacNhan;
    private javax.swing.JComboBox<String> jComboBoxBaiDo;
    private javax.swing.JComboBox<String> jComboBoxType;
    private javax.swing.JComboBox<String> jComboBoxViTri;
    private javax.swing.JComboBox<String> jComboBoxViTriDo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabelBienSo;
    private javax.swing.JLabel jLabelCaLamViec;
    private javax.swing.JLabel jLabelTime;
    private javax.swing.JLabel jLabelType;
    private javax.swing.JLabel jLabelViTri;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JTextField jTextFieldBienSo;
    private javax.swing.JTextField jTextFieldTimkiem;
    // End of variables declaration//GEN-END:variables
}
