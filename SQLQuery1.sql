USE master;
GO

IF DB_ID(N'QuanLyCuaHangSach') IS NULL
BEGIN
    CREATE DATABASE QuanLyCuaHangSach;
END
GO

USE QuanLyCuaHangSach;
GO


DROP TABLE IF EXISTS ChiTietPhieuNhap;
DROP TABLE IF EXISTS PhieuNhap;
DROP TABLE IF EXISTS ChiTietHoaDon;
DROP TABLE IF EXISTS HoaDon;
DROP TABLE IF EXISTS Sach;
DROP TABLE IF EXISTS KhuyenMai;
DROP TABLE IF EXISTS TheLoai;
DROP TABLE IF EXISTS NhaXuatBan;
DROP TABLE IF EXISTS TacGia;
DROP TABLE IF EXISTS NhaCungCap;
DROP TABLE IF EXISTS KhachHang;
DROP TABLE IF EXISTS TaiKhoan;
DROP TABLE IF EXISTS NhanVien;
GO

-- Bảng Nhân Viên
CREATE TABLE NhanVien (
    MaNV VARCHAR(10) PRIMARY KEY,
    HoTen NVARCHAR(100) NOT NULL,
    GioiTinh NVARCHAR(10) NOT NULL CHECK (GioiTinh IN (N'Nam', N'Nữ', N'Khác')),
    NgaySinh DATE NULL,
    SoDienThoai VARCHAR(15) NOT NULL UNIQUE,
    DiaChi NVARCHAR(255) NULL,
    ChucVu NVARCHAR(50) NOT NULL DEFAULT N'Nhân viên bán sách'
);
GO

-- Bảng Tài Khoản
CREATE TABLE TaiKhoan (
    MaTK VARCHAR(10) PRIMARY KEY,
    TenDangNhap VARCHAR(50) NOT NULL UNIQUE,
    MatKhau VARCHAR(100) NOT NULL,
    VaiTro VARCHAR(20) NOT NULL CHECK (VaiTro IN ('admin', 'nhanvien')),
    MaNV VARCHAR(10) NOT NULL,
    TrangThai BIT NOT NULL DEFAULT 1, -- 1: Hoạt động, 0: Bị khóa
    CONSTRAINT FK_TaiKhoan_NhanVien FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV)
);
GO

-- Bảng Khách Hàng
CREATE TABLE KhachHang (
    MaKH VARCHAR(10) PRIMARY KEY,
    HoTen NVARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(15) NOT NULL UNIQUE,
    Email VARCHAR(100) NULL,
    DiaChi NVARCHAR(255) NULL
);
GO

-- Bảng Nhà Cung Cấp (Công ty phát hành sách / Tổng kho sách)
CREATE TABLE NhaCungCap (
    MaNCC VARCHAR(10) PRIMARY KEY,
    TenNCC NVARCHAR(150) NOT NULL,
    SoDienThoai VARCHAR(15) NOT NULL,
    DiaChi NVARCHAR(255) NULL,
    Email VARCHAR(100) NULL
);
GO

-- Bảng Tác Giả
CREATE TABLE TacGia (
    MaTG VARCHAR(10) PRIMARY KEY,
    TenTG NVARCHAR(100) NOT NULL,
    QuocTich NVARCHAR(50) NULL DEFAULT N'Việt Nam'
);
GO

-- Bảng Nhà Xuất Bản
CREATE TABLE NhaXuatBan (
    MaNXB VARCHAR(10) PRIMARY KEY,
    TenNXB NVARCHAR(150) NOT NULL UNIQUE,
    DiaChi NVARCHAR(255) NULL,
    SoDienThoai VARCHAR(15) NULL
);
GO

-- Bảng Thể Loại Sách
CREATE TABLE TheLoai (
    MaTL VARCHAR(10) PRIMARY KEY,
    TenTL NVARCHAR(100) NOT NULL UNIQUE
);
GO

-- Bảng Sách (Giả định đơn giản hóa: mỗi sách thuộc 1 tác giả, 1 NXB, 1 thể loại)
CREATE TABLE Sach (
    MaSach VARCHAR(10) PRIMARY KEY,
    TenSach NVARCHAR(200) NOT NULL,
    MaTG VARCHAR(10) NOT NULL,
    MaNXB VARCHAR(10) NOT NULL,
    MaTL VARCHAR(10) NOT NULL,
    NamXuatBan INT NOT NULL CHECK (NamXuatBan >= 1900),
    NgonNgu NVARCHAR(50) NOT NULL DEFAULT N'Tiếng Việt',
    SoTrang INT NOT NULL DEFAULT 100 CHECK (SoTrang > 0),
    GiaNhap DECIMAL(18,0) NOT NULL CHECK (GiaNhap > 0),
    GiaBan DECIMAL(18,0) NOT NULL CHECK (GiaBan > 0),
    SoLuongTon INT NOT NULL DEFAULT 0 CHECK (SoLuongTon >= 0),
    MoTa NVARCHAR(500) NULL,
    TrangThai BIT NOT NULL DEFAULT 1, -- 1: Đang kinh doanh, 0: Ngừng kinh doanh
    CONSTRAINT CK_Sach_GiaBan_GiaNhap CHECK (GiaBan >= GiaNhap),
    CONSTRAINT FK_Sach_TacGia FOREIGN KEY (MaTG) REFERENCES TacGia(MaTG),
    CONSTRAINT FK_Sach_NXB FOREIGN KEY (MaNXB) REFERENCES NhaXuatBan(MaNXB),
    CONSTRAINT FK_Sach_TheLoai FOREIGN KEY (MaTL) REFERENCES TheLoai(MaTL)
);
GO

-- Bảng Khuyến Mãi
CREATE TABLE KhuyenMai (
    MaKM VARCHAR(10) PRIMARY KEY,
    TenKM NVARCHAR(150) NOT NULL,
    PhanTramGiam INT NOT NULL CHECK (PhanTramGiam BETWEEN 0 AND 100),
    NgayBatDau DATE NOT NULL,
    NgayKetThuc DATE NOT NULL,
    TrangThai BIT NOT NULL DEFAULT 1, -- 1: Kích hoạt, 0: Tắt
    CONSTRAINT CK_KhuyenMai_Ngay CHECK (NgayKetThuc >= NgayBatDau)
);
GO

-- Bảng Hóa Đơn
CREATE TABLE HoaDon (
    MaHD VARCHAR(10) PRIMARY KEY,
    NgayLap DATETIME NOT NULL DEFAULT GETDATE(),
    MaNV VARCHAR(10) NOT NULL,
    MaKH VARCHAR(10) NULL,
    MaKM VARCHAR(10) NULL,
    TongTien DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (TongTien >= 0),
    GiamGia DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (GiamGia >= 0),
    ThanhToan DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (ThanhToan >= 0),
    PhuongThucThanhToan NVARCHAR(30) NOT NULL DEFAULT N'Tiền mặt',
    CONSTRAINT FK_HoaDon_NhanVien FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV),
    CONSTRAINT FK_HoaDon_KhachHang FOREIGN KEY (MaKH) REFERENCES KhachHang(MaKH),
    CONSTRAINT FK_HoaDon_KhuyenMai FOREIGN KEY (MaKM) REFERENCES KhuyenMai(MaKM)
);
GO

-- Bảng Chi Tiết Hóa Đơn
CREATE TABLE ChiTietHoaDon (
    MaHD VARCHAR(10) NOT NULL,
    MaSach VARCHAR(10) NOT NULL,
    SoLuong INT NOT NULL CHECK (SoLuong > 0),
    DonGia DECIMAL(18,0) NOT NULL CHECK (DonGia > 0),
    ThanhTien AS (CAST(SoLuong AS DECIMAL(18,0)) * DonGia) PERSISTED,
    PRIMARY KEY (MaHD, MaSach),
    CONSTRAINT FK_CTHD_HoaDon FOREIGN KEY (MaHD) REFERENCES HoaDon(MaHD) ON DELETE CASCADE,
    CONSTRAINT FK_CTHD_Sach FOREIGN KEY (MaSach) REFERENCES Sach(MaSach)
);
GO

-- Bảng Phiếu Nhập
CREATE TABLE PhieuNhap (
    MaPN VARCHAR(10) PRIMARY KEY,
    NgayNhap DATETIME NOT NULL DEFAULT GETDATE(),
    MaNCC VARCHAR(10) NOT NULL,
    MaNV VARCHAR(10) NOT NULL,
    TongTien DECIMAL(18,0) NOT NULL DEFAULT 0 CHECK (TongTien >= 0),
    CONSTRAINT FK_PhieuNhap_NCC FOREIGN KEY (MaNCC) REFERENCES NhaCungCap(MaNCC),
    CONSTRAINT FK_PhieuNhap_NhanVien FOREIGN KEY (MaNV) REFERENCES NhanVien(MaNV)
);
GO

-- Bảng Chi Tiết Phiếu Nhập
CREATE TABLE ChiTietPhieuNhap (
    MaPN VARCHAR(10) NOT NULL,
    MaSach VARCHAR(10) NOT NULL,
    SoLuong INT NOT NULL CHECK (SoLuong > 0),
    DonGiaNhap DECIMAL(18,0) NOT NULL CHECK (DonGiaNhap > 0),
    ThanhTien AS (CAST(SoLuong AS DECIMAL(18,0)) * DonGiaNhap) PERSISTED,
    PRIMARY KEY (MaPN, MaSach),
    CONSTRAINT FK_CTPN_PhieuNhap FOREIGN KEY (MaPN) REFERENCES PhieuNhap(MaPN) ON DELETE CASCADE,
    CONSTRAINT FK_CTPN_Sach FOREIGN KEY (MaSach) REFERENCES Sach(MaSach)
);
GO

-- =========================================================================
-- 3. THÊM DỮ LIỆU MẪU
-- =========================================================================

-- Nhân viên (2 nhân viên)
INSERT INTO NhanVien (MaNV, HoTen, GioiTinh, NgaySinh, SoDienThoai, DiaChi, ChucVu) VALUES
('NV001', N'Nguyễn Hoàng Minh', N'Nam', '1994-06-15', '0901234567', N'15 Đinh Lễ, Hoàn Kiếm, Hà Nội', N'Quản lý nhà sách'),
('NV002', N'Trần Thu Thảo', N'Nữ', '2001-10-20', '0912345678', N'48 Chùa Láng, Đống Đa, Hà Nội', N'Nhân viên thu ngân');
GO

-- Tài khoản (2 tài khoản: admin và nhanvien)
INSERT INTO TaiKhoan (MaTK, TenDangNhap, MatKhau, VaiTro, MaNV, TrangThai) VALUES
('TK001', 'admin', '123456', 'admin', 'NV001', 1),
('TK002', 'nhanvien', '123456', 'nhanvien', 'NV002', 1);
GO

-- Khách hàng (1 khách lẻ mặc định + 3 khách hàng)
INSERT INTO KhachHang (MaKH, HoTen, SoDienThoai, Email, DiaChi) VALUES
('KH000', N'Khách lẻ tại quầy', '0000000000', NULL, N'Tại nhà sách'),
('KH001', N'Lê Văn Dũng', '0987654321', 'dunglv@gmail.com', N'22 Trần Duy Hưng, Cầu Giấy, Hà Nội'),
('KH002', N'Phạm Ngọc Ánh', '0977112233', 'anhpn@gmail.com', N'105 Nguyễn Trãi, Thanh Xuân, Hà Nội'),
('KH003', N'Đỗ Minh Khôi', '0966554433', 'khoidm@gmail.com', N'64 Bà Triệu, Hai Bà Trưng, Hà Nội');
GO

-- Nhà cung cấp (2 nhà cung cấp)
INSERT INTO NhaCungCap (MaNCC, TenNCC, SoDienThoai, DiaChi, Email) VALUES
('NCC001', N'Công ty Cổ phần Phát hành Sách TP.HCM (FAHASA)', '02838225798', N'60-62 Lê Lợi, Quận 1, TP.HCM', 'cskh@fahasa.com.vn'),
('NCC002', N'Công ty Văn hóa và Truyền thông Nhã Nam', '02435146876', N'59 Đỗ Quang, Cầu Giấy, Hà Nội', 'info@nhanam.vn');
GO

-- Tác giả (4 tác giả)
INSERT INTO TacGia (MaTG, TenTG, QuocTich) VALUES
('TG001', N'Nguyễn Nhật Ánh', N'Việt Nam'),
('TG002', N'Dale Carnegie', N'Mỹ'),
('TG003', N'Fujiko F. Fujio', N'Nhật Bản'),
('TG004', N'Haruki Murakami', N'Nhật Bản');
GO

-- Nhà xuất bản (3 nhà xuất bản)
INSERT INTO NhaXuatBan (MaNXB, TenNXB, DiaChi, SoDienThoai) VALUES
('NXB001', N'NXB Trẻ', N'161B Lý Chính Thắng, Quận 3, TP.HCM', '02839316289'),
('NXB002', N'NXB Kim Đồng', N'55 Quang Trung, Hai Bà Trưng, Hà Nội', '02439434730'),
('NXB003', N'NXB Tổng Hợp TP.HCM', N'62 Nguyễn Thị Minh Khai, Quận 1, TP.HCM', '02838225340');
GO

-- Thể loại (5 thể loại)
INSERT INTO TheLoai (MaTL, TenTL) VALUES
('TL001', N'Văn học'),
('TL002', N'Kỹ năng sống'),
('TL003', N'Thiếu nhi'),
('TL004', N'Kinh tế'),
('TL005', N'Giáo trình & Tham khảo');
GO

-- Sách (10 đầu sách thuộc các thể loại, có 2 đầu sách tồn kho thấp <= 5 để test cảnh báo sắp hết hàng)
INSERT INTO Sach (MaSach, TenSach, MaTG, MaNXB, MaTL, NamXuatBan, NgonNgu, SoTrang, GiaNhap, GiaBan, SoLuongTon, MoTa) VALUES
('S001', N'Mắt Biếc', 'TG001', 'NXB001', 'TL001', 2022, N'Tiếng Việt', 300, 65000, 110000, 35, N'Tác phẩm văn học lãng mạn nổi tiếng của Nguyễn Nhật Ánh'),
('S002', N'Cho Tôi Xin Một Vé Đi Tuổi Thơ', 'TG001', 'NXB001', 'TL001', 2023, N'Tiếng Việt', 208, 48000, 80000, 28, N'Truyện dài viết về ký ức tuổi thơ trong trẻo'),
('S003', N'Tôi Thấy Hoa Vàng Trên Cỏ Xanh', 'TG001', 'NXB001', 'TL001', 2021, N'Tiếng Việt', 378, 72000, 125000, 4, N'Sắp hết hàng - Bản in bìa mềm mới nhất'),
('S004', N'Đắc Nhân Tâm (Khổ Lớn)', 'TG002', 'NXB003', 'TL002', 2024, N'Tiếng Việt', 320, 52000, 86000, 50, N'Nghệ thuật thu phục lòng người và giao tiếp hiệu quả'),
('S005', N'Quẳng Gánh Lo Đi Và Vui Sống', 'TG002', 'NXB003', 'TL002', 2023, N'Tiếng Việt', 312, 55000, 92000, 22, N'Sách kỹ năng giúp vượt qua căng thẳng và lo âu'),
('S006', N'Doraemon Truyện Ngắn - Tập 1', 'TG003', 'NXB002', 'TL003', 2024, N'Tiếng Việt', 192, 14000, 22000, 80, N'Truyện tranh thiếu nhi kinh điển Nhật Bản'),
('S007', N'Doraemon Truyện Dài - Nobita Và Vùng Đất Lý Tưởng', 'TG003', 'NXB002', 'TL003', 2023, N'Tiếng Việt', 200, 16000, 25000, 3, N'Sắp hết hàng - Phiên bản kỷ niệm'),
('S008', N'Rừng Na Uy', 'TG004', 'NXB001', 'TL001', 2022, N'Tiếng Việt', 550, 95000, 155000, 18, N'Tiểu thuyết nổi tiếng của nhà văn Haruki Murakami'),
('S009', N'Kafka Bên Bờ Biển', 'TG004', 'NXB001', 'TL001', 2023, N'Tiếng Việt', 610, 110000, 180000, 15, N'Tiểu thuyết kỳ ảo đặc sắc Nhật Bản'),
('S010', N'Lập Trình Hướng Đối Tượng Với Java', 'TG001', 'NXB003', 'TL005', 2024, N'Tiếng Việt', 420, 85000, 135000, 40, N'Giáo trình thực hành Java Core và Java Swing');
GO

-- Khuyến mãi (2 chương trình khuyến mãi)
INSERT INTO KhuyenMai (MaKM, TenKM, PhanTramGiam, NgayBatDau, NgayKetThuc, TrangThai) VALUES
('KM001', N'Không áp dụng khuyến mãi', 0, '2025-01-01', '2030-12-31', 1),
('KM002', N'Tuần Lễ Sách & Văn Hóa Đọc (Giảm 10%)', 10, '2026-01-01', '2026-12-31', 1),
('KM003', N'Ưu Đãi Học Sinh - Sinh Viên (Giảm 15%)', 15, '2026-06-01', '2026-12-31', 1);
GO

-- Dữ liệu mẫu Hóa đơn & Chi tiết hóa đơn (Để test xem hóa đơn & thống kê lợi nhuận)
INSERT INTO HoaDon (MaHD, NgayLap, MaNV, MaKH, MaKM, TongTien, GiamGia, ThanhToan, PhuongThucThanhToan) VALUES
('HD001', DATEADD(DAY, -2, GETDATE()), 'NV002', 'KH001', 'KM002', 196000, 19600, 176400, N'Chuyển khoản'),
('HD002', GETDATE(), 'NV002', 'KH002', 'KM001', 155000, 0, 155000, N'Tiền mặt');
GO

INSERT INTO ChiTietHoaDon (MaHD, MaSach, SoLuong, DonGia) VALUES
('HD001', 'S001', 1, 110000),
('HD001', 'S004', 1, 86000),
('HD002', 'S008', 1, 155000);
GO

-- Dữ liệu mẫu Phiếu nhập & Chi tiết phiếu nhập
INSERT INTO PhieuNhap (MaPN, NgayNhap, MaNCC, MaNV, TongTien) VALUES
('PN001', DATEADD(DAY, -5, GETDATE()), 'NCC001', 'NV001', 2600000);
GO

INSERT INTO ChiTietPhieuNhap (MaPN, MaSach, SoLuong, DonGiaNhap) VALUES
('PN001', 'S004', 50, 52000);
GO

PRINT N'Khởi tạo CSDL QuanLyCuaHangSach thành công!';
GO