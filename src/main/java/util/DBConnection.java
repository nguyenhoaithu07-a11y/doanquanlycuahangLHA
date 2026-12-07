package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Lớp tiện ích quản lý kết nối tới Microsoft SQL Server
 */
public class DBConnection {

    private static final String SERVER_NAME = "localhost";
    private static final String PORT = "1433";
    private static final String DB_NAME = "QuanLyCuaHangSach";
    private static final String USER = "sa";
    private static final String PASSWORD = "214204"; // Đổi mật khẩu sa của máy bạn tại đây

    private static final String URL = "jdbc:sqlserver://" + SERVER_NAME + ":" + PORT
            + ";databaseName=" + DB_NAME
            + ";encrypt=true;trustServerCertificate=true;";

    /**
     * Mở và trả về đối tượng Connection tới SQL Server
     */
    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                    "Không tìm thấy driver SQL Server (mssql-jdbc)!\nChi tiết: " + e.getMessage(),
                    "Lỗi Driver", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Kết nối CSDL thất bại! Kiểm tra lại SQL Server, cổng 1433 hoặc tài khoản.\nChi tiết: " + e.getMessage(),
                    "Lỗi Kết Nối CSDL", JOptionPane.ERROR_MESSAGE);
        }
        return conn;
    }

    public static void main(String[] args) {
        if (getConnection() != null) {
            System.out.println("Kết nối SQL Server QuanLyCuaHangSach thành công!");
        }
    }
}