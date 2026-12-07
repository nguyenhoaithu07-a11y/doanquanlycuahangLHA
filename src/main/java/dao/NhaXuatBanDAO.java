package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.NhaXuatBan;
import util.DBConnection;

public class NhaXuatBanDAO {

    public List<NhaXuatBan> getAll() {
        List<NhaXuatBan> list = new ArrayList<>();
        String sql = "SELECT * FROM NhaXuatBan ORDER BY MaNXB";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new NhaXuatBan(
                    rs.getString("MaNXB"),
                    rs.getNString("TenNXB"),
                    rs.getNString("DiaChi"),
                    rs.getString("SoDienThoai")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public String generateNewId() {
        String sql = "SELECT TOP 1 MaNXB FROM NhaXuatBan ORDER BY MaNXB DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("MaNXB").substring(3)) + 1;
                return String.format("NXB%03d", num);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "NXB001";
    }

    public boolean insert(NhaXuatBan nxb) {
        String sql = "INSERT INTO NhaXuatBan (MaNXB, TenNXB, DiaChi, SoDienThoai) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, generateNewId());
            ps.setNString(2, nxb.getTenNXB());
            ps.setNString(3, nxb.getDiaChi());
            ps.setString(4, nxb.getSoDienThoai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean update(NhaXuatBan nxb) {
        String sql = "UPDATE NhaXuatBan SET TenNXB = ?, DiaChi = ?, SoDienThoai = ? WHERE MaNXB = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, nxb.getTenNXB());
            ps.setNString(2, nxb.getDiaChi());
            ps.setString(3, nxb.getSoDienThoai());
            ps.setString(4, nxb.getMaNXB());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean isInUse(String maNXB) {
        String sql = "SELECT COUNT(*) FROM Sach WHERE MaNXB = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNXB);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return true;
    }

    public boolean delete(String maNXB) {
        if (isInUse(maNXB)) return false;
        String sql = "DELETE FROM NhaXuatBan WHERE MaNXB = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNXB);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
}