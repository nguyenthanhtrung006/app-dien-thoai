package com.example.doancuoikyappbandienthoai;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doancuoikyappbandienthoai.ADAPTER.MaGiamGiaAdapter;
import com.example.doancuoikyappbandienthoai.MODEL.MaGiamGia;

import java.util.ArrayList;

public class MagiamgiaActivity extends AppCompatActivity {

    RecyclerView rcvMaGiamGia;
    ArrayList<MaGiamGia> danhSachMa;

    ImageView nutbackk3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_magiamgia);

        rcvMaGiamGia = findViewById(R.id.rcvMaGiamGia);

        nutbackk3 = findViewById(R.id.nutback3);



        // Tạo danh sách mã giảm giá
        danhSachMa = new ArrayList<>();
        danhSachMa.add(new MaGiamGia("THICHEM10", 10, false));
        danhSachMa.add(new MaGiamGia("TRUNGNE20", 20, false));
        danhSachMa.add(new MaGiamGia("TRUNG15", 15, false));
        danhSachMa.add(new MaGiamGia("GIAM15", 15, false));

//        MaGiamGiaAdapter adapter = new MaGiamGiaAdapter(this, danhSachMa, mg -> {
//            // Lưu mã đã nhận vào SharedPreferences
//            SharedPreferences sp = getSharedPreferences("GiamGiaSP", MODE_PRIVATE);
//            SharedPreferences.Editor editor = sp.edit();
//            editor.putString("maDaNhan", mg.ma);
//            editor.putInt("giamPhanTram", mg.giamPhanTram);
//            editor.apply();
//        });

        MaGiamGiaAdapter adapter = new MaGiamGiaAdapter(this, danhSachMa, new MaGiamGiaAdapter.NhanMaClickListener() {
            @Override
            public void onNhan(MaGiamGia mg) {
                // Lưu mã đã nhận vào SharedPreferences
                SharedPreferences sp = getSharedPreferences("GiamGiaSP", MODE_PRIVATE);
                SharedPreferences.Editor editor = sp.edit();
                editor.putString("maDaNhan", mg.ma);
                editor.putInt("giamPhanTram", mg.giamPhanTram);
                editor.apply();
            }
        });

        nutbackk3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });



//        MaGiamGiaAdapter adapter = new MaGiamGiaAdapter(this, danhSachMa, new MaGiamGiaAdapter.NhanMaClickListener() {
//            @Override
//            public void onClick(MaGiamGia mg) {
//
//            }
//        });

        rcvMaGiamGia.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        rcvMaGiamGia.setAdapter(adapter);
    }
}
