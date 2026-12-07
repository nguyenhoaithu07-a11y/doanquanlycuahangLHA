package gui;

import dao.NhaCungCapDAO;
import dao.PhieuNhapDAO;
import dao.SachDAO;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import util.UIStyle;

public class NhapHangPanel extends JPanel {

    private final TaiKhoan currentUser;
    private final NhaCungCapDAO nccDAO = new NhaCungCapDAO();
    private final SachDAO sachDAO = new SachDAO();
    private final PhieuNhapDAO pnDAO = new PhieuNhapDAO();

    private JComboBox<NhaCungCap> cboNCC;
    private JComboBox<Sach> cboSach;
    private JTextField txtSoLuong, txtGiaNhap;
    private JTable tblChiTiet, tblLichSu;
    private DefaultTableModel modelCT, modelLS;
    private JLabel lblTongNhap;

    private final List<ChiTietPhieuNhap> dsNhap = new ArrayList<>();

    public NhapHangPanel(TaiKhoan user) {
        this.currentUser = user;
        initComponents();
        reloadData();
    }

    private void initComponents() {
        setLayout(new GridLayout(1, 2, 12, 12));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Trái: Lập phiếu nhập mới
        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBackground(Color.WHITE);
        left.setBorder(BorderFactory.createTitledBorder("LẬP PHIẾU NHẬP SÁCH TỪ NHÀ CUNG CẤP"));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        cboNCC = new JComboBox<>();
        cboSach = new JComboBox<>();
        txtSoLuong = new JTextField("10");
        txtGiaNhap = new JTextField();

        form.add(new JLabel("Nhà cung cấp:")); form.add(cboNCC);
        form.add(new JLabel("Chọn đầu sách:")); form.add(cboSach);
        form.add(new JLabel("Số lượng nhập (*):")); form.add(txtSoLuong);
        form.add(new JLabel("Đơn giá nhập VNĐ (*):")); form.add(txtGiaNhap);
        left.add(form, BorderLayout.NORTH);

        modelCT = new DefaultTableModel(new String[]{"Mã sách", "Tên sách", "Số lượng", "Giá nhập", "Thành tiền"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblChiTiet = new JTable(modelCT);
        UIStyle.styleTable(tblChiTiet);
        left.add(new JScrollPane(tblChiTiet), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setBackground(Color.WHITE);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btns.setBackground(Color.WHITE);
        JButton btnThem = UIStyle.createButton("Thêm vào phiếu", UIStyle.PRIMARY_COLOR);
        JButton btnXoa = UIStyle.createButton("Xóa dòng", new Color(192, 57, 43));
        lblTongNhap = new JLabel("Tổng nhập: 0 đ");
        lblTongNhap.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btns.add(btnThem); btns.add(btnXoa); btns.add(lblTongNhap);

        JButton btnLuuPhieu = UIStyle.createButton("XÁC NHẬN NHẬP KHO & CẬP NHẬT TỒN", new Color(22, 101, 52));
        bottom.add(btns, BorderLayout.CENTER);
        bottom.add(btnLuuPhieu, BorderLayout.SOUTH);
        left.add(bottom, BorderLayout.SOUTH);
        add(left);

        // Phải: Lịch sử phiếu nhập
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Color.WHITE);
        right.setBorder(BorderFactory.createTitledBorder("LỊCH SỬ PHIẾU NHẬP KHO"));
        modelLS = new DefaultTableModel(new String[]{"Mã PN", "Ngày nhập", "Nhà cung cấp", "Nhân viên", "Tổng tiền"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLichSu = new JTable(modelLS);
        UIStyle.styleTable(tblLichSu);
        right.add(new JScrollPane(tblLichSu), BorderLayout.CENTER);
        add(right);

        cboSach.addActionListener(e -> {
            Sach s = (Sach) cboSach.getSelectedItem();
            if (s != null) txtGiaNhap.setText(String.format("%.0f", s.getGiaNhap()));
        });

        btnThem.addActionListener(e -> {
            Sach s = (Sach) cboSach.getSelectedItem();
            if (s == null) return;
            try {
                int sl = Integer.parseInt(txtSoLuong.getText().trim());
                double gia = Double.parseDouble(txtGiaNhap.getText().trim());
                if (sl <= 0 || gia <= 0) throw new NumberFormatException();
                dsNhap.add(new ChiTietPhieuNhap(null, s.getMaSach(), s.getTenSach(), sl, gia));
                refreshTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Số lượng và đơn giá nhập phải là số dương!");
            }
        });

        btnXoa.addActionListener(e -> {
            int r = tblChiTiet.getSelectedRow();
            if (r >= 0) { dsNhap.remove(r); refreshTable(); }
        });

        btnLuuPhieu.addActionListener(e -> {
            if (dsNhap.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Phiếu nhập đang trống!");
                return;
            }
            NhaCungCap ncc = (NhaCungCap) cboNCC.getSelectedItem();
            PhieuNhap pn = new PhieuNhap();
            pn.setMaNCC(ncc.getMaNCC());
            pn.setMaNV(currentUser.getMaNV());
            double tong = 0;
            for (ChiTietPhieuNhap ct : dsNhap) tong += ct.getThanhTien();
            pn.setTongTien(tong);

            try {
                if (pnDAO.taoPhieuNhap(pn, dsNhap)) {
                    JOptionPane.showMessageDialog(this, "Nhập kho thành công! Đã cộng tồn kho và cập nhật giá nhập.");
                    dsNhap.clear();
                    refreshTable();
                    reloadData();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi nhập kho: " + ex.getMessage());
            }
        });
    }

    public void reloadData() {
        cboNCC.removeAllItems();
        for (NhaCungCap ncc : nccDAO.getAll()) cboNCC.addItem(ncc);

        cboSach.removeAllItems();
        for (Sach s : sachDAO.getAll(false)) cboSach.addItem(s);

        modelLS.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        for (PhieuNhap pn : pnDAO.getAll()) {
            modelLS.addRow(new Object[]{
                pn.getMaPN(), sdf.format(pn.getNgayNhap()), pn.getTenNCC(), pn.getTenNV(), UIStyle.formatMoney(pn.getTongTien())
            });
        }
    }

    private void refreshTable() {
        modelCT.setRowCount(0);
        double tong = 0;
        for (ChiTietPhieuNhap ct : dsNhap) {
            tong += ct.getThanhTien();
            modelCT.addRow(new Object[]{
                ct.getMaSach(), ct.getTenSach(), ct.getSoLuong(),
                UIStyle.formatMoney(ct.getDonGiaNhap()), UIStyle.formatMoney(ct.getThanhTien())
            });
        }
        lblTongNhap.setText("Tổng nhập: " + UIStyle.formatMoney(tong));
    }
}