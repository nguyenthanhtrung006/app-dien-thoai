package com.example.doancuoikyappbandienthoai.MODEL;

import java.io.Serializable;

public class DIENTHOAI implements Serializable {
    public String maSp;
    public String tenSp;
    public int gia;

    public String mota,hinhanh,mahang,ngaycapnhat;
    public int soluongban;

    public String Hinhchitiet;

    public boolean yeuThich = false;

    public DIENTHOAI(String maSp, String tenSp, int gia, String mota, String hinhanh, String mahang, String ngaycapnhat, int soluongban, String hinhchitiet) {
        this.maSp = maSp;
        this.tenSp = tenSp;
        this.gia = gia;
        this.mota = mota;
        this.hinhanh = hinhanh;
        this.mahang = mahang;
        this.ngaycapnhat = ngaycapnhat;
        this.soluongban = soluongban;
        this.Hinhchitiet = hinhchitiet;
    }

    public DIENTHOAI(){

    }
}
