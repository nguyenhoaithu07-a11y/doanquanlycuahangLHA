package model;

public class ChiTietPhieuNhap {
    private String maPN;
    private String maSach;
    private String tenSach;
    private int soLuong;
    private double donGiaNhap;
    private double thanhTien;

    public ChiTietPhieuNhap() {}

    public ChiTietPhieuNhap(String maPN, String maSach, String tenSach, int soLuong, double donGiaNhap) {
        this.maPN = maPN;
        this.maSach = maSach;
        this.tenSach = tenSach;
        this.soLuong = soLuong;
        this.donGiaNhap = donGiaNhap;
        this.thanhTien = soLuong * donGiaNhap;
    }

    public String getMaPN() { return maPN; }
    public void setMaPN(String maPN) { this.maPN = maPN; }
    public String getMaSach() { return maSach; }
    public void setMaSach(String maSach) { this.maSach = maSach; }
    public String getTenSach() { return tenSach; }
    public void setTenSach(String tenSach) { this.tenSach = tenSach; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
        this.thanhTien = this.soLuong * this.donGiaNhap;
    }
    public double getDonGiaNhap() { return donGiaNhap; }
    public void setDonGiaNhap(double donGiaNhap) {
        this.donGiaNhap = donGiaNhap;
        this.thanhTien = this.soLuong * this.donGiaNhap;
    }
    public double getThanhTien() { return thanhTien; }
    public void setThanhTien(double thanhTien) { this.thanhTien = thanhTien; }
}