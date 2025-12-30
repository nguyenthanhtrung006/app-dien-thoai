package com.example.doancuoikyappbandienthoai;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.example.doancuoikyappbandienthoai.ADAPTER.HoaDonAdapter;
import com.example.doancuoikyappbandienthoai.MODEL.HOADON;

import org.json.JSONObject;

import java.util.ArrayList;

public class ChoXacNhanActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<HOADON> list = new ArrayList<>();
    HoaDonAdapter adapter;

    ImageView nutbackk4;

    Button btnhuydonhang;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cho_xac_nhan);

        recyclerView = findViewById(R.id.rcvChoXacNhan);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        nutbackk4 = findViewById(R.id.nutback4);
        btnhuydonhang = findViewById(R.id.btnHuyDon);

        adapter = new HoaDonAdapter(this, list);
        recyclerView.setAdapter(adapter);

        loadHoaDon();


        nutbackk4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

//        btnhuydonhang.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                int pos = holder.getAdapterPosition();
//                if (pos == RecyclerView.NO_POSITION) return;
//
//                int mahd = list.get(pos).mahd;
//
//                new AlertDialog.Builder(context)
//                        .setTitle("Xác nhận")
//                        .setMessage("Bạn có chắc muốn hủy hóa đơn này không?")
//                        .setPositiveButton("Hủy đơn", (dialog, which) -> {
//                            xoaHoaDonServer(mahd); // Gọi hàm gửi request lên server
//                        })
//                        .setNegativeButton("Hủy", null)
//                        .show();
//            }
//        });

    }









    private void loadHoaDon() {
        JsonArrayRequest request = new JsonArrayRequest(
                SERVER.url_loadHoaDonChoXacNhan + "?email=" + SERVER.user.email,
                response -> {
                    list.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject o = response.getJSONObject(i);
                            HOADON hd = new HOADON();
                            hd.mahd = o.getInt("mahd");
                            hd.email = o.getString("email");
                            hd.ngayhd = o.getString("ngayhd");
                            hd.tongtien = o.getInt("tongtien");
                            hd.trangthai = o.getInt("trangthai");
                            list.add(hd);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    adapter.notifyDataSetChanged();
                },
                error -> Toast.makeText(this, "Lỗi tải đơn hàng", Toast.LENGTH_SHORT).show()
        );

        Volley.newRequestQueue(this).add(request);
    }


}