package com.example.doancuoikyappbandienthoai.MODEL;

public class CHITIETGIOHANG {
    public int magio;
    public int masp;
    public String email;
    public int soluong;
    public String tensp;
    public int gia;
    public String hinhanh;



    public CHITIETGIOHANG(int magio, int masp, int soluong, String tensp, int gia, String hinhanh,String email) {
        this.magio = magio;
        this.masp = masp;
        this.soluong = soluong;
        this.tensp = tensp;
        this.gia = gia;
        this.hinhanh = hinhanh;
        this.email = email;

    }
    public boolean isSelected = false; // mặc định không chọn



}
