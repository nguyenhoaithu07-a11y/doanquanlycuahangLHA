package gui;

import dao.KhuyenMaiDAO;
import java.awt.*;
import java.sql.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.KhuyenMai;
import util.UIStyle;

public class KhuyenMaiPanel extends JPanel {

    private final KhuyenMaiDAO kmDAO = new KhuyenMaiDAO();
    private JTextField txtMaKM, txtTenKM, txtPhanTram, txtBatDau, txtKetThuc;
    private JCheckBox chkKichHoat;
    private JTable table;
    private DefaultTableModel tableModel;

    public KhuyenMaiPanel() {
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createTitledBorder("QUẢN LÝ CHƯƠNG TRÌNH KHUYẾN MÃI"));

        JPanel grid = new JPanel(new GridLayout(3, 4, 10, 8));
        grid.setBackground(Color.WHITE);
        grid.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        txtMaKM = new JTextField(); txtMaKM.setEditable(false);
        txtTenKM = new JTextField();
        txtPhanTram = new JTextField("10");
        txtBatDau = new JTextField("2026-01-01");
        txtKetThuc = new JTextField("2026-12-31");
        chkKichHoat = new JCheckBox("Kích hoạt chương trình", true);
        chkKichHoat.setBackground(Color.WHITE);

        grid.add(new JLabel("Mã KM:")); grid.add(txtMaKM);
        grid.add(new JLabel("Tên khuyến mãi (*):")); grid.add(txtTenKM);
        grid.add(new JLabel("Phần trăm giảm (0-100) (*):")); grid.add(txtPhanTram);
        grid.add(new JLabel("Trạng thái:")); grid.add(chkKichHoat);
        grid.add(new JLabel("Ngày bắt đầu (YYYY-MM-DD):")); grid.add(txtBatDau);
        grid.add(new JLabel("Ngày kết thúc (YYYY-MM-DD):")); grid.add(txtKetThuc);
        top.add(grid, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        btns.setBackground(Color.WHITE);
        JButton btnThem = UIStyle.createButton("Thêm KM", new Color(22, 101, 52));
        JButton btnSua = UIStyle.createButton("Cập nhật / Bật-Tắt", new Color(217, 119, 6));
        JButton btnMoi = UIStyle.createButton("Làm mới", new Color(108, 117, 125));
        btns.add(btnThem); btns.add(btnSua); btns.add(btnMoi);
        top.add(btns, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Mã KM", "Tên chương trình", "% Giảm", "Ngày bắt đầu", "Ngày kết thúc", "Trạng thái"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) {
                txtMaKM.setText(tableModel.getValueAt(r, 0).toString());
                txtTenKM.setText(tableModel.getValueAt(r, 1).toString());
                txtPhanTram.setText(tableModel.getValueAt(r, 2).toString());
                txtBatDau.setText(tableModel.getValueAt(r, 3).toString());
                txtKetThuc.setText(tableModel.getValueAt(r, 4).toString());
                chkKichHoat.setSelected("Đang kích hoạt".equals(tableModel.getValueAt(r, 5).toString()));
            }
        });

        btnThem.addActionListener(e -> {
            KhuyenMai km = readForm();
            if (km != null && kmDAO.insert(km)) {
                JOptionPane.showMessageDialog(this, "Thêm khuyến mãi thành công!");
                loadData();
            }
        });

        btnSua.addActionListener(e -> {
            if (txtMaKM.getText().isEmpty()) return;
            KhuyenMai km = readForm();
            if (km != null) {
                km.setMaKM(txtMaKM.getText());
                if (kmDAO.update(km)) {
                    JOptionPane.showMessageDialog(this, "Cập nhật khuyến mãi thành công!");
                    loadData();
                }
            }
        });

        btnMoi.addActionListener(e -> {
            txtMaKM.setText(""); txtTenKM.setText(""); txtPhanTram.setText("10");
            table.clearSelection();
        });
    }

    private KhuyenMai readForm() {
        try {
            String ten = txtTenKM.getText().trim();
            int pct = Integer.parseInt(txtPhanTram.getText().trim());
            Date bd = Date.valueOf(txtBatDau.getText().trim());
            Date kt = Date.valueOf(txtKetThuc.getText().trim());
            if (ten.isEmpty() || pct < 0 || pct > 100 || kt.before(bd)) {
                JOptionPane.showMessageDialog(this, "Kiểm tra lại tên KM, % giảm (0-100) và ngày kết thúc >= ngày bắt đầu!");
                return null;
            }
            return new KhuyenMai(null, ten, pct, bd, kt, chkKichHoat.isSelected());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Dữ liệu ngày (YYYY-MM-DD) hoặc % giảm không hợp lệ!");
            return null;
        }
    }

    public void loadData() {
        tableModel.setRowCount(0);
        for (KhuyenMai km : kmDAO.getAll()) {
            tableModel.addRow(new Object[]{
                km.getMaKM(), km.getTenKM(), km.getPhanTramGiam(),
                km.getNgayBatDau(), km.getNgayKetThuc(), km.isTrangThai() ? "Đang kích hoạt" : "Đã tắt"
            });
        }
    }
}