package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Sach;
import util.DBConnection;

public class SachDAO {

    private Sach mapRow(ResultSet rs) throws SQLException {
        Sach s = new Sach();
        s.setMaSach(rs.getString("MaSach"));
        s.setTenSach(rs.getNString("TenSach"));
        s.setMaTG(rs.getString("MaTG"));
        s.setTenTG(rs.getNString("TenTG"));
        s.setMaNXB(rs.getString("MaNXB"));
        s.setTenNXB(rs.getNString("TenNXB"));
        s.setMaTL(rs.getString("MaTL"));
        s.setTenTL(rs.getNString("TenTL"));
        s.setNamXuatBan(rs.getInt("NamXuatBan"));
        s.setNgonNgu(rs.getNString("NgonNgu"));
        s.setSoTrang(rs.getInt("SoTrang"));
        s.setGiaNhap(rs.getDouble("GiaNhap"));
        s.setGiaBan(rs.getDouble("GiaBan"));
        s.setSoLuongTon(rs.getInt("SoLuongTon"));
        s.setMoTa(rs.getNString("MoTa"));
        s.setTrangThai(rs.getBoolean("TrangThai"));
        return s;
    }

    public List<Sach> getAll(boolean onlyActive) {
        List<Sach> list = new ArrayList<>();
        String sql = "SELECT s.*, tg.TenTG, nxb.TenNXB, tl.TenTL "
                   + "FROM Sach s "
                   + "JOIN TacGia tg ON s.MaTG = tg.MaTG "
                   + "JOIN NhaXuatBan nxb ON s.MaNXB = nxb.MaNXB "
                   + "JOIN TheLoai tl ON s.MaTL = tl.MaTL "
                   + (onlyActive ? "WHERE s.TrangThai = 1 " : "")
                   + "ORDER BY s.MaSach";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Tìm kiếm sách đa tiêu chí: theo tên/mã sách, tác giả, thể loại, nhà xuất bản
     */
    public List<Sach> search(String keyword, String maTG, String maTL, String maNXB, boolean onlyActive) {
        List<Sach> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT s.*, tg.TenTG, nxb.TenNXB, tl.TenTL "
              + "FROM Sach s "
              + "JOIN TacGia tg ON s.MaTG = tg.MaTG "
              + "JOIN NhaXuatBan nxb ON s.MaNXB = nxb.MaNXB "
              + "JOIN TheLoai tl ON s.MaTL = tl.MaTL "
              + "WHERE (s.TenSach LIKE ? OR s.MaSach LIKE ?)");

        if (onlyActive) sql.append(" AND s.TrangThai = 1");
        if (maTG != null && !maTG.isEmpty()) sql.append(" AND s.MaTG = ?");
        if (maTL != null && !maTL.isEmpty()) sql.append(" AND s.MaTL = ?");
        if (maNXB != null && !maNXB.isEmpty()) sql.append(" AND s.MaNXB = ?");
        sql.append(" ORDER BY s.MaSach");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setNString(idx++, "%" + keyword + "%");
            ps.setString(idx++, "%" + keyword + "%");
            if (maTG != null && !maTG.isEmpty()) ps.setString(idx++, maTG);
            if (maTL != null && !maTL.isEmpty()) ps.setString(idx++, maTL);
            if (maNXB != null && !maNXB.isEmpty()) ps.setString(idx++, maNXB);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean existsId(String maSach) {
        String sql = "SELECT COUNT(*) FROM Sach WHERE MaSach = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSach);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public String generateNewId() {
        String sql = "SELECT TOP 1 MaSach FROM Sach ORDER BY MaSach DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("MaSach").substring(1)) + 1;
                return String.format("S%03d", num);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "S001";
    }

    public boolean insert(Sach s) {
        String sql = "INSERT INTO Sach (MaSach, TenSach, MaTG, MaNXB, MaTL, NamXuatBan, NgonNgu, SoTrang, GiaNhap, GiaBan, SoLuongTon, MoTa, TrangThai) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getMaSach());
            ps.setNString(2, s.getTenSach());
            ps.setString(3, s.getMaTG());
            ps.setString(4, s.getMaNXB());
            ps.setString(5, s.getMaTL());
            ps.setInt(6, s.getNamXuatBan());
            ps.setNString(7, s.getNgonNgu());
            ps.setInt(8, s.getSoTrang());
            ps.setDouble(9, s.getGiaNhap());
            ps.setDouble(10, s.getGiaBan());
            ps.setInt(11, s.getSoLuongTon());
            ps.setNString(12, s.getMoTa());
            ps.setBoolean(13, s.isTrangThai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean update(Sach s) {
        String sql = "UPDATE Sach SET TenSach=?, MaTG=?, MaNXB=?, MaTL=?, NamXuatBan=?, NgonNgu=?, SoTrang=?, "
                   + "GiaNhap=?, GiaBan=?, SoLuongTon=?, MoTa=?, TrangThai=? WHERE MaSach=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, s.getTenSach());
            ps.setString(2, s.getMaTG());
            ps.setString(3, s.getMaNXB());
            ps.setString(4, s.getMaTL());
            ps.setInt(5, s.getNamXuatBan());
            ps.setNString(6, s.getNgonNgu());
            ps.setInt(7, s.getSoTrang());
            ps.setDouble(8, s.getGiaNhap());
            ps.setDouble(9, s.getGiaBan());
            ps.setInt(10, s.getSoLuongTon());
            ps.setNString(11, s.getMoTa());
            ps.setBoolean(12, s.isTrangThai());
            ps.setString(13, s.getMaSach());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    /**
     * Ngừng kinh doanh sách (xóa mềm) để bảo toàn lịch sử hóa đơn
     */
    public boolean stopSelling(String maSach) {
        String sql = "UPDATE Sach SET TrangThai = 0 WHERE MaSach = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maSach);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
}