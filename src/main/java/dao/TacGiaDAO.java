package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.TacGia;
import util.DBConnection;

public class TacGiaDAO {

    public List<TacGia> getAll() {
        List<TacGia> list = new ArrayList<>();
        String sql = "SELECT * FROM TacGia ORDER BY MaTG";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new TacGia(rs.getString("MaTG"), rs.getNString("TenTG"), rs.getNString("QuocTich")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public String generateNewId() {
        String sql = "SELECT TOP 1 MaTG FROM TacGia ORDER BY MaTG DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("MaTG").substring(2)) + 1;
                return String.format("TG%03d", num);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "TG001";
    }

    public boolean insert(String tenTG, String quocTich) {
        String sql = "INSERT INTO TacGia (MaTG, TenTG, QuocTich) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, generateNewId());
            ps.setNString(2, tenTG);
            ps.setNString(3, quocTich);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean update(TacGia tg) {
        String sql = "UPDATE TacGia SET TenTG = ?, QuocTich = ? WHERE MaTG = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, tg.getTenTG());
            ps.setNString(2, tg.getQuocTich());
            ps.setString(3, tg.getMaTG());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean isInUse(String maTG) {
        String sql = "SELECT COUNT(*) FROM Sach WHERE MaTG = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maTG);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return true;
    }

    public boolean delete(String maTG) {
        if (isInUse(maTG)) return false;
        String sql = "DELETE FROM TacGia WHERE MaTG = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maTG);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
}