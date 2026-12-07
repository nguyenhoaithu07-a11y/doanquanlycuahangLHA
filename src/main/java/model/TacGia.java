package model;

public class TacGia {
    private String maTG;
    private String tenTG;
    private String quocTich;

    public TacGia() {}

    public TacGia(String maTG, String tenTG, String quocTich) {
        this.maTG = maTG;
        this.tenTG = tenTG;
        this.quocTich = quocTich;
    }

    public String getMaTG() { return maTG; }
    public void setMaTG(String maTG) { this.maTG = maTG; }
    public String getTenTG() { return tenTG; }
    public void setTenTG(String tenTG) { this.tenTG = tenTG; }
    public String getQuocTich() { return quocTich; }
    public void setQuocTich(String quocTich) { this.quocTich = quocTich; }

    @Override
    public String toString() { return tenTG; }
}