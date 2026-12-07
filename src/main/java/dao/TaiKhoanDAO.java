package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.TaiKhoan;
import util.DBConnection;

public class TaiKhoanDAO {

    /**
     * Kiểm tra đăng nhập và trả về thông tin tài khoản kèm tên nhân viên
     */
    public TaiKhoan dangNhap(String user, String pass) {
        String sql = "SELECT tk.*, nv.HoTen FROM TaiKhoan tk "
                   + "JOIN NhanVien nv ON tk.MaNV = nv.MaNV "
                   + "WHERE tk.TenDangNhap = ? AND tk.MatKhau = ? AND tk.TrangThai = 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, pass);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new TaiKhoan(
                        rs.getString("MaTK"),
                        rs.getString("TenDangNhap"),
                        rs.getString("MatKhau"),
                        rs.getString("VaiTro"),
                        rs.getString("MaNV"),
                        rs.getNString("HoTen"),
                        rs.getBoolean("TrangThai")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<TaiKhoan> getAll() {
        List<TaiKhoan> list = new ArrayList<>();
        String sql = "SELECT tk.*, nv.HoTen FROM TaiKhoan tk JOIN NhanVien nv ON tk.MaNV = nv.MaNV ORDER BY tk.MaTK";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new TaiKhoan(
                    rs.getString("MaTK"),
                    rs.getString("TenDangNhap"),
                    rs.getString("MatKhau"),
                    rs.getString("VaiTro"),
                    rs.getString("MaNV"),
                    rs.getNString("HoTen"),
                    rs.getBoolean("TrangThai")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public String generateNewId() {
        String sql = "SELECT TOP 1 MaTK FROM TaiKhoan ORDER BY MaTK DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("MaTK").substring(2)) + 1;
                return String.format("TK%03d", num);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "TK001";
    }

    public boolean insert(TaiKhoan tk) {
        String sql = "INSERT INTO TaiKhoan (MaTK, TenDangNhap, MatKhau, VaiTro, MaNV, TrangThai) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, generateNewId());
            ps.setString(2, tk.getTenDangNhap());
            ps.setString(3, tk.getMatKhau());
            ps.setString(4, tk.getVaiTro());
            ps.setString(5, tk.getMaNV());
            ps.setBoolean(6, tk.isTrangThai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean update(TaiKhoan tk) {
        String sql = "UPDATE TaiKhoan SET MatKhau = ?, VaiTro = ?, TrangThai = ? WHERE MaTK = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tk.getMatKhau());
            ps.setString(2, tk.getVaiTro());
            ps.setBoolean(3, tk.isTrangThai());
            ps.setString(4, tk.getMaTK());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }
}