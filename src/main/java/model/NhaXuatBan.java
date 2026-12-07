package model;

public class NhaXuatBan {
    private String maNXB;
    private String tenNXB;
    private String diaChi;
    private String soDienThoai;

    public NhaXuatBan() {}

    public NhaXuatBan(String maNXB, String tenNXB, String diaChi, String soDienThoai) {
        this.maNXB = maNXB;
        this.tenNXB = tenNXB;
        this.diaChi = diaChi;
        this.soDienThoai = soDienThoai;
    }

    public String getMaNXB() { return maNXB; }
    public void setMaNXB(String maNXB) { this.maNXB = maNXB; }
    public String getTenNXB() { return tenNXB; }
    public void setTenNXB(String tenNXB) { this.tenNXB = tenNXB; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }

    @Override
    public String toString() { return tenNXB; }
}