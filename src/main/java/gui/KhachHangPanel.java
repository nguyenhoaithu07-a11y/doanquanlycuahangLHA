package gui;

import dao.KhachHangDAO;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import model.KhachHang;
import util.UIStyle;

public class KhachHangPanel extends JPanel {

    private final KhachHangDAO khDAO = new KhachHangDAO();
    private JTextField txtMaKH, txtHoTen, txtSDT, txtEmail, txtDiaChi, txtTim;
    private JTable table;
    private DefaultTableModel tableModel;

    public KhachHangPanel() {
        initComponents();
        loadData("");
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createTitledBorder(null, "QUẢN LÝ KHÁCH HÀNG",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), UIStyle.PRIMARY_COLOR));

        JPanel fields = new JPanel(new GridLayout(3, 4, 10, 8));
        fields.setBackground(Color.WHITE);
        fields.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        txtMaKH = new JTextField(); txtMaKH.setEditable(false);
        txtHoTen = new JTextField();
        txtSDT = new JTextField();
        txtEmail = new JTextField();
        txtDiaChi = new JTextField();

        fields.add(new JLabel("Mã KH:")); fields.add(txtMaKH);
        fields.add(new JLabel("Họ và tên (*):")); fields.add(txtHoTen);
        fields.add(new JLabel("Số điện thoại (*):")); fields.add(txtSDT);
        fields.add(new JLabel("Email:")); fields.add(txtEmail);
        fields.add(new JLabel("Địa chỉ:")); fields.add(txtDiaChi);
        fields.add(new JLabel()); fields.add(new JLabel());
        topPanel.add(fields, BorderLayout.CENTER);

        JPanel actionBar = new JPanel(new BorderLayout());
        actionBar.setBackground(Color.WHITE);
        actionBar.setBorder(BorderFactory.createEmptyBorder(4, 12, 8, 12));

        JPanel btnLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnLeft.setBackground(Color.WHITE);
        JButton btnThem = UIStyle.createButton("Thêm KH", new Color(22, 101, 52));
        JButton btnSua = UIStyle.createButton("Cập nhật", new Color(217, 119, 6));
        JButton btnXoa = UIStyle.createButton("Xóa KH", new Color(192, 57, 43));
        JButton btnMoi = UIStyle.createButton("Làm mới", new Color(108, 117, 125));
        btnLeft.add(btnThem); btnLeft.add(btnSua); btnLeft.add(btnXoa); btnLeft.add(btnMoi);

        JPanel searchRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchRight.setBackground(Color.WHITE);
        txtTim = new JTextField(16);
        JButton btnTim = UIStyle.createButton("Tìm SĐT / Tên", UIStyle.PRIMARY_COLOR);
        searchRight.add(new JLabel("Tra cứu:")); searchRight.add(txtTim); searchRight.add(btnTim);

        actionBar.add(btnLeft, BorderLayout.WEST);
        actionBar.add(searchRight, BorderLayout.EAST);
        topPanel.add(actionBar, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Mã KH", "Họ và tên", "Số điện thoại", "Email", "Địa chỉ"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                txtMaKH.setText(tableModel.getValueAt(row, 0).toString());
                txtHoTen.setText(tableModel.getValueAt(row, 1).toString());
                txtSDT.setText(tableModel.getValueAt(row, 2).toString());
                Object em = tableModel.getValueAt(row, 3);
                Object dc = tableModel.getValueAt(row, 4);
                txtEmail.setText(em != null ? em.toString() : "");
                txtDiaChi.setText(dc != null ? dc.toString() : "");
            }
        });

        btnThem.addActionListener(e -> {
            if (txtHoTen.getText().trim().isEmpty() || txtSDT.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Họ tên và SĐT không được trống!");
                return;
            }
            if (khDAO.insert(new KhachHang(null, txtHoTen.getText().trim(), txtSDT.getText().trim(), txtEmail.getText().trim(), txtDiaChi.getText().trim()))) {
                JOptionPane.showMessageDialog(this, "Thêm khách hàng thành công!");
                clearForm(); loadData("");
            } else {
                JOptionPane.showMessageDialog(this, "Số điện thoại đã tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnSua.addActionListener(e -> {
            if (txtMaKH.getText().isEmpty() || "KH000".equals(txtMaKH.getText())) return;
            if (khDAO.update(new KhachHang(txtMaKH.getText(), txtHoTen.getText().trim(), txtSDT.getText().trim(), txtEmail.getText().trim(), txtDiaChi.getText().trim()))) {
                JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
                clearForm(); loadData("");
            }
        });

        btnXoa.addActionListener(e -> {
            if (txtMaKH.getText().isEmpty() || "KH000".equals(txtMaKH.getText())) return;
            if (JOptionPane.showConfirmDialog(this, "Xóa khách hàng này?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                if (khDAO.delete(txtMaKH.getText())) {
                    JOptionPane.showMessageDialog(this, "Đã xóa khách hàng!");
                    clearForm(); loadData("");
                } else {
                    JOptionPane.showMessageDialog(this, "Không thể xóa khách hàng đã có hóa đơn!");
                }
            }
        });

        btnMoi.addActionListener(e -> clearForm());
        btnTim.addActionListener(e -> loadData(txtTim.getText().trim()));
    }

    public void loadData(String kw) {
        tableModel.setRowCount(0);
        List<KhachHang> list = kw.isEmpty() ? khDAO.getAll() : khDAO.searchByPhoneOrName(kw);
        for (KhachHang kh : list) {
            tableModel.addRow(new Object[]{kh.getMaKH(), kh.getHoTen(), kh.getSoDienThoai(), kh.getEmail(), kh.getDiaChi()});
        }
    }

    private void clearForm() {
        txtMaKH.setText(""); txtHoTen.setText(""); txtSDT.setText(""); txtEmail.setText(""); txtDiaChi.setText("");
        table.clearSelection();
    }
}