package com.example.doancuoikyappbandienthoai;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.doancuoikyappbandienthoai.databinding.ActivityDangKyBinding;
import com.google.android.material.snackbar.Snackbar;

import java.util.HashMap;
import java.util.Map;

public class DangKyActivity extends AppCompatActivity {

    ActivityDangKyBinding dkBinding;
    Intent intent;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dkBinding  = ActivityDangKyBinding.inflate(getLayoutInflater());
        setContentView(dkBinding.getRoot());
        intent = getIntent();

    dkBinding.btnDangky.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            DangKy();
        }
    });
        dkBinding.btncancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DangKyActivity.this, DangNhapActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void DangKy() {


        String email = dkBinding.edtEmail.getText().toString().trim();
        String matkhau = dkBinding.edtMatKhau.getText().toString().trim();
        String hoten = dkBinding.edtHoTenKH.getText().toString().trim();
        String diachi = dkBinding.edtDiaChi.getText().toString().trim();
        String sdt = dkBinding.edtSDT.getText().toString().trim();

        if (email.isEmpty() || matkhau.isEmpty() || hoten.isEmpty() || diachi.isEmpty() || sdt.isEmpty()) {
            Snackbar.make(dkBinding.getRoot(), "Vui lòng điền đầy đủ thông tin!", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (!email.matches("[a-zA-Z0-9._-]+@[a-z]+\\.[a-z]+")) {
            Snackbar.make(dkBinding.getRoot(), "Email không hợp lệ!", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (matkhau.length() < 8) {
            Snackbar.make(dkBinding.getRoot(), "Mật khẩu phải có ít nhất 8 ký tự!", Snackbar.LENGTH_SHORT).show();
            return;
        }



        Response.Listener<String> thanhcong = new Response.Listener<String>() {

            @Override
            public void onResponse(String response) {

                if(response.equals("fail"))
                    Snackbar.make(dkBinding.getRoot(), "Email tồn tại", Snackbar.LENGTH_SHORT).show();

                else if (response.equals("success")){
                    Snackbar.make(dkBinding.getRoot(),"Đăng ký thành công ",Snackbar.LENGTH_SHORT).show();

                    intent.putExtra("email",dkBinding.edtEmail.getText().toString());
                    intent.putExtra("matkhau",dkBinding.edtMatKhau.getText().toString());
                    setResult(RESULT_OK,intent);

                    finish();
                }
                else {
                    Snackbar.make(dkBinding.getRoot(), "Đăng ký thất bại!", Snackbar.LENGTH_SHORT).show();
                }
            }
        };

        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Snackbar.make(dkBinding.getRoot(),"Lỗi kết nối server",Snackbar.LENGTH_SHORT).show();

            }
        };


        StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_guiKhachhang, thanhcong, thatbai) {
            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {

                HashMap<String, String> params = new HashMap<>();
                params.put("email", dkBinding.edtEmail.getText().toString());
                params.put("matkhau", dkBinding.edtMatKhau.getText().toString());
                params.put("hotenkh", dkBinding.edtHoTenKH.getText().toString());
                params.put("diachi", dkBinding.edtDiaChi.getText().toString());
                params.put("sdt", dkBinding.edtSDT.getText().toString());
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);




}

}