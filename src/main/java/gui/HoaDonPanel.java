package gui;

import dao.HoaDonDAO;
import java.awt.*;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import model.ChiTietHoaDon;
import model.HoaDon;
import util.UIStyle;

public class HoaDonPanel extends JPanel {

    private final HoaDonDAO hdDAO = new HoaDonDAO();
    private JTextField txtTuNgay, txtDenNgay;
    private JTable tblHoaDon, tblChiTiet;
    private DefaultTableModel modelHD, modelCT;
    private JTextArea txtHoaDonPreview;
    private List<HoaDon> dsHoaDon;

    public HoaDonPanel() {
        initComponents();
        loadHoaDon("", "");
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterBar.setBackground(Color.WHITE);
        filterBar.setBorder(BorderFactory.createTitledBorder("TÌM KIẾM HÓA ĐƠN THEO NGÀY (YYYY-MM-DD)"));

        txtTuNgay = new JTextField(10);
        txtDenNgay = new JTextField(10);
        JButton btnLoc = UIStyle.createButton("Lọc hóa đơn", UIStyle.PRIMARY_COLOR);
        JButton btnTatCa = UIStyle.createButton("Hiện tất cả", new Color(108, 117, 125));
        JButton btnXuatTxt = UIStyle.createButton("Xuất Hóa Đơn (.txt)", new Color(22, 101, 52));

        filterBar.add(new JLabel("Từ ngày:")); filterBar.add(txtTuNgay);
        filterBar.add(new JLabel("Đến ngày:")); filterBar.add(txtDenNgay);
        filterBar.add(btnLoc); filterBar.add(btnTatCa); filterBar.add(btnXuatTxt);
        add(filterBar, BorderLayout.NORTH);

        JPanel centerSplit = new JPanel(new GridLayout(1, 2, 10, 10));
        centerSplit.setBackground(UIStyle.BG_LIGHT);

        // Trái: Bảng hóa đơn & bảng chi tiết
        JPanel leftTables = new JPanel(new GridLayout(2, 1, 8, 8));
        leftTables.setBackground(UIStyle.BG_LIGHT);

        JPanel pHD = new JPanel(new BorderLayout());
        pHD.setBackground(Color.WHITE);
        pHD.setBorder(BorderFactory.createTitledBorder("DANH SÁCH HÓA ĐƠN"));
        modelHD = new DefaultTableModel(new String[]{"Mã HD", "Ngày lập", "Nhân viên", "Khách hàng", "Thanh toán", "PTTT"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblHoaDon = new JTable(modelHD);
        UIStyle.styleTable(tblHoaDon);
        pHD.add(new JScrollPane(tblHoaDon), BorderLayout.CENTER);

        JPanel pCT = new JPanel(new BorderLayout());
        pCT.setBackground(Color.WHITE);
        pCT.setBorder(BorderFactory.createTitledBorder("CHI TIẾT HÓA ĐƠN ĐANG CHỌN"));
        modelCT = new DefaultTableModel(new String[]{"Mã sách", "Tên sách", "SL", "Đơn giá", "Thành tiền"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblChiTiet = new JTable(modelCT);
        UIStyle.styleTable(tblChiTiet);
        pCT.add(new JScrollPane(tblChiTiet), BorderLayout.CENTER);

        leftTables.add(pHD);
        leftTables.add(pCT);
        centerSplit.add(leftTables);

        // Phải: Bản xem trước hóa đơn in
        JPanel rightPreview = new JPanel(new BorderLayout());
        rightPreview.setBackground(Color.WHITE);
        rightPreview.setBorder(BorderFactory.createTitledBorder(null, "BẢN IN HÓA ĐƠN BÁN SÁCH",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 14), UIStyle.PRIMARY_COLOR));
        txtHoaDonPreview = new JTextArea();
        txtHoaDonPreview.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtHoaDonPreview.setEditable(false);
        rightPreview.add(new JScrollPane(txtHoaDonPreview), BorderLayout.CENTER);
        centerSplit.add(rightPreview);

        add(centerSplit, BorderLayout.CENTER);

        tblHoaDon.getSelectionModel().addListSelectionListener(e -> {
            int row = tblHoaDon.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                hienThiChiTiet(dsHoaDon.get(row));
            }
        });

        btnLoc.addActionListener(e -> loadHoaDon(txtTuNgay.getText().trim(), txtDenNgay.getText().trim()));
        btnTatCa.addActionListener(e -> { txtTuNgay.setText(""); txtDenNgay.setText(""); loadHoaDon("", ""); });
        btnXuatTxt.addActionListener(e -> xuatFileTxt());
    }

    public void loadHoaDon(String tu, String den) {
        modelHD.setRowCount(0);
        modelCT.setRowCount(0);
        txtHoaDonPreview.setText("");
        dsHoaDon = hdDAO.getByDateRange(tu, den);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        for (HoaDon hd : dsHoaDon) {
            modelHD.addRow(new Object[]{
                hd.getMaHD(), sdf.format(hd.getNgayLap()), hd.getTenNV(), hd.getTenKH(),
                UIStyle.formatMoney(hd.getThanhToan()), hd.getPhuongThucThanhToan()
            });
        }
    }

    private void hienThiChiTiet(HoaDon hd) {
        modelCT.setRowCount(0);
        List<ChiTietHoaDon> list = hdDAO.getChiTiet(hd.getMaHD());
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

        sb.append("==================================================\n");
        sb.append("              NHÀ SÁCH TRI THỨC VIỆT              \n");
        sb.append("         ĐC: 15 Đinh Lễ, Hoàn Kiếm, Hà Nội        \n");
        sb.append("==================================================\n");
        sb.append("Mã hóa đơn : ").append(hd.getMaHD()).append("\n");
        sb.append("Ngày lập   : ").append(sdf.format(hd.getNgayLap())).append("\n");
        sb.append("Thu ngân   : ").append(hd.getTenNV()).append("\n");
        sb.append("Khách hàng : ").append(hd.getTenKH()).append("\n");
        sb.append("Thanh toán : ").append(hd.getPhuongThucThanhToan()).append("\n");
        sb.append("--------------------------------------------------\n");
        sb.append(String.format("%-24s %4s %10s %10s\n", "Tên sách", "SL", "Đơn giá", "T.Tiền"));
        sb.append("--------------------------------------------------\n");

        for (ChiTietHoaDon ct : list) {
            modelCT.addRow(new Object[]{
                ct.getMaSach(), ct.getTenSach(), ct.getSoLuong(),
                UIStyle.formatMoney(ct.getDonGia()), UIStyle.formatMoney(ct.getThanhTien())
            });
            String ten = ct.getTenSach().length() > 23 ? ct.getTenSach().substring(0, 20) + "..." : ct.getTenSach();
            sb.append(String.format("%-24s %4d %10.0f %10.0f\n", ten, ct.getSoLuong(), ct.getDonGia(), ct.getThanhTien()));
        }

        sb.append("--------------------------------------------------\n");
        sb.append(String.format("Tổng tiền hàng : %28s\n", UIStyle.formatMoney(hd.getTongTien())));
        sb.append(String.format("Giảm giá       : %28s\n", UIStyle.formatMoney(hd.getGiamGia())));
        sb.append(String.format("THÀNH TIỀN     : %28s\n", UIStyle.formatMoney(hd.getThanhToan())));
        sb.append("==================================================\n");
        sb.append("       Cảm ơn quý khách và hẹn gặp lại!           \n");
        txtHoaDonPreview.setText(sb.toString());
    }

    private void xuatFileTxt() {
        if (txtHoaDonPreview.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hóa đơn để xuất file!");
            return;
        }
        int row = tblHoaDon.getSelectedRow();
        String fileName = "HoaDon_" + dsHoaDon.get(row).getMaHD() + ".txt";
        try (FileWriter fw = new FileWriter(fileName)) {
            fw.write(txtHoaDonPreview.getText());
            JOptionPane.showMessageDialog(this, "Đã xuất hóa đơn ra tệp: " + fileName);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi xuất file: " + e.getMessage());
        }
    }
}