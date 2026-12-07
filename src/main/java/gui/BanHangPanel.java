package gui;

import dao.HoaDonDAO;
import dao.KhachHangDAO;
import dao.KhuyenMaiDAO;
import dao.SachDAO;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import model.*;
import util.UIStyle;

public class BanHangPanel extends JPanel {

    private final TaiKhoan currentUser;
    private final SachDAO sachDAO = new SachDAO();
    private final KhachHangDAO khDAO = new KhachHangDAO();
    private final KhuyenMaiDAO kmDAO = new KhuyenMaiDAO();
    private final HoaDonDAO hdDAO = new HoaDonDAO();

    private JTextField txtTimSach, txtSoLuong, txtTienKhachDua;
    private JTable tblSach, tblGioHang;
    private DefaultTableModel modelSach, modelGio;
    private JComboBox<KhachHang> cboKhachHang;
    private JComboBox<KhuyenMai> cboKhuyenMai;
    private JComboBox<String> cboPhuongThuc;
    private JLabel lblTongTien, lblGiamGia, lblThanhToan, lblTienThua;

    private List<Sach> dsSachHienTai = new ArrayList<>();
    private final List<ChiTietHoaDon> gioHang = new ArrayList<>();

    public BanHangPanel(TaiKhoan user) {
        this.currentUser = user;
        initComponents();
        reloadData();
    }

    private void initComponents() {
        setLayout(new GridLayout(1, 2, 12, 12));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ==================== TRÁI: DANH SÁCH SÁCH ====================
        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createTitledBorder(null, "DANH SÁCH SÁCH ĐANG KINH DOANH",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), UIStyle.PRIMARY_COLOR));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        searchBar.setBackground(Color.WHITE);
        txtTimSach = new JTextField(18);
        JButton btnTim = UIStyle.createButton("Tìm sách", UIStyle.PRIMARY_COLOR);
        searchBar.add(new JLabel("Mã / Tên sách:"));
        searchBar.add(txtTimSach);
        searchBar.add(btnTim);
        leftPanel.add(searchBar, BorderLayout.NORTH);

        modelSach = new DefaultTableModel(new String[]{"Mã", "Tên sách", "Tác giả", "Giá bán", "Tồn"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblSach = new JTable(modelSach);
        UIStyle.styleTable(tblSach);
        leftPanel.add(new JScrollPane(tblSach), BorderLayout.CENTER);

        JPanel addBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        addBar.setBackground(Color.WHITE);
        txtSoLuong = new JTextField("1", 5);
        JButton btnThemGio = UIStyle.createButton("Thêm Vào Giỏ >>", UIStyle.ACCENT_COLOR);
        addBar.add(new JLabel("Số lượng mua:"));
        addBar.add(txtSoLuong);
        addBar.add(btnThemGio);
        leftPanel.add(addBar, BorderLayout.SOUTH);

        add(leftPanel);

        // ==================== PHẢI: GIỎ HÀNG & THANH TOÁN ====================
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createTitledBorder(null, "GIỎ HÀNG & THANH TOÁN",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), UIStyle.PRIMARY_COLOR));

        modelGio = new DefaultTableModel(new String[]{"Mã", "Tên sách", "SL", "Đơn giá", "Thành tiền"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblGioHang = new JTable(modelGio);
        UIStyle.styleTable(tblGioHang);
        rightPanel.add(new JScrollPane(tblGioHang), BorderLayout.CENTER);

        JPanel bottomBox = new JPanel(new BorderLayout(8, 8));
        bottomBox.setBackground(Color.WHITE);

        JPanel cartBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        cartBtns.setBackground(Color.WHITE);
        JButton btnSuaSL = UIStyle.createButton("Sửa SL", new Color(217, 119, 6));
        JButton btnXoaDong = UIStyle.createButton("Xóa dòng", new Color(192, 57, 43));
        JButton btnXoaHet = UIStyle.createButton("Xóa giỏ", new Color(108, 117, 125));
        cartBtns.add(btnSuaSL); cartBtns.add(btnXoaDong); cartBtns.add(btnXoaHet);
        bottomBox.add(cartBtns, BorderLayout.NORTH);

        JPanel payGrid = new JPanel(new GridLayout(8, 2, 8, 6));
        payGrid.setBackground(new Color(248, 250, 252));
        payGrid.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        cboKhachHang = new JComboBox<>();
        cboKhuyenMai = new JComboBox<>();
        cboPhuongThuc = new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản", "Thẻ ngân hàng"});
        txtTienKhachDua = new JTextField();

        lblTongTien = new JLabel("0 đ");
        lblGiamGia = new JLabel("0 đ");
        lblThanhToan = new JLabel("0 đ");
        lblThanhToan.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblThanhToan.setForeground(new Color(185, 28, 28));
        lblTienThua = new JLabel("0 đ");
        lblTienThua.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTienThua.setForeground(new Color(22, 101, 52));

        payGrid.add(new JLabel("Khách hàng:")); payGrid.add(cboKhachHang);
        payGrid.add(new JLabel("Khuyến mãi:")); payGrid.add(cboKhuyenMai);
        payGrid.add(new JLabel("Phương thức TT:")); payGrid.add(cboPhuongThuc);
        payGrid.add(new JLabel("Tổng tiền hàng:")); payGrid.add(lblTongTien);
        payGrid.add(new JLabel("Tiền giảm giá:")); payGrid.add(lblGiamGia);
        payGrid.add(new JLabel("KHÁCH CẦN TRẢ:")); payGrid.add(lblThanhToan);
        payGrid.add(new JLabel("Tiền khách đưa:")); payGrid.add(txtTienKhachDua);
        payGrid.add(new JLabel("Tiền thừa trả khách:")); payGrid.add(lblTienThua);

        bottomBox.add(payGrid, BorderLayout.CENTER);

        JButton btnThanhToan = UIStyle.createButton("THANH TOÁN & LẬP HÓA ĐƠN", new Color(22, 101, 52));
        btnThanhToan.setFont(new Font("Segoe UI", Font.BOLD, 15));
        bottomBox.add(btnThanhToan, BorderLayout.SOUTH);

        rightPanel.add(bottomBox, BorderLayout.SOUTH);
        add(rightPanel);

        // ==================== SỰ KIỆN ====================
        btnTim.addActionListener(e -> loadSach(txtTimSach.getText().trim()));
        btnThemGio.addActionListener(e -> themVaoGio());
        btnSuaSL.addActionListener(e -> suaSoLuongGio());
        btnXoaDong.addActionListener(e -> {
            int r = tblGioHang.getSelectedRow();
            if (r >= 0) {
                gioHang.remove(r);
                refreshGioHang();
            }
        });
        btnXoaHet.addActionListener(e -> {
            gioHang.clear();
            refreshGioHang();
        });
        cboKhuyenMai.addActionListener(e -> tinhTien());
        txtTienKhachDua.addActionListener(e -> tinhTienThua());
        btnThanhToan.addActionListener(e -> thanhToan());
    }

    public void reloadData() {
        loadSach("");
        cboKhachHang.removeAllItems();
        for (KhachHang kh : khDAO.getAll()) cboKhachHang.addItem(kh);

        cboKhuyenMai.removeAllItems();
        for (KhuyenMai km : kmDAO.getActivePromotions()) cboKhuyenMai.addItem(km);
    }

    private void loadSach(String kw) {
        modelSach.setRowCount(0);
        dsSachHienTai = kw.isEmpty() ? sachDAO.getAll(true) : sachDAO.search(kw, "", "", "", true);
        for (Sach s : dsSachHienTai) {
            modelSach.addRow(new Object[]{
                s.getMaSach(), s.getTenSach(), s.getTenTG(), UIStyle.formatMoney(s.getGiaBan()), s.getSoLuongTon()
            });
        }
    }

    private void themVaoGio() {
        int row = tblSach.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sách ở bảng bên trái!");
            return;
        }
        int slMua;
        try {
            slMua = Integer.parseInt(txtSoLuong.getText().trim());
            if (slMua <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng mua phải là số nguyên dương!");
            return;
        }

        Sach s = dsSachHienTai.get(row);
        int daCoTrongGio = 0;
        ChiTietHoaDon itemTonTai = null;
        for (ChiTietHoaDon ct : gioHang) {
            if (ct.getMaSach().equals(s.getMaSach())) {
                daCoTrongGio = ct.getSoLuong();
                itemTonTai = ct;
                break;
            }
        }

        if (daCoTrongGio + slMua > s.getSoLuongTon()) {
            JOptionPane.showMessageDialog(this, "Không đủ hàng tồn kho! Hiện chỉ còn: " + s.getSoLuongTon(), "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (itemTonTai != null) {
            itemTonTai.setSoLuong(daCoTrongGio + slMua);
        } else {
            gioHang.add(new ChiTietHoaDon(null, s.getMaSach(), s.getTenSach(), slMua, s.getGiaBan()));
        }
        refreshGioHang();
    }

    private void suaSoLuongGio() {
        int row = tblGioHang.getSelectedRow();
        if (row < 0) return;
        ChiTietHoaDon ct = gioHang.get(row);
        String input = JOptionPane.showInputDialog(this, "Nhập số lượng mới cho [" + ct.getTenSach() + "]:", ct.getSoLuong());
        if (input == null) return;
        try {
            int slMoi = Integer.parseInt(input.trim());
            if (slMoi <= 0) throw new NumberFormatException();
            for (Sach s : dsSachHienTai) {
                if (s.getMaSach().equals(ct.getMaSach()) && slMoi > s.getSoLuongTon()) {
                    JOptionPane.showMessageDialog(this, "Vượt quá tồn kho (" + s.getSoLuongTon() + ")!");
                    return;
                }
            }
            ct.setSoLuong(slMoi);
            refreshGioHang();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ!");
        }
    }

    private void refreshGioHang() {
        modelGio.setRowCount(0);
        for (ChiTietHoaDon ct : gioHang) {
            modelGio.addRow(new Object[]{
                ct.getMaSach(), ct.getTenSach(), ct.getSoLuong(),
                UIStyle.formatMoney(ct.getDonGia()), UIStyle.formatMoney(ct.getThanhTien())
            });
        }
        tinhTien();
    }

    private double getTongTien() {
        double sum = 0;
        for (ChiTietHoaDon ct : gioHang) sum += ct.getThanhTien();
        return sum;
    }

    private double getTienGiam() {
        KhuyenMai km = (KhuyenMai) cboKhuyenMai.getSelectedItem();
        int pct = (km != null) ? km.getPhanTramGiam() : 0;
        return Math.round(getTongTien() * pct / 100.0);
    }

    private void tinhTien() {
        double tong = getTongTien();
        double giam = getTienGiam();
        double phaiTra = Math.max(0, tong - giam);
        lblTongTien.setText(UIStyle.formatMoney(tong));
        lblGiamGia.setText(UIStyle.formatMoney(giam));
        lblThanhToan.setText(UIStyle.formatMoney(phaiTra));
        tinhTienThua();
    }

    private void tinhTienThua() {
        double phaiTra = Math.max(0, getTongTien() - getTienGiam());
        String kdStr = txtTienKhachDua.getText().trim();
        if (kdStr.isEmpty()) {
            lblTienThua.setText("0 đ");
            return;
        }
        try {
            double khachDua = Double.parseDouble(kdStr);
            double thua = khachDua - phaiTra;
            lblTienThua.setText(thua >= 0 ? UIStyle.formatMoney(thua) : "Chưa đủ tiền!");
        } catch (NumberFormatException e) {
            lblTienThua.setText("Nhập sai số!");
        }
    }

    private void thanhToan() {
        if (gioHang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Giỏ hàng đang trống!");
            return;
        }
        double tong = getTongTien();
        double giam = getTienGiam();
        double phaiTra = Math.max(0, tong - giam);
        String pt = (String) cboPhuongThuc.getSelectedItem();

        if ("Tiền mặt".equals(pt)) {
            try {
                double khachDua = Double.parseDouble(txtTienKhachDua.getText().trim());
                if (khachDua < phaiTra) {
                    JOptionPane.showMessageDialog(this, "Tiền khách đưa nhỏ hơn số tiền cần thanh toán!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập số tiền khách đưa hợp lệ!");
                return;
            }
        }

        KhachHang kh = (KhachHang) cboKhachHang.getSelectedItem();
        KhuyenMai km = (KhuyenMai) cboKhuyenMai.getSelectedItem();

        HoaDon hd = new HoaDon();
        hd.setMaNV(currentUser.getMaNV());
        hd.setMaKH(kh != null ? kh.getMaKH() : "KH000");
        hd.setMaKM(km != null ? km.getMaKM() : null);
        hd.setTongTien(tong);
        hd.setGiamGia(giam);
        hd.setThanhToan(phaiTra);
        hd.setPhuongThucThanhToan(pt);

        try {
            String maHD = hdDAO.taoHoaDon(hd, gioHang);
            JOptionPane.showMessageDialog(this, "Thanh toán thành công! Đã tạo hóa đơn: " + maHD);
            gioHang.clear();
            txtTienKhachDua.setText("");
            refreshGioHang();
            loadSach(txtTimSach.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi lập hóa đơn: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}