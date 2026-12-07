package gui;

import dao.NhanVienDAO;
import dao.TaiKhoanDAO;
import java.awt.*;
import java.sql.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.NhanVien;
import model.TaiKhoan;
import util.UIStyle;

public class NhanVienTaiKhoanPanel extends JPanel {

    private final NhanVienDAO nvDAO = new NhanVienDAO();
    private final TaiKhoanDAO tkDAO = new TaiKhoanDAO();

    private JTextField txtMaNV, txtHoTen, txtNgaySinh, txtSDT, txtDiaChi, txtChucVu;
    private JComboBox<String> cboGioiTinh;
    private JTable tblNV, tblTK;
    private DefaultTableModel modelNV, modelTK;

    private JTextField txtMaTK, txtUser, txtPass;
    private JComboBox<String> cboVaiTro;
    private JComboBox<NhanVien> cboNhanVien;
    private JCheckBox chkTrangThai;

    public NhanVienTaiKhoanPanel() {
        setLayout(new GridLayout(1, 2, 12, 12));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(createNhanVienPanel());
        add(createTaiKhoanPanel());
        loadAll();
    }

    private JPanel createNhanVienPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createTitledBorder("QUẢN LÝ NHÂN VIÊN"));

        JPanel form = new JPanel(new GridLayout(4, 4, 6, 6));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        txtMaNV = new JTextField(); txtMaNV.setEditable(false);
        txtHoTen = new JTextField();
        cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        txtNgaySinh = new JTextField("2000-01-01");
        txtSDT = new JTextField();
        txtChucVu = new JTextField("Nhân viên bán sách");
        txtDiaChi = new JTextField();

        form.add(new JLabel("Mã NV:")); form.add(txtMaNV);
        form.add(new JLabel("Họ tên (*):")); form.add(txtHoTen);
        form.add(new JLabel("Giới tính:")); form.add(cboGioiTinh);
        form.add(new JLabel("Ngày sinh:")); form.add(txtNgaySinh);
        form.add(new JLabel("SĐT (*):")); form.add(txtSDT);
        form.add(new JLabel("Chức vụ:")); form.add(txtChucVu);
        form.add(new JLabel("Địa chỉ:")); form.add(txtDiaChi);
        form.add(new JLabel()); form.add(new JLabel());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btns.setBackground(Color.WHITE);
        JButton btnThem = UIStyle.createButton("Thêm NV", new Color(22, 101, 52));
        JButton btnSua = UIStyle.createButton("Cập nhật", new Color(217, 119, 6));
        JButton btnXoa = UIStyle.createButton("Xóa NV", new Color(192, 57, 43));
        btns.add(btnThem); btns.add(btnSua); btns.add(btnXoa);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.add(form, BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);

        modelNV = new DefaultTableModel(new String[]{"Mã NV", "Họ tên", "Giới tính", "Ngày sinh", "SĐT", "Chức vụ", "Địa chỉ"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblNV = new JTable(modelNV);
        UIStyle.styleTable(tblNV);
        p.add(new JScrollPane(tblNV), BorderLayout.CENTER);

        tblNV.getSelectionModel().addListSelectionListener(e -> {
            int r = tblNV.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) {
                txtMaNV.setText(modelNV.getValueAt(r, 0).toString());
                txtHoTen.setText(modelNV.getValueAt(r, 1).toString());
                cboGioiTinh.setSelectedItem(modelNV.getValueAt(r, 2).toString());
                txtNgaySinh.setText(String.valueOf(modelNV.getValueAt(r, 3)));
                txtSDT.setText(modelNV.getValueAt(r, 4).toString());
                txtChucVu.setText(modelNV.getValueAt(r, 5).toString());
                txtDiaChi.setText(String.valueOf(modelNV.getValueAt(r, 6)));
            }
        });

        btnThem.addActionListener(e -> {
            if (txtHoTen.getText().trim().isEmpty() || txtSDT.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Họ tên và SĐT không được trống!");
                return;
            }
            try {
                Date ns = Date.valueOf(txtNgaySinh.getText().trim());
                NhanVien nv = new NhanVien(null, txtHoTen.getText().trim(), cboGioiTinh.getSelectedItem().toString(),
                        ns, txtSDT.getText().trim(), txtDiaChi.getText().trim(), txtChucVu.getText().trim());
                if (nvDAO.insert(nv)) { JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công!"); loadAll(); }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Ngày sinh phải theo định dạng YYYY-MM-DD!"); }
        });

        btnSua.addActionListener(e -> {
            if (txtMaNV.getText().isEmpty()) return;
            try {
                Date ns = Date.valueOf(txtNgaySinh.getText().trim());
                NhanVien nv = new NhanVien(txtMaNV.getText(), txtHoTen.getText().trim(), cboGioiTinh.getSelectedItem().toString(),
                        ns, txtSDT.getText().trim(), txtDiaChi.getText().trim(), txtChucVu.getText().trim());
                if (nvDAO.update(nv)) { JOptionPane.showMessageDialog(this, "Cập nhật thành công!"); loadAll(); }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi ngày sinh!"); }
        });

        btnXoa.addActionListener(e -> {
            if (txtMaNV.getText().isEmpty()) return;
            if (nvDAO.delete(txtMaNV.getText())) {
                JOptionPane.showMessageDialog(this, "Đã xóa nhân viên!"); loadAll();
            } else {
                JOptionPane.showMessageDialog(this, "Không thể xóa nhân viên đang có tài khoản hoặc hóa đơn!");
            }
        });

        return p;
    }

    private JPanel createTaiKhoanPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createTitledBorder("CẤP TÀI KHOẢN & PHÂN QUYỀN"));

        JPanel form = new JPanel(new GridLayout(3, 4, 6, 6));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        txtMaTK = new JTextField(); txtMaTK.setEditable(false);
        txtUser = new JTextField();
        txtPass = new JTextField("123456");
        cboVaiTro = new JComboBox<>(new String[]{"nhanvien", "admin"});
        cboNhanVien = new JComboBox<>();
        chkTrangThai = new JCheckBox("Hoạt động", true);
        chkTrangThai.setBackground(Color.WHITE);

        form.add(new JLabel("Mã TK:")); form.add(txtMaTK);
        form.add(new JLabel("Nhân viên:")); form.add(cboNhanVien);
        form.add(new JLabel("Tên ĐN (*):")); form.add(txtUser);
        form.add(new JLabel("Mật khẩu (*):")); form.add(txtPass);
        form.add(new JLabel("Vai trò:")); form.add(cboVaiTro);
        form.add(new JLabel("Trạng thái:")); form.add(chkTrangThai);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btns.setBackground(Color.WHITE);
        JButton btnCapTK = UIStyle.createButton("Tạo tài khoản", UIStyle.PRIMARY_COLOR);
        JButton btnSuaTK = UIStyle.createButton("Cập nhật quyền/MK", new Color(217, 119, 6));
        btns.add(btnCapTK); btns.add(btnSuaTK);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.add(form, BorderLayout.CENTER);
        top.add(btns, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);

        modelTK = new DefaultTableModel(new String[]{"Mã TK", "Tên đăng nhập", "Mật khẩu", "Vai trò", "Nhân viên", "Trạng thái"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblTK = new JTable(modelTK);
        UIStyle.styleTable(tblTK);
        p.add(new JScrollPane(tblTK), BorderLayout.CENTER);

        tblTK.getSelectionModel().addListSelectionListener(e -> {
            int r = tblTK.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) {
                txtMaTK.setText(modelTK.getValueAt(r, 0).toString());
                txtUser.setText(modelTK.getValueAt(r, 1).toString());
                txtPass.setText(modelTK.getValueAt(r, 2).toString());
                cboVaiTro.setSelectedItem(modelTK.getValueAt(r, 3).toString());
                chkTrangThai.setSelected("Hoạt động".equals(modelTK.getValueAt(r, 5).toString()));
            }
        });

        btnCapTK.addActionListener(e -> {
            if (txtUser.getText().trim().isEmpty() || txtPass.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nhập tên đăng nhập và mật khẩu!");
                return;
            }
            NhanVien nv = (NhanVien) cboNhanVien.getSelectedItem();
            TaiKhoan tk = new TaiKhoan(null, txtUser.getText().trim(), txtPass.getText().trim(),
                    cboVaiTro.getSelectedItem().toString(), nv.getMaNV(), nv.getHoTen(), chkTrangThai.isSelected());
            if (tkDAO.insert(tk)) {
                JOptionPane.showMessageDialog(this, "Tạo tài khoản thành công!");
                loadAll();
            } else {
                JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnSuaTK.addActionListener(e -> {
            if (txtMaTK.getText().isEmpty()) return;
            TaiKhoan tk = new TaiKhoan(txtMaTK.getText(), txtUser.getText().trim(), txtPass.getText().trim(),
                    cboVaiTro.getSelectedItem().toString(), null, null, chkTrangThai.isSelected());
            if (tkDAO.update(tk)) {
                JOptionPane.showMessageDialog(this, "Cập nhật tài khoản thành công!");
                loadAll();
            }
        });

        return p;
    }

    public void loadAll() {
        modelNV.setRowCount(0);
        cboNhanVien.removeAllItems();
        for (NhanVien nv : nvDAO.getAll()) {
            modelNV.addRow(new Object[]{nv.getMaNV(), nv.getHoTen(), nv.getGioiTinh(), nv.getNgaySinh(), nv.getSoDienThoai(), nv.getChucVu(), nv.getDiaChi()});
            cboNhanVien.addItem(nv);
        }

        modelTK.setRowCount(0);
        for (TaiKhoan tk : tkDAO.getAll()) {
            modelTK.addRow(new Object[]{tk.getMaTK(), tk.getTenDangNhap(), tk.getMatKhau(), tk.getVaiTro(), tk.getTenNV(), tk.isTrangThai() ? "Hoạt động" : "Bị khóa"});
        }
    }
}