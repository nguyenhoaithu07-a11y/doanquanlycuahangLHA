package gui;

import dao.NhaXuatBanDAO;
import dao.TacGiaDAO;
import dao.TheLoaiDAO;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import util.UIStyle;

public class DanhMucSachPanel extends JPanel {

    private final TacGiaDAO tgDAO = new TacGiaDAO();
    private final NhaXuatBanDAO nxbDAO = new NhaXuatBanDAO();
    private final TheLoaiDAO tlDAO = new TheLoaiDAO();

    private DefaultTableModel modelTG, modelNXB, modelTL;
    private JTable tblTG, tblNXB, tblTL;
    private JTextField txtTenTG, txtQuocTich, txtTenNXB, txtDiaChiNXB, txtSdtNXB, txtTenTL;

    public DanhMucSachPanel() {
        setLayout(new GridLayout(1, 3, 10, 10));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(createTacGiaPanel());
        add(createNXBPanel());
        add(createTheLoaiPanel());
        loadAll();
    }

    private JPanel createTacGiaPanel() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createTitledBorder("1. QUẢN LÝ TÁC GIẢ"));

        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        txtTenTG = new JTextField();
        txtQuocTich = new JTextField("Việt Nam");
        JButton btnThem = UIStyle.createButton("Thêm", UIStyle.ACCENT_COLOR);
        JButton btnSua = UIStyle.createButton("Sửa", new Color(217, 119, 6));
        JButton btnXoa = UIStyle.createButton("Xóa", new Color(192, 57, 43));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        btns.setBackground(Color.WHITE);
        btns.add(btnThem); btns.add(btnSua); btns.add(btnXoa);

        form.add(new JLabel("Tên tác giả:")); form.add(txtTenTG);
        form.add(new JLabel("Quốc tịch:")); form.add(txtQuocTich);
        form.add(new JLabel("Thao tác:")); form.add(btns);
        p.add(form, BorderLayout.NORTH);

        modelTG = new DefaultTableModel(new String[]{"Mã TG", "Tên tác giả", "Quốc tịch"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblTG = new JTable(modelTG);
        UIStyle.styleTable(tblTG);
        p.add(new JScrollPane(tblTG), BorderLayout.CENTER);

        tblTG.getSelectionModel().addListSelectionListener(e -> {
            int r = tblTG.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) {
                txtTenTG.setText(modelTG.getValueAt(r, 1).toString());
                txtQuocTich.setText(modelTG.getValueAt(r, 2).toString());
            }
        });
        btnThem.addActionListener(e -> {
            if (txtTenTG.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(this, "Nhập tên tác giả!"); return; }
            if (tgDAO.insert(txtTenTG.getText().trim(), txtQuocTich.getText().trim())) { txtTenTG.setText(""); loadAll(); }
        });
        btnSua.addActionListener(e -> {
            int r = tblTG.getSelectedRow();
            if (r < 0) return;
            if (tgDAO.update(new TacGia(modelTG.getValueAt(r, 0).toString(), txtTenTG.getText().trim(), txtQuocTich.getText().trim()))) {
                txtTenTG.setText(""); loadAll();
            }
        });
        btnXoa.addActionListener(e -> {
            int r = tblTG.getSelectedRow();
            if (r < 0) return;
            String ma = modelTG.getValueAt(r, 0).toString();
            if (tgDAO.isInUse(ma)) {
                JOptionPane.showMessageDialog(this, "Không thể xóa tác giả đang có sách!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (tgDAO.delete(ma)) { txtTenTG.setText(""); loadAll(); }
        });
        return p;
    }

    private JPanel createNXBPanel() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createTitledBorder("2. QUẢN LÝ NHÀ XUẤT BẢN"));

        JPanel form = new JPanel(new GridLayout(4, 2, 6, 6));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        txtTenNXB = new JTextField();
        txtSdtNXB = new JTextField();
        txtDiaChiNXB = new JTextField();
        JButton btnThem = UIStyle.createButton("Thêm", UIStyle.ACCENT_COLOR);
        JButton btnSua = UIStyle.createButton("Sửa", new Color(217, 119, 6));
        JButton btnXoa = UIStyle.createButton("Xóa", new Color(192, 57, 43));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        btns.setBackground(Color.WHITE);
        btns.add(btnThem); btns.add(btnSua); btns.add(btnXoa);

        form.add(new JLabel("Tên NXB:")); form.add(txtTenNXB);
        form.add(new JLabel("Điện thoại:")); form.add(txtSdtNXB);
        form.add(new JLabel("Địa chỉ:")); form.add(txtDiaChiNXB);
        form.add(new JLabel("Thao tác:")); form.add(btns);
        p.add(form, BorderLayout.NORTH);

        modelNXB = new DefaultTableModel(new String[]{"Mã NXB", "Tên NXB", "SĐT", "Địa chỉ"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblNXB = new JTable(modelNXB);
        UIStyle.styleTable(tblNXB);
        p.add(new JScrollPane(tblNXB), BorderLayout.CENTER);

        tblNXB.getSelectionModel().addListSelectionListener(e -> {
            int r = tblNXB.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) {
                txtTenNXB.setText(modelNXB.getValueAt(r, 1).toString());
                txtSdtNXB.setText(String.valueOf(modelNXB.getValueAt(r, 2)));
                txtDiaChiNXB.setText(String.valueOf(modelNXB.getValueAt(r, 3)));
            }
        });
        btnThem.addActionListener(e -> {
            if (txtTenNXB.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(this, "Nhập tên NXB!"); return; }
            if (nxbDAO.insert(new NhaXuatBan(null, txtTenNXB.getText().trim(), txtDiaChiNXB.getText().trim(), txtSdtNXB.getText().trim()))) {
                txtTenNXB.setText(""); loadAll();
            }
        });
        btnSua.addActionListener(e -> {
            int r = tblNXB.getSelectedRow();
            if (r < 0) return;
            if (nxbDAO.update(new NhaXuatBan(modelNXB.getValueAt(r, 0).toString(), txtTenNXB.getText().trim(), txtDiaChiNXB.getText().trim(), txtSdtNXB.getText().trim()))) {
                txtTenNXB.setText(""); loadAll();
            }
        });
        btnXoa.addActionListener(e -> {
            int r = tblNXB.getSelectedRow();
            if (r < 0) return;
            String ma = modelNXB.getValueAt(r, 0).toString();
            if (nxbDAO.isInUse(ma)) {
                JOptionPane.showMessageDialog(this, "Không thể xóa NXB đang có sách!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (nxbDAO.delete(ma)) { txtTenNXB.setText(""); loadAll(); }
        });
        return p;
    }

    private JPanel createTheLoaiPanel() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createTitledBorder("3. QUẢN LÝ THỂ LOẠI SÁCH"));

        JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        txtTenTL = new JTextField();
        JButton btnThem = UIStyle.createButton("Thêm", UIStyle.ACCENT_COLOR);
        JButton btnSua = UIStyle.createButton("Sửa", new Color(217, 119, 6));
        JButton btnXoa = UIStyle.createButton("Xóa", new Color(192, 57, 43));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        btns.setBackground(Color.WHITE);
        btns.add(btnThem); btns.add(btnSua); btns.add(btnXoa);

        form.add(new JLabel("Tên thể loại:")); form.add(txtTenTL);
        form.add(new JLabel("Thao tác:")); form.add(btns);
        p.add(form, BorderLayout.NORTH);

        modelTL = new DefaultTableModel(new String[]{"Mã TL", "Tên thể loại"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblTL = new JTable(modelTL);
        UIStyle.styleTable(tblTL);
        p.add(new JScrollPane(tblTL), BorderLayout.CENTER);

        tblTL.getSelectionModel().addListSelectionListener(e -> {
            int r = tblTL.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) txtTenTL.setText(modelTL.getValueAt(r, 1).toString());
        });
        btnThem.addActionListener(e -> {
            if (txtTenTL.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(this, "Nhập tên thể loại!"); return; }
            if (tlDAO.insert(txtTenTL.getText().trim())) { txtTenTL.setText(""); loadAll(); }
        });
        btnSua.addActionListener(e -> {
            int r = tblTL.getSelectedRow();
            if (r < 0) return;
            if (tlDAO.update(new TheLoai(modelTL.getValueAt(r, 0).toString(), txtTenTL.getText().trim()))) {
                txtTenTL.setText(""); loadAll();
            }
        });
        btnXoa.addActionListener(e -> {
            int r = tblTL.getSelectedRow();
            if (r < 0) return;
            String ma = modelTL.getValueAt(r, 0).toString();
            if (tlDAO.isInUse(ma)) {
                JOptionPane.showMessageDialog(this, "Không thể xóa thể loại đang có sách!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (tlDAO.delete(ma)) { txtTenTL.setText(""); loadAll(); }
        });
        return p;
    }

    public void loadAll() {
        modelTG.setRowCount(0);
        for (TacGia tg : tgDAO.getAll()) modelTG.addRow(new Object[]{tg.getMaTG(), tg.getTenTG(), tg.getQuocTich()});

        modelNXB.setRowCount(0);
        for (NhaXuatBan nxb : nxbDAO.getAll()) modelNXB.addRow(new Object[]{nxb.getMaNXB(), nxb.getTenNXB(), nxb.getSoDienThoai(), nxb.getDiaChi()});

        modelTL.setRowCount(0);
        for (TheLoai tl : tlDAO.getAll()) modelTL.addRow(new Object[]{tl.getMaTL(), tl.getTenTL()});
    }
}