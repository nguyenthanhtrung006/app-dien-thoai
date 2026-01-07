package com.example.doancuoikyappbandienthoai.MODEL;

public class CHITIETGIOHANG {
    public int magio;
    public int masp;

    public int soluong;
    public String tensp;
   // public int gia;
   public int gia;
    public String hinhanh;
    public String dungluong;

    public String email;

    public CHITIETGIOHANG(
            int magio,
            int masp,
            String email,
            int soluong,
            String tensp,
            String hinhanh,
            String dungluong,
            int gia

    ) {
        this.magio = magio;
        this.masp = masp;
        this.email = email;
        this.soluong = soluong;
        this.tensp = tensp;
        this.hinhanh = hinhanh;
        this.dungluong = dungluong;
        this.gia = gia;

    }
    public boolean isSelected = false; // mặc định không chọn



}
