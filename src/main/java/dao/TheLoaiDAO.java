package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.TheLoai;
import util.DBConnection;

public class TheLoaiDAO {

    public List<TheLoai> getAll() {
        List<TheLoai> list = new ArrayList<>();
        String sql = "SELECT * FROM TheLoai ORDER BY MaTL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new TheLoai(rs.getString("MaTL"), rs.getNString("TenTL")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public String generateNewId() {
        String sql = "SELECT TOP 1 MaTL FROM TheLoai ORDER BY MaTL DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("MaTL").substring(2)) + 1;
                return String.format("TL%03d", num);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "TL001";
    }

    public boolean insert(String tenTL) {
        String sql = "INSERT INTO TheLoai (MaTL, TenTL) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, generateNewId());
            ps.setNString(2, tenTL);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean update(TheLoai tl) {
        String sql = "UPDATE TheLoai SET TenTL = ? WHERE MaTL = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, tl.getTenTL());
            ps.setString(2, tl.getMaTL());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean isInUse(String maTL) {
        String sql = "SELECT COUNT(*) FROM Sach WHERE MaTL = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maTL);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return true;
    }

    public boolean delete(String maTL) {
        if (isInUse(maTL)) return false;
        String sql = "DELETE FROM TheLoai WHERE MaTL = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maTL);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
}