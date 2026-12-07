package gui;

import dao.NhaXuatBanDAO;
import dao.SachDAO;
import dao.TacGiaDAO;
import dao.TheLoaiDAO;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.*;
import util.UIStyle;

public class SachPanel extends JPanel {

    private final SachDAO sachDAO = new SachDAO();
    private final TacGiaDAO tgDAO = new TacGiaDAO();
    private final NhaXuatBanDAO nxbDAO = new NhaXuatBanDAO();
    private final TheLoaiDAO tlDAO = new TheLoaiDAO();

    private JTextField txtMaSach, txtTenSach, txtNamXB, txtNgonNgu, txtSoTrang, txtGiaNhap, txtGiaBan, txtTon, txtMoTa, txtTim;
    private JComboBox<TacGia> cboTG, cboLocTG;
    private JComboBox<NhaXuatBan> cboNXB, cboLocNXB;
    private JComboBox<TheLoai> cboTL, cboLocTL;
    private JCheckBox chkKinhDoanh;
    private JTable table;
    private DefaultTableModel tableModel;

    public SachPanel() {
        initComponents();
        reloadCombos();
        loadData("", "", "", "");
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createTitledBorder(null, "THÔNG TIN SÁCH (Dòng màu đỏ nhạt: Sắp hết hàng <= 5 cuốn)",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), UIStyle.PRIMARY_COLOR));

        JPanel grid = new JPanel(new GridLayout(4, 6, 8, 8));
        grid.setBackground(Color.WHITE);
        grid.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        txtMaSach = new JTextField(sachDAO.generateNewId());
        txtTenSach = new JTextField();
        cboTG = new JComboBox<>();
        cboNXB = new JComboBox<>();
        cboTL = new JComboBox<>();
        txtNamXB = new JTextField("2024");
        txtNgonNgu = new JTextField("Tiếng Việt");
        txtSoTrang = new JTextField("200");
        txtGiaNhap = new JTextField();
        txtGiaBan = new JTextField();
        txtTon = new JTextField("10");
        txtMoTa = new JTextField();
        chkKinhDoanh = new JCheckBox("Đang kinh doanh", true);
        chkKinhDoanh.setBackground(Color.WHITE);

        grid.add(new JLabel("Mã sách (*):")); grid.add(txtMaSach);
        grid.add(new JLabel("Tên sách (*):")); grid.add(txtTenSach);
        grid.add(new JLabel("Thể loại (*):")); grid.add(cboTL);

        grid.add(new JLabel("Tác giả (*):")); grid.add(cboTG);
        grid.add(new JLabel("Nhà xuất bản (*):")); grid.add(cboNXB);
        grid.add(new JLabel("Năm XB (*):")); grid.add(txtNamXB);

        grid.add(new JLabel("Ngôn ngữ:")); grid.add(txtNgonNgu);
        grid.add(new JLabel("Số trang (*):")); grid.add(txtSoTrang);
        grid.add(new JLabel("Số lượng tồn (*):")); grid.add(txtTon);

        grid.add(new JLabel("Giá nhập (*):")); grid.add(txtGiaNhap);
        grid.add(new JLabel("Giá bán (*):")); grid.add(txtGiaBan);
        grid.add(new JLabel("Trạng thái:")); grid.add(chkKinhDoanh);

        topPanel.add(grid, BorderLayout.CENTER);

        // Thanh nút & Bộ lọc tìm kiếm
        JPanel actionContainer = new JPanel(new GridLayout(2, 1, 4, 6));
        actionContainer.setBackground(Color.WHITE);
        actionContainer.setBorder(BorderFactory.createEmptyBorder(4, 10, 8, 10));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(Color.WHITE);
        JButton btnThem = UIStyle.createButton("Thêm sách", new Color(22, 101, 52));
        JButton btnSua = UIStyle.createButton("Cập nhật", new Color(217, 119, 6));
        JButton btnNgung = UIStyle.createButton("Ngừng kinh doanh", new Color(192, 57, 43));
        JButton btnMoi = UIStyle.createButton("Làm mới form", new Color(108, 117, 125));
        btnRow.add(btnThem); btnRow.add(btnSua); btnRow.add(btnNgung); btnRow.add(btnMoi);

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filterRow.setBackground(Color.WHITE);
        txtTim = new JTextField(14);
        cboLocTL = new JComboBox<>();
        cboLocTG = new JComboBox<>();
        cboLocNXB = new JComboBox<>();
        JButton btnTim = UIStyle.createButton("Tìm kiếm", UIStyle.PRIMARY_COLOR);

        filterRow.add(new JLabel("Tên/Mã:")); filterRow.add(txtTim);
        filterRow.add(new JLabel("Thể loại:")); filterRow.add(cboLocTL);
        filterRow.add(new JLabel("Tác giả:")); filterRow.add(cboLocTG);
        filterRow.add(new JLabel("NXB:")); filterRow.add(cboLocNXB);
        filterRow.add(btnTim);

        actionContainer.add(btnRow);
        actionContainer.add(filterRow);
        topPanel.add(actionContainer, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Mã sách", "Tên sách", "Tác giả", "NXB", "Thể loại", "Năm XB", "Giá nhập", "Giá bán", "Tồn kho", "Trạng thái"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIStyle.styleTable(table);

        // Tô màu cảnh báo sách sắp hết hàng (Tồn kho <= 5)
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, isSel, hasFocus, row, col);
                if (!isSel) {
                    int ton = Integer.parseInt(t.getValueAt(row, 8).toString());
                    if (ton <= 5) {
                        c.setBackground(new Color(254, 226, 226));
                        c.setForeground(new Color(153, 27, 27));
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ==================== SỰ KIỆN ====================
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                String ma = tableModel.getValueAt(row, 0).toString();
                for (Sach s : sachDAO.getAll(false)) {
                    if (s.getMaSach().equals(ma)) {
                        fillForm(s);
                        break;
                    }
                }
            }
        });

        btnThem.addActionListener(e -> themSach());
        btnSua.addActionListener(e -> suaSach());
        btnNgung.addActionListener(e -> {
            String ma = txtMaSach.getText().trim();
            if (!sachDAO.existsId(ma)) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn sách trên bảng!");
                return;
            }
            if (sachDAO.stopSelling(ma)) {
                JOptionPane.showMessageDialog(this, "Đã chuyển sách sang trạng thái Ngừng kinh doanh!");
                loadData("", "", "", "");
            }
        });
        btnMoi.addActionListener(e -> clearForm());
        btnTim.addActionListener(e -> {
            TheLoai tl = (TheLoai) cboLocTL.getSelectedItem();
            TacGia tg = (TacGia) cboLocTG.getSelectedItem();
            NhaXuatBan nxb = (NhaXuatBan) cboLocNXB.getSelectedItem();
            loadData(txtTim.getText().trim(),
                    tg != null ? tg.getMaTG() : "",
                    tl != null ? tl.getMaTL() : "",
                    nxb != null ? nxb.getMaNXB() : "");
        });
    }

    public void reloadCombos() {
        cboTG.removeAllItems(); cboLocTG.removeAllItems();
        cboLocTG.addItem(new TacGia("", "-- Tất cả TG --", ""));
        for (TacGia tg : tgDAO.getAll()) { cboTG.addItem(tg); cboLocTG.addItem(tg); }

        cboNXB.removeAllItems(); cboLocNXB.removeAllItems();
        cboLocNXB.addItem(new NhaXuatBan("", "-- Tất cả NXB --", "", ""));
        for (NhaXuatBan nxb : nxbDAO.getAll()) { cboNXB.addItem(nxb); cboLocNXB.addItem(nxb); }

        cboTL.removeAllItems(); cboLocTL.removeAllItems();
        cboLocTL.addItem(new TheLoai("", "-- Tất cả TL --"));
        for (TheLoai tl : tlDAO.getAll()) { cboTL.addItem(tl); cboLocTL.addItem(tl); }
    }

    public void loadData(String kw, String maTG, String maTL, String maNXB) {
        tableModel.setRowCount(0);
        List<Sach> list = sachDAO.search(kw, maTG, maTL, maNXB, false);
        for (Sach s : list) {
            tableModel.addRow(new Object[]{
                s.getMaSach(), s.getTenSach(), s.getTenTG(), s.getTenNXB(), s.getTenTL(),
                s.getNamXuatBan(), UIStyle.formatMoney(s.getGiaNhap()), UIStyle.formatMoney(s.getGiaBan()),
                s.getSoLuongTon(), s.isTrangThai() ? "Đang bán" : "Ngừng bán"
            });
        }
    }

    private void fillForm(Sach s) {
        txtMaSach.setText(s.getMaSach());
        txtMaSach.setEditable(false);
        txtTenSach.setText(s.getTenSach());
        txtNamXB.setText(String.valueOf(s.getNamXuatBan()));
        txtNgonNgu.setText(s.getNgonNgu());
        txtSoTrang.setText(String.valueOf(s.getSoTrang()));
        txtGiaNhap.setText(String.format("%.0f", s.getGiaNhap()));
        txtGiaBan.setText(String.format("%.0f", s.getGiaBan()));
        txtTon.setText(String.valueOf(s.getSoLuongTon()));
        txtMoTa.setText(s.getMoTa());
        chkKinhDoanh.setSelected(s.isTrangThai());

        for (int i = 0; i < cboTG.getItemCount(); i++) {
            if (cboTG.getItemAt(i).getMaTG().equals(s.getMaTG())) { cboTG.setSelectedIndex(i); break; }
        }
        for (int i = 0; i < cboNXB.getItemCount(); i++) {
            if (cboNXB.getItemAt(i).getMaNXB().equals(s.getMaNXB())) { cboNXB.setSelectedIndex(i); break; }
        }
        for (int i = 0; i < cboTL.getItemCount(); i++) {
            if (cboTL.getItemAt(i).getMaTL().equals(s.getMaTL())) { cboTL.setSelectedIndex(i); break; }
        }
    }

    private Sach readForm() {
        String ma = txtMaSach.getText().trim();
        String ten = txtTenSach.getText().trim();
        if (ma.isEmpty() || ten.isEmpty() || txtGiaNhap.getText().trim().isEmpty() || txtGiaBan.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ các trường bắt buộc (*)!");
            return null;
        }
        try {
            int nam = Integer.parseInt(txtNamXB.getText().trim());
            int trang = Integer.parseInt(txtSoTrang.getText().trim());
            int ton = Integer.parseInt(txtTon.getText().trim());
            double gNhap = Double.parseDouble(txtGiaNhap.getText().trim());
            double gBan = Double.parseDouble(txtGiaBan.getText().trim());

            if (nam < 1900 || trang <= 0 || ton < 0 || gNhap <= 0 || gBan <= 0) {
                JOptionPane.showMessageDialog(this, "Năm XB >= 1900, số trang/giá phải > 0, tồn kho >= 0!");
                return null;
            }
            if (gBan < gNhap) {
                JOptionPane.showMessageDialog(this, "Giá bán không được nhỏ hơn giá nhập!");
                return null;
            }

            Sach s = new Sach();
            s.setMaSach(ma);
            s.setTenSach(ten);
            s.setMaTG(((TacGia) cboTG.getSelectedItem()).getMaTG());
            s.setMaNXB(((NhaXuatBan) cboNXB.getSelectedItem()).getMaNXB());
            s.setMaTL(((TheLoai) cboTL.getSelectedItem()).getMaTL());
            s.setNamXuatBan(nam);
            s.setNgonNgu(txtNgonNgu.getText().trim().isEmpty() ? "Tiếng Việt" : txtNgonNgu.getText().trim());
            s.setSoTrang(trang);
            s.setGiaNhap(gNhap);
            s.setGiaBan(gBan);
            s.setSoLuongTon(ton);
            s.setMoTa(txtMoTa.getText().trim());
            s.setTrangThai(chkKinhDoanh.isSelected());
            return s;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Các trường số (Năm XB, Số trang, Giá, Tồn) phải nhập đúng định dạng số!");
            return null;
        }
    }

    private void themSach() {
        Sach s = readForm();
        if (s == null) return;
        if (sachDAO.existsId(s.getMaSach())) {
            JOptionPane.showMessageDialog(this, "Mã sách [" + s.getMaSach() + "] đã tồn tại!", "Trùng mã", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (sachDAO.insert(s)) {
            JOptionPane.showMessageDialog(this, "Thêm sách mới thành công!");
            clearForm();
            loadData("", "", "", "");
        } else {
            JOptionPane.showMessageDialog(this, "Thêm sách thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void suaSach() {
        Sach s = readForm();
        if (s == null) return;
        if (sachDAO.update(s)) {
            JOptionPane.showMessageDialog(this, "Cập nhật thông tin sách thành công!");
            clearForm();
            loadData("", "", "", "");
        } else {
            JOptionPane.showMessageDialog(this, "Cập nhật thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        txtMaSach.setText(sachDAO.generateNewId());
        txtMaSach.setEditable(true);
        txtTenSach.setText("");
        txtNamXB.setText("2024");
        txtNgonNgu.setText("Tiếng Việt");
        txtSoTrang.setText("200");
        txtGiaNhap.setText("");
        txtGiaBan.setText("");
        txtTon.setText("10");
        txtMoTa.setText("");
        chkKinhDoanh.setSelected(true);
        table.clearSelection();
    }
}