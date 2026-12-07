package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ChiTietHoaDon;
import model.HoaDon;
import util.DBConnection;

public class HoaDonDAO {

    public String generateNewId() {
        String sql = "SELECT TOP 1 MaHD FROM HoaDon ORDER BY MaHD DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("MaHD").substring(2)) + 1;
                return String.format("HD%03d", num);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "HD001";
    }

    /**
     * Lập hóa đơn bằng Transaction: lưu hóa đơn, chi tiết và trừ tồn kho tự động
     */
    public String taoHoaDon(HoaDon hd, List<ChiTietHoaDon> listCT) throws Exception {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String maHD = generateNewId();
            hd.setMaHD(maHD);

            String sqlHD = "INSERT INTO HoaDon (MaHD, NgayLap, MaNV, MaKH, MaKM, TongTien, GiamGia, ThanhToan, PhuongThucThanhToan) "
                         + "VALUES (?, GETDATE(), ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement psHD = conn.prepareStatement(sqlHD)) {
                psHD.setString(1, maHD);
                psHD.setString(2, hd.getMaNV());
                psHD.setString(3, hd.getMaKH());
                psHD.setString(4, hd.getMaKM());
                psHD.setDouble(5, hd.getTongTien());
                psHD.setDouble(6, hd.getGiamGia());
                psHD.setDouble(7, hd.getThanhToan());
                psHD.setNString(8, hd.getPhuongThucThanhToan());
                psHD.executeUpdate();
            }

            String sqlCT = "INSERT INTO ChiTietHoaDon (MaHD, MaSach, SoLuong, DonGia) VALUES (?, ?, ?, ?)";
            String sqlTruKho = "UPDATE Sach SET SoLuongTon = SoLuongTon - ? WHERE MaSach = ? AND SoLuongTon >= ?";

            try (PreparedStatement psCT = conn.prepareStatement(sqlCT);
                 PreparedStatement psKho = conn.prepareStatement(sqlTruKho)) {
                for (ChiTietHoaDon ct : listCT) {
                    psCT.setString(1, maHD);
                    psCT.setString(2, ct.getMaSach());
                    psCT.setInt(3, ct.getSoLuong());
                    psCT.setDouble(4, ct.getDonGia());
                    psCT.executeUpdate();

                    psKho.setInt(1, ct.getSoLuong());
                    psKho.setString(2, ct.getMaSach());
                    psKho.setInt(3, ct.getSoLuong());
                    if (psKho.executeUpdate() == 0) {
                        throw new Exception("Sách [" + ct.getTenSach() + "] không đủ số lượng tồn kho!");
                    }
                }
            }

            conn.commit();
            return maHD;
        } catch (Exception e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<HoaDon> getByDateRange(String tuNgay, String denNgay) {
        List<HoaDon> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT hd.*, nv.HoTen AS TenNV, ISNULL(kh.HoTen, N'Khách lẻ') AS TenKH, ISNULL(km.TenKM, N'Không áp dụng') AS TenKM "
              + "FROM HoaDon hd "
              + "JOIN NhanVien nv ON hd.MaNV = nv.MaNV "
              + "LEFT JOIN KhachHang kh ON hd.MaKH = kh.MaKH "
              + "LEFT JOIN KhuyenMai km ON hd.MaKM = km.MaKM WHERE 1=1 ");

        if (tuNgay != null && !tuNgay.isEmpty()) sql.append(" AND CAST(hd.NgayLap AS DATE) >= ? ");
        if (denNgay != null && !denNgay.isEmpty()) sql.append(" AND CAST(hd.NgayLap AS DATE) <= ? ");
        sql.append(" ORDER BY hd.NgayLap DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (tuNgay != null && !tuNgay.isEmpty()) ps.setString(idx++, tuNgay);
            if (denNgay != null && !denNgay.isEmpty()) ps.setString(idx++, denNgay);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HoaDon hd = new HoaDon();
                    hd.setMaHD(rs.getString("MaHD"));
                    hd.setNgayLap(rs.getTimestamp("NgayLap"));
                    hd.setMaNV(rs.getString("MaNV"));
                    hd.setTenNV(rs.getNString("TenNV"));
                    hd.setMaKH(rs.getString("MaKH"));
                    hd.setTenKH(rs.getNString("TenKH"));
                    hd.setTenKM(rs.getNString("TenKM"));
                    hd.setTongTien(rs.getDouble("TongTien"));
                    hd.setGiamGia(rs.getDouble("GiamGia"));
                    hd.setThanhToan(rs.getDouble("ThanhToan"));
                    hd.setPhuongThucThanhToan(rs.getNString("PhuongThucThanhToan"));
                    list.add(hd);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<ChiTietHoaDon> getChiTiet(String maHD) {
        List<ChiTietHoaDon> list = new ArrayList<>();
        String sql = "SELECT ct.*, s.TenSach FROM ChiTietHoaDon ct JOIN Sach s ON ct.MaSach = s.MaSach WHERE ct.MaHD = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietHoaDon ct = new ChiTietHoaDon(
                        rs.getString("MaHD"),
                        rs.getString("MaSach"),
                        rs.getNString("TenSach"),
                        rs.getInt("SoLuong"),
                        rs.getDouble("DonGia")
                    );
                    ct.setThanhTien(rs.getDouble("ThanhTien"));
                    list.add(ct);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}