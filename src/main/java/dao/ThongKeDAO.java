package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import util.DBConnection;

public class ThongKeDAO {

    /**
     * Thống kê doanh thu và lợi nhuận theo Ngày / Tháng / Năm
     */
    public List<Object[]> getDoanhThuLoiNhuan(String loai) {
        List<Object[]> list = new ArrayList<>();
        String groupExpr;
        switch (loai) {
            case "NGAY": groupExpr = "CONVERT(VARCHAR(10), hd.NgayLap, 103)"; break;
            case "NAM":  groupExpr = "CAST(YEAR(hd.NgayLap) AS VARCHAR(4))"; break;
            default:     groupExpr = "FORMAT(hd.NgayLap, 'MM/yyyy')"; break;
        }

        String sql = "SELECT " + groupExpr + " AS ThoiGian, "
                   + "COUNT(DISTINCT hd.MaHD) AS SoHoaDon, "
                   + "SUM(ct.ThanhTien) AS TongDoanhThu, "
                   + "SUM(ct.SoLuong * s.GiaNhap) AS TongVon, "
                   + "SUM(ct.ThanhTien - (ct.SoLuong * s.GiaNhap)) AS LoiNhuan "
                   + "FROM HoaDon hd "
                   + "JOIN ChiTietHoaDon ct ON hd.MaHD = ct.MaHD "
                   + "JOIN Sach s ON ct.MaSach = s.MaSach "
                   + "GROUP BY " + groupExpr + " "
                   + "ORDER BY MIN(hd.NgayLap) DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("ThoiGian"),
                    rs.getInt("SoHoaDon"),
                    rs.getDouble("TongDoanhThu"),
                    rs.getDouble("TongVon"),
                    rs.getDouble("LoiNhuan")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Top đầu sách bán chạy nhất
     */
    public List<Object[]> getTopSachBanChay() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT s.MaSach, s.TenSach, tg.TenTG, tl.TenTL, "
                   + "SUM(ct.SoLuong) AS TongBan, SUM(ct.ThanhTien) AS DoanhThu "
                   + "FROM ChiTietHoaDon ct "
                   + "JOIN Sach s ON ct.MaSach = s.MaSach "
                   + "JOIN TacGia tg ON s.MaTG = tg.MaTG "
                   + "JOIN TheLoai tl ON s.MaTL = tl.MaTL "
                   + "GROUP BY s.MaSach, s.TenSach, tg.TenTG, tl.TenTL "
                   + "ORDER BY TongBan DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("MaSach"),
                    rs.getNString("TenSach"),
                    rs.getNString("TenTG"),
                    rs.getNString("TenTL"),
                    rs.getInt("TongBan"),
                    rs.getDouble("DoanhThu")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Thống kê doanh thu & số lượng theo Thể loại sách
     */
    public List<Object[]> getThongKeTheoTheLoai() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT tl.TenTL, COUNT(DISTINCT s.MaSach) AS SoDauSach, "
                   + "ISNULL(SUM(ct.SoLuong), 0) AS DaBan, "
                   + "ISNULL(SUM(ct.ThanhTien), 0) AS DoanhThu "
                   + "FROM TheLoai tl "
                   + "LEFT JOIN Sach s ON tl.MaTL = s.MaTL "
                   + "LEFT JOIN ChiTietHoaDon ct ON s.MaSach = ct.MaSach "
                   + "GROUP BY tl.TenTL ORDER BY DoanhThu DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getNString("TenTL"),
                    rs.getInt("SoDauSach"),
                    rs.getInt("DaBan"),
                    rs.getDouble("DoanhThu")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}