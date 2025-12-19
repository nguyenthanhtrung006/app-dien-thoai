package com.example.doancuoikyappbandienthoai;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.doancuoikyappbandienthoai.databinding.ActivitySuathongtinBinding;

import java.util.HashMap;
import java.util.Map;

public class SuathongtinActivity extends AppCompatActivity {

    ActivitySuathongtinBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySuathongtinBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        binding.edtHoten.setText(getIntent().getStringExtra("hoten"));
        binding.edtDiachi.setText(getIntent().getStringExtra("diachi"));
        binding.edtSdt.setText(getIntent().getStringExtra("sdt"));

        binding.btnLuuThongTin.setOnClickListener(v -> luuThongTinLenServer());
    }


    private void luuThongTinLenServer() {
        String hoten = binding.edtHoten.getText().toString().trim();
        String diachi = binding.edtDiachi.getText().toString().trim();
        String sdt = binding.edtSdt.getText().toString().trim();


        if (hoten.isEmpty() || diachi.isEmpty() || sdt.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }


        StringRequest request = new StringRequest(Request.Method.POST,
                SERVER.url_updateThongTinKhachHang,
                response -> {
                    if (response.trim().equals("success")) {
                        Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Lỗi kết nối server!", Toast.LENGTH_SHORT).show()) {

            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap<>();
                params.put("email", SERVER.user.email);
                params.put("hotenkh", hoten);
                params.put("diachi", diachi);
                params.put("sdt", sdt);
                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}
