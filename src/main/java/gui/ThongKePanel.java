package gui;

import dao.ThongKeDAO;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import util.UIStyle;

public class ThongKePanel extends JPanel {

    private final ThongKeDAO tkDAO = new ThongKeDAO();
    private DefaultTableModel modelDoanhThu, modelTopSach, modelTheLoai;
    private JComboBox<String> cboLoaiTG;

    public ThongKePanel() {
        initComponents();
        loadAllStats("THANG");
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createTitledBorder("BÁO CÁO THỐNG KÊ DOANH THU & LỢI NHUẬN"));
        cboLoaiTG = new JComboBox<>(new String[]{"Theo Tháng", "Theo Ngày", "Theo Năm"});
        JButton btnXem = UIStyle.createButton("Xem thống kê", UIStyle.PRIMARY_COLOR);
        top.add(new JLabel("Kỳ báo cáo:")); top.add(cboLoaiTG); top.add(btnXem);
        add(top, BorderLayout.NORTH);

        JPanel mainGrid = new JPanel(new GridLayout(2, 1, 10, 10));
        mainGrid.setBackground(UIStyle.BG_LIGHT);

        // Bảng 1: Doanh thu & Lợi nhuận
        JPanel p1 = new JPanel(new BorderLayout());
        p1.setBackground(Color.WHITE);
        p1.setBorder(BorderFactory.createTitledBorder("1. DOANH THU & LỢI NHUẬN (DOANH THU - GIÁ NHẬP)"));
        modelDoanhThu = new DefaultTableModel(new String[]{"Thời gian", "Số hóa đơn", "Tổng doanh thu", "Tổng tiền vốn", "Lợi nhuận ròng"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl1 = new JTable(modelDoanhThu);
        UIStyle.styleTable(tbl1);
        p1.add(new JScrollPane(tbl1), BorderLayout.CENTER);
        mainGrid.add(p1);

        // Hàng dưới chia đôi: Top sách bán chạy & Thống kê theo thể loại
        JPanel bottomSplit = new JPanel(new GridLayout(1, 2, 10, 10));
        bottomSplit.setBackground(UIStyle.BG_LIGHT);

        JPanel p2 = new JPanel(new BorderLayout());
        p2.setBackground(Color.WHITE);
        p2.setBorder(BorderFactory.createTitledBorder("2. TOP ĐẦU SÁCH BÁN CHẠY NHẤT"));
        modelTopSach = new DefaultTableModel(new String[]{"Mã sách", "Tên sách", "Tác giả", "Thể loại", "Đã bán", "Doanh thu"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl2 = new JTable(modelTopSach);
        UIStyle.styleTable(tbl2);
        p2.add(new JScrollPane(tbl2), BorderLayout.CENTER);

        JPanel p3 = new JPanel(new BorderLayout());
        p3.setBackground(Color.WHITE);
        p3.setBorder(BorderFactory.createTitledBorder("3. THỐNG KÊ THEO THỂ LOẠI SÁCH"));
        modelTheLoai = new DefaultTableModel(new String[]{"Thể loại", "Số đầu sách", "Số cuốn đã bán", "Doanh thu"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tbl3 = new JTable(modelTheLoai);
        UIStyle.styleTable(tbl3);
        p3.add(new JScrollPane(tbl3), BorderLayout.CENTER);

        bottomSplit.add(p2);
        bottomSplit.add(p3);
        mainGrid.add(bottomSplit);
        add(mainGrid, BorderLayout.CENTER);

        btnXem.addActionListener(e -> {
            String sel = (String) cboLoaiTG.getSelectedItem();
            if ("Theo Ngày".equals(sel)) loadAllStats("NGAY");
            else if ("Theo Năm".equals(sel)) loadAllStats("NAM");
            else loadAllStats("THANG");
        });
    }

    public void loadAllStats(String loai) {
        modelDoanhThu.setRowCount(0);
        for (Object[] r : tkDAO.getDoanhThuLoiNhuan(loai)) {
            modelDoanhThu.addRow(new Object[]{
                r[0], r[1], UIStyle.formatMoney((double) r[2]),
                UIStyle.formatMoney((double) r[3]), UIStyle.formatMoney((double) r[4])
            });
        }

        modelTopSach.setRowCount(0);
        for (Object[] r : tkDAO.getTopSachBanChay()) {
            modelTopSach.addRow(new Object[]{
                r[0], r[1], r[2], r[3], r[4], UIStyle.formatMoney((double) r[5])
            });
        }

        modelTheLoai.setRowCount(0);
        for (Object[] r : tkDAO.getThongKeTheoTheLoai()) {
            modelTheLoai.addRow(new Object[]{
                r[0], r[1], r[2], UIStyle.formatMoney((double) r[3])
            });
        }
    }
}