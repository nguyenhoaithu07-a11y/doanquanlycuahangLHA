package gui;

import java.awt.*;
import javax.swing.*;
import model.TaiKhoan;
import util.UIStyle;

public class MainForm extends JFrame {

    private final TaiKhoan currentUser;
    private CardLayout cardLayout;
    private JPanel contentPanel;

    private BanHangPanel banHangPanel;
    private SachPanel sachPanel;
    private DanhMucSachPanel danhMucSachPanel;
    private KhachHangPanel khachHangPanel;
    private HoaDonPanel hoaDonPanel;
    private KhuyenMaiPanel khuyenMaiPanel;
    private NhapHangPanel nhapHangPanel;
    private ThongKePanel thongKePanel;
    private NhanVienTaiKhoanPanel nvTkPanel;

    public MainForm(TaiKhoan tk) {
        this.currentUser = tk;
        initComponents();
    }

    private void initComponents() {
        setTitle("Hệ Thống Quản Lý Cửa Hàng Sách");
        setSize(1340, 780);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ==================== HEADER ====================
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIStyle.PRIMARY_COLOR);
        header.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JLabel lblBrand = new JLabel("HỆ THỐNG QUẢN LÝ NHÀ SÁCH");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBrand.setForeground(Color.WHITE);

        String roleText = "admin".equalsIgnoreCase(currentUser.getVaiTro()) ? "Quản trị viên" : "Nhân viên bán sách";
        JLabel lblUser = new JLabel("Người dùng: " + currentUser.getTenNV() + " [" + roleText + "]");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblUser.setForeground(new Color(220, 240, 255));

        header.add(lblBrand, BorderLayout.WEST);
        header.add(lblUser, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ==================== SIDEBAR MENU ====================
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(22, 42, 70));
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

        JButton btnBanHang = createMenuButton("Bán Hàng (POS)");
        JButton btnSach = createMenuButton("Quản Lý Sách");
        JButton btnDanhMuc = createMenuButton("Tác Giả / NXB / Thể Loại");
        JButton btnKhachHang = createMenuButton("Quản Lý Khách Hàng");
        JButton btnHoaDon = createMenuButton("Quản Lý Hóa Đơn");
        JButton btnKhuyenMai = createMenuButton("Quản Lý Khuyến Mãi");
        JButton btnNhapHang = createMenuButton("Nhập Hàng Kho");
        JButton btnThongKe = createMenuButton("Thống Kê Doanh Thu");
        JButton btnNhanVien = createMenuButton("Nhân Viên & Tài Khoản");
        JButton btnDangXuat = createMenuButton("Đăng Xuất");
        btnDangXuat.setBackground(new Color(185, 28, 28));

        sidebar.add(btnBanHang); sidebar.add(Box.createVerticalStrut(7));
        sidebar.add(btnSach); sidebar.add(Box.createVerticalStrut(7));
        sidebar.add(btnDanhMuc); sidebar.add(Box.createVerticalStrut(7));
        sidebar.add(btnKhachHang); sidebar.add(Box.createVerticalStrut(7));
        sidebar.add(btnHoaDon); sidebar.add(Box.createVerticalStrut(7));
        sidebar.add(btnKhuyenMai); sidebar.add(Box.createVerticalStrut(7));

        // Phân quyền: nhân viên không được vào Nhập hàng, Thống kê, Nhân viên
        boolean isAdmin = "admin".equalsIgnoreCase(currentUser.getVaiTro());
        if (isAdmin) {
            sidebar.add(btnNhapHang); sidebar.add(Box.createVerticalStrut(7));
            sidebar.add(btnThongKe); sidebar.add(Box.createVerticalStrut(7));
            sidebar.add(btnNhanVien); sidebar.add(Box.createVerticalStrut(7));
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnDangXuat);
        add(sidebar, BorderLayout.WEST);

        // ==================== CONTENT (CARD LAYOUT) ====================
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        banHangPanel = new BanHangPanel(currentUser);
        sachPanel = new SachPanel();
        danhMucSachPanel = new DanhMucSachPanel();
        khachHangPanel = new KhachHangPanel();
        hoaDonPanel = new HoaDonPanel();
        khuyenMaiPanel = new KhuyenMaiPanel();

        contentPanel.add(banHangPanel, "BANHANG");
        contentPanel.add(sachPanel, "SACH");
        contentPanel.add(danhMucSachPanel, "DANHMUC");
        contentPanel.add(khachHangPanel, "KHACHHANG");
        contentPanel.add(hoaDonPanel, "HOADON");
        contentPanel.add(khuyenMaiPanel, "KHUYENMAI");

        if (isAdmin) {
            nhapHangPanel = new NhapHangPanel(currentUser);
            thongKePanel = new ThongKePanel();
            nvTkPanel = new NhanVienTaiKhoanPanel();
            contentPanel.add(nhapHangPanel, "NHAPHANG");
            contentPanel.add(thongKePanel, "THONGKE");
            contentPanel.add(nvTkPanel, "NHANVIEN");
        }

        add(contentPanel, BorderLayout.CENTER);

        // ==================== SỰ KIỆN CHUYỂN MÀN HÌNH ====================
        btnBanHang.addActionListener(e -> {
            banHangPanel.reloadData();
            cardLayout.show(contentPanel, "BANHANG");
        });
        btnSach.addActionListener(e -> {
            sachPanel.reloadCombos();
            sachPanel.loadData("", "", "", "");
            cardLayout.show(contentPanel, "SACH");
        });
        btnDanhMuc.addActionListener(e -> {
            danhMucSachPanel.loadAll();
            cardLayout.show(contentPanel, "DANHMUC");
        });
        btnKhachHang.addActionListener(e -> {
            khachHangPanel.loadData("");
            cardLayout.show(contentPanel, "KHACHHANG");
        });
        btnHoaDon.addActionListener(e -> {
            hoaDonPanel.loadHoaDon("", "");
            cardLayout.show(contentPanel, "HOADON");
        });
        btnKhuyenMai.addActionListener(e -> {
            khuyenMaiPanel.loadData();
            cardLayout.show(contentPanel, "KHUYENMAI");
        });
        btnNhapHang.addActionListener(e -> {
            if (nhapHangPanel != null) {
                nhapHangPanel.reloadData();
                cardLayout.show(contentPanel, "NHAPHANG");
            }
        });
        btnThongKe.addActionListener(e -> {
            if (thongKePanel != null) {
                thongKePanel.loadAllStats("THANG");
                cardLayout.show(contentPanel, "THONGKE");
            }
        });
        btnNhanVien.addActionListener(e -> {
            if (nvTkPanel != null) {
                nvTkPanel.loadAll();
                cardLayout.show(contentPanel, "NHANVIEN");
            }
        });
        btnDangXuat.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                new LoginForm().setVisible(true);
                this.dispose();
            }
        });
    }

    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(38, 68, 108));
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}