package com.example.doancuoikyappbandienthoai;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.doancuoikyappbandienthoai.ADAPTER.CartAdapter;
import com.example.doancuoikyappbandienthoai.MODEL.CHITIETGIOHANG;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ThanhToanActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    TextView tvHotenKH, tvDiaChiKH, tvSDTKH, tvTongTienThanhToan, tvGiamGia, tvTongSauGiam;
    Button btnXacNhanThanhToan, btnSuaThongTin, btnApDungMa;
    EditText etMaGiamGia;
    Spinner spPTTT, spPTVC;

    ArrayList<CHITIETGIOHANG> gioHangList = new ArrayList<>();
    CartAdapter adapter;

    int phanTramGiam = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thanh_toan);




        recyclerView = findViewById(R.id.rvChiTietThanhToan);
        tvHotenKH = findViewById(R.id.tvHotenKH);
        tvDiaChiKH = findViewById(R.id.tvDiaChiKH);
        tvSDTKH = findViewById(R.id.tvSDTKH);
        tvTongTienThanhToan = findViewById(R.id.tvTongTienThanhToan);
        tvGiamGia = findViewById(R.id.tvGiamGia);
        tvTongSauGiam = findViewById(R.id.tvTongSauGiam);

        btnXacNhanThanhToan = findViewById(R.id.btnXacNhanThanhToan);
        btnSuaThongTin = findViewById(R.id.btnSuaThongTin);
        btnApDungMa = findViewById(R.id.btnApDungMa);
        etMaGiamGia = findViewById(R.id.etMaGiamGia);

        spPTTT = findViewById(R.id.spPhuongThucThanhToan);
        spPTVC = findViewById(R.id.spPhuongThucVanChuyen);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadThongTinKhachHang();

        Intent intent = getIntent();
        boolean isMuaNgay = intent.getBooleanExtra("isMuaNgay", false);
        if (isMuaNgay) {
            int masp = intent.getIntExtra("masp", 0);
            String tensp = intent.getStringExtra("tensp");
            int gia = intent.getIntExtra("gia", 0);
            String hinhanh = intent.getStringExtra("hinhanh");
            int soluong = intent.getIntExtra("soluong", 1);

            CHITIETGIOHANG item = new CHITIETGIOHANG(0, masp, soluong, tensp, gia, hinhanh, SERVER.user.email);
            gioHangList.clear();
            gioHangList.add(item);
            adapter = new CartAdapter(this, gioHangList, null);
            recyclerView.setAdapter(adapter);

            capNhatTien();
        } else {
            loadGioHang();
        }


        btnApDungMa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String ma = etMaGiamGia.getText().toString().trim().toUpperCase();
                if (ma.isEmpty()) {
                    Toast.makeText(ThanhToanActivity.this, "Vui lòng nhập mã giảm giá!", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (ma.equals("GIAM10")) phanTramGiam = 10;
                else if (ma.equals("GIAM20")) phanTramGiam = 20;
                else if (ma.equals("VIP30")) phanTramGiam = 30;
                else {
                    phanTramGiam = 0;
                    Toast.makeText(ThanhToanActivity.this, "Mã không hợp lệ!", Toast.LENGTH_SHORT).show();
                    return;
                }
                capNhatTien();
                Toast.makeText(ThanhToanActivity.this, "Áp mã thành công ", Toast.LENGTH_SHORT).show();
            }
        });

        spPTVC.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                capNhatTien();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });


        btnSuaThongTin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String hoten = tvHotenKH.getText().toString().replace("Tên khách hàng :", "");
                String diachi = tvDiaChiKH.getText().toString().replace("Địa chỉ nhận hàng:", "");
                String sdt = tvSDTKH.getText().toString().replace("SĐT nhận hàng :", "");

                Intent intentSua = new Intent(ThanhToanActivity.this, SuathongtinActivity.class);
                intentSua.putExtra("hoten", hoten);
                intentSua.putExtra("diachi", diachi);
                intentSua.putExtra("sdt", sdt);
                startActivity(intentSua);
            }
        });


        btnXacNhanThanhToan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                themHoaDon();
              //  gioHangList.clear();
            }
        });
    }

    private void capNhatTien() {
        int tongTien = getTongTien();
        int soTienGiam = tongTien * phanTramGiam / 100;
        int tongSauGiam = tongTien - soTienGiam;

        int phiVC = 0;

        int tongCuoi = tongSauGiam + phiVC;

        tvTongTienThanhToan.setText("Tổng tiền gốc: " + NumberFormat.getNumberInstance().format(tongTien) + " đ");
        tvGiamGia.setText("Giảm: " + NumberFormat.getNumberInstance().format(soTienGiam) + " đ");
        tvTongSauGiam.setText("Còn lại: " + NumberFormat.getNumberInstance().format(tongCuoi) + " đ");
    }

    private int getTongTien() {
        int tong = 0;
        for (CHITIETGIOHANG item : gioHangList) {
            tong += item.gia * item.soluong;
        }
        return tong;
    }

    private void loadThongTinKhachHang() {
        StringRequest stringRequest = new StringRequest(Request.Method.POST,
                SERVER.url_getThongtinkhachhang,
                new com.android.volley.Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONArray jsonArray = new JSONArray(response);
                            if (jsonArray.length() > 0) {
                                JSONObject obj = jsonArray.getJSONObject(0);
                                tvHotenKH.setText("Tên khách hàng : " + obj.getString("hotenkh"));
                                tvDiaChiKH.setText("Địa chỉ nhận hàng: " + obj.getString("diachi"));
                                tvSDTKH.setText("SĐT nhận hàng : " + obj.getString("sdt"));
                            }
                        } catch (JSONException e) {
                            Toast.makeText(ThanhToanActivity.this, "Lỗi JSON", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new com.android.volley.Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(com.android.volley.VolleyError error) {
                        Toast.makeText(ThanhToanActivity.this, "Không tải được thông tin khách hàng", Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> thamso = new HashMap<>();
                thamso.put("email", SERVER.user.email);
                return thamso;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }

    private void loadGioHang() {
        gioHangList.clear();
        Response.Listener<JSONArray> thanhcong = new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                try {
                    for (int i = 0; i < response.length(); i++) {
                        JSONObject ldgh = response.getJSONObject(i);
                        CHITIETGIOHANG load = new CHITIETGIOHANG(
                                ldgh.getInt("magio"),
                                ldgh.getInt("masp"),
                                ldgh.getInt("soluong"),
                                ldgh.getString("tensp"),
                                ldgh.getInt("gia"),
                                ldgh.getString("hinhanh"),
                                SERVER.user.email
                        );
                        gioHangList.add(load);
                    }
                    adapter = new CartAdapter(ThanhToanActivity.this, gioHangList, null);
                    recyclerView.setAdapter(adapter);
                    capNhatTien();
                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(ThanhToanActivity.this, "Lỗi xử lý dữ liệu giỏ hàng", Toast.LENGTH_SHORT).show();
                }
            }
        };

        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(ThanhToanActivity.this, "Lỗi tải giỏ hàng", Toast.LENGTH_SHORT).show();
            }
        };

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, SERVER.url_loadGiohang + "?email=" + SERVER.user.email, null, thanhcong, thatbai
        );

        Volley.newRequestQueue(this).add(request);
    }


    private void themHoaDon() {

        Response.Listener<String> thanhcong = new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    JSONObject obj = new JSONObject(response);
                    if (obj.getString("status").equals("success")) {
                        Toast.makeText(ThanhToanActivity.this, "Thanh toán thành công!", Toast.LENGTH_SHORT).show();

                        String hoten = tvHotenKH.getText().toString().replace("Tên khách hàng :", "");
                        String diachi = tvDiaChiKH.getText().toString().replace("Địa chỉ nhận hàng:", "");
                        String sdt = tvSDTKH.getText().toString().replace("SĐT nhận hàng :", "");

                        Intent intent = new Intent(ThanhToanActivity.this, ThongTinDatHangThanhCongActivity.class);

                        JSONArray arr = new JSONArray();
                        for (CHITIETGIOHANG item : gioHangList) {
                            JSONObject themhd = new JSONObject();
                            themhd.put("masp", item.masp);
                            themhd.put("tensp", item.tensp);
                            themhd.put("gia", item.gia);
                            themhd.put("soluong", item.soluong);
                            themhd.put("hinhanh", item.hinhanh);
                            arr.put(themhd);
                        }
                        intent.putExtra("gioHangListJSON", arr.toString());
                        intent.putExtra("hoten", hoten);
                        intent.putExtra("diachi", diachi);
                        intent.putExtra("sdt", sdt);
                        intent.putExtra("maGiamGia", etMaGiamGia.getText().toString().trim());
                        intent.putExtra("phanTramGiam", phanTramGiam);
                        intent.putExtra("phuongThucThanhToan", spPTTT.getSelectedItem().toString());
                        intent.putExtra("phuongThucVanChuyen", spPTVC.getSelectedItem().toString());



                        int tongTienSauGiam = getTongTien() - getTongTien() * phanTramGiam / 100 ;

                        intent.putExtra("tongTienCuoi", tongTienSauGiam);

                        startActivity(intent);
                        finish();

                        gioHangList.clear();
                        if (adapter != null) adapter.notifyDataSetChanged();
                        capNhatTien();
                    } else {
                        Toast.makeText(ThanhToanActivity.this, obj.optString("message", "Thanh toán thất bại"), Toast.LENGTH_SHORT).show();
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(ThanhToanActivity.this, "Lỗi phản hồi server", Toast.LENGTH_SHORT).show();
                }
            }
        };

        // Listener khi lỗi kết nối
        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(ThanhToanActivity.this, "Không kết nối được server", Toast.LENGTH_SHORT).show();
            }
        };

        // Tạo request, URL trực tiếp không khai báo biến trung gian
        StringRequest request = new StringRequest(Request.Method.POST,
                SERVER.url_Themhoadon, thanhcong, thatbai) {

            @Nullable
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                int tongTienSauGiam = getTongTien() - getTongTien() * phanTramGiam / 100;

                int phiVC = 0;
                String chonVC = spPTVC.getSelectedItem() != null ? spPTVC.getSelectedItem().toString() : "";
                if (chonVC.contains("nhanh")) phiVC = 20000;
                tongTienSauGiam += phiVC;

                params.put("email", SERVER.user.email);
                params.put("tongtien", String.valueOf(tongTienSauGiam));
                params.put("maGiamGia", etMaGiamGia.getText().toString().trim());
                params.put("phanTramGiam", String.valueOf(phanTramGiam));
                params.put("phuongThucThanhToan", spPTTT.getSelectedItem().toString());
                params.put("phuongThucVanChuyen", chonVC);

                JSONArray arr = new JSONArray();
                try {
                    for (CHITIETGIOHANG item : gioHangList) {
                        JSONObject objItem = new JSONObject();
                        objItem.put("masp", item.masp);
                        objItem.put("soluong", item.soluong);
                        objItem.put("dongia", item.gia);
                        objItem.put("thanhtien", item.gia * item.soluong);
                        arr.put(objItem);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                params.put("chitiethoadon", arr.toString());
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadThongTinKhachHang();
    }
}
