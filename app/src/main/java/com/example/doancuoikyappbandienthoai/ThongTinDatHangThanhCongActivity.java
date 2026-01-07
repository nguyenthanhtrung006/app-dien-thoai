package com.example.doancuoikyappbandienthoai;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.doancuoikyappbandienthoai.ADAPTER.CartAdapter;
import com.example.doancuoikyappbandienthoai.MODEL.CHITIETGIOHANG;
import com.example.doancuoikyappbandienthoai.databinding.ActivityThongTinDatHangThanhCongBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;

public class ThongTinDatHangThanhCongActivity extends AppCompatActivity {

    private ActivityThongTinDatHangThanhCongBinding binding;
    private ArrayList<CHITIETGIOHANG> gioHangList = new ArrayList<>();
    private CartAdapter adapter;

    private int phanTramGiam = 0;
    private int phiVanChuyen = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityThongTinDatHangThanhCongBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(ThongTinDatHangThanhCongActivity.this, DautichchoxacnhanActivity.class);
                startActivity(intent);
                finish();
            }
        }, 3000);

        binding.tvThongBao.setText("Đặt hàng thành công!");


        Intent intent = getIntent();
        String gioHangListJSON = intent.getStringExtra("gioHangListJSON");
        String hoten = intent.getStringExtra("hoten");
        String diachi = intent.getStringExtra("diachi");
        String sdt = intent.getStringExtra("sdt");
        String phuongThucVC = intent.getStringExtra("phuongThucVanChuyen");
        int tongTienCuoi = intent.getIntExtra("tongTienCuoi", 0);
        phiVanChuyen = intent.getIntExtra("phiVanChuyen", 0);
        phanTramGiam = intent.getIntExtra("phanTramGiam", 0);


        binding.tvHotenKH.setText("Họ tên: " + hoten);
        binding.tvDiaChiKH.setText("Địa chỉ: " + diachi);
        binding.tvSDTKH.setText("SĐT: " + sdt);
        binding.tvMaGiamGia.setText("Mã giảm giá: " + (phanTramGiam > 0 ? "Đã giảm " + phanTramGiam + "%" : "Không"));
        //binding.tvPhuongThucVanChuyen.setText("Phương thức vận chuyển: " + phuongThucVC + " (Phí: " + NumberFormat.getNumberInstance().format(phiVC) + " đ)");
        binding.tvPhuongThucVanChuyen.setText(
                "Phương thức vận chuyển: " + phuongThucVC +
                        " (Phí: " + NumberFormat.getNumberInstance().format(phiVanChuyen) + " đ)"
        );

        binding.tvTongTienThanhToan.setText("Tổng tiền: " + NumberFormat.getNumberInstance().format(tongTienCuoi) + " đ");


        gioHangList.clear();

        if (gioHangListJSON != null) {
            try {
                JSONArray arr = new JSONArray(gioHangListJSON);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject gh = arr.getJSONObject(i);
                   // String dungLuong = gh.has("dungluong") ? gh.getString("dungluong") : "";
                    String dungLuong = gh.optString("dungluong", "");
                    CHITIETGIOHANG ct = new CHITIETGIOHANG(
                            0,                                  // magio
                            gh.getInt("masp"),                  // masp
                            "",                                 // email (hoặc SERVER.user.email nếu có)
                            gh.getInt("soluong"),               // soluong
                            gh.getString("tensp"),              // tensp
                            gh.getString("hinhanh"),            // hinhanh
                          //  gh.getString("dungluong"),
                            dungLuong,
                            gh.getInt("gia")                  // giagiohang
                                                     // isSelected mặc định chưa chọn
                    );

                    gioHangList.add(ct);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }


        adapter = new CartAdapter(this, gioHangList, null);
        binding.rvChiTietThanhToan.setLayoutManager(new LinearLayoutManager(this));
        binding.rvChiTietThanhToan.setAdapter(adapter);


        luuThongBao();
    }

    private void luuThongBao() {




//
//        for (CHITIETGIOHANG item : gioHangList) {
//            danhSachSP.append(item.tensp).append(", ");
//        }
//        StringBuilder danhSachSP = new StringBuilder();
//        for (CHITIETGIOHANG item : gioHangList) {
//            if (item.dungluong != null && !item.dungluong.isEmpty()) {
//                danhSachSP.append(item.tensp).append(" (").append(item.dungluong).append(")").append(", ");
//            } else {
//                danhSachSP.append(item.tensp).append(", ");
//            }
//        }
//
//        if (danhSachSP.length() > 2) danhSachSP.setLength(danhSachSP.length() - 2);


        StringBuilder danhSachSP = new StringBuilder();
        for (CHITIETGIOHANG item : gioHangList) {
            if (item.dungluong != null && !item.dungluong.isEmpty()) {
                danhSachSP.append(item.tensp).append(" (").append(item.dungluong).append(")").append(", ");
            } else {
                danhSachSP.append(item.tensp).append(", ");
            }
        }
        if (danhSachSP.length() > 2) danhSachSP.setLength(danhSachSP.length() - 2);



        int tongTienCuoi = getIntent().getIntExtra("tongTienCuoi", 0);

        String noidung = "Sản phẩm: " + danhSachSP +
                "\nTổng tiền: " + NumberFormat.getNumberInstance().format(tongTienCuoi) + " đ" +
                "\nMã giảm giá: " + (phanTramGiam > 0 ? "Đã giảm " + phanTramGiam + "%" : "Không") +
                //"\nPhí vận chuyển: " + NumberFormat.getNumberInstance().format(phiVC) + " đ";

                "\nPhí vận chuyển: " + NumberFormat.getNumberInstance().format(phiVanChuyen) + " đ";








        String thoigian = new java.text.SimpleDateFormat("HH:mm dd/MM/yyyy")
                .format(new java.util.Date());

        SharedPreferences prefs = getSharedPreferences("ThongBaoPrefs", MODE_PRIVATE);
        String jsonStr = prefs.getString("listThongBao", "");

        JSONArray arr;

        if (jsonStr == null || jsonStr.isEmpty()) {
            arr = new JSONArray();
        } else {
            try {
                arr = new JSONArray(jsonStr);
            } catch (JSONException e) {
                arr = new JSONArray(); // Lỡ lỗi thì tạo mới luôn
            }
        }

        // Tạo thông báo mới
        JSONObject newTB = new JSONObject();
        try {
            newTB.put("tieude", "Đặt hàng thành công!");
            newTB.put("noidung", noidung);
            newTB.put("thoigian", thoigian);
            arr.put(newTB);

            prefs.edit().putString("listThongBao", arr.toString()).apply();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

}
