package com.example.doancuoikyappbandienthoai;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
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
import com.example.doancuoikyappbandienthoai.databinding.ActivityDienthoaitheohangBinding;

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

    ImageView btnthoat;

    Spinner spPTTT, spPTVC;

    ArrayList<CHITIETGIOHANG> gioHangList = new ArrayList<>();
    CartAdapter adapter;

    int phanTramGiam = 0;
    int phiVanChuyen = 0;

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
        btnthoat = findViewById(R.id.btnthoat);


        spPTTT = findViewById(R.id.spPhuongThucThanhToan);
        spPTVC = findViewById(R.id.spPhuongThucVanChuyen);

        // --- SAU KHI FINDVIEWBYID XONG MỚI ĐỌC SP ---
        SharedPreferences sp = getSharedPreferences("GiamGiaSP", MODE_PRIVATE);
        String maDaNhan = sp.getString("maDaNhan", "");
        int giamPhanTram = sp.getInt("giamPhanTram", 0);

        if (!maDaNhan.isEmpty()) {
            etMaGiamGia.setText(maDaNhan);
            phanTramGiam = giamPhanTram;
            capNhatTien();
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadThongTinKhachHang();







//
//        Intent intent = getIntent();
//        boolean isMuaNgay = intent.getBooleanExtra("isMuaNgay", false);
//        if (isMuaNgay) {
//            int masp = intent.getIntExtra("masp", 0);
//            String tensp = intent.getStringExtra("tensp");
//            int gia = intent.getIntExtra("gia", 0);
//            String hinhanh = intent.getStringExtra("hinhanh");
//            int soluong = intent.getIntExtra("soluong", 1);
//
//            CHITIETGIOHANG item = new CHITIETGIOHANG(0, masp, soluong, tensp, gia, hinhanh, SERVER.user.email);
//            gioHangList.clear();
//            gioHangList.add(item);
//            adapter = new CartAdapter(this, gioHangList, null);
//            recyclerView.setAdapter(adapter);
//
//            capNhatTien();
//        } else {
//            loadGioHang();
//        }

//        Intent intent = getIntent();
//        boolean isMuaNgay = intent.getBooleanExtra("isMuaNgay", false);
//        String gioHangJSON = intent.getStringExtra("gioHangListJSON");
//        if (gioHangJSON != null && !gioHangJSON.isEmpty()) {
//            gioHangList.clear();
//            try {
//                JSONArray arr = new JSONArray(gioHangJSON);
//                for (int i = 0; i < arr.length(); i++) {
//                    JSONObject obj = arr.getJSONObject(i);
//                    CHITIETGIOHANG item = new CHITIETGIOHANG(
//                            obj.optInt("magio", 0),
//                            obj.getInt("masp"),
//                            obj.getInt("soluong"),
//                            obj.getString("tensp"),
//                            obj.getInt("gia"),
//                            obj.getString("hinhanh"),
//                            obj.getString("email")
//                    );
//                    item.isSelected = true; // đánh dấu là đã chọn
//                    gioHangList.add(item);
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//            adapter = new CartAdapter(this, gioHangList, null);
//            recyclerView.setAdapter(adapter);
//            capNhatTien();
//        } else {
//            // Nếu không có danh sách gửi từ fragment thì load toàn bộ giỏ hàng
//            loadGioHang();
//        }




//        Intent intent = getIntent();
//        boolean isMuaNgay = intent.getBooleanExtra("isMuaNgay", false);
//
//        if (isMuaNgay) {
//            // ===== LUỒNG MUA NGAY =====
//            int masp = intent.getIntExtra("masp", 0);
//            String tensp = intent.getStringExtra("tensp");
//            int gia = intent.getIntExtra("gia", 0);
//            String hinhanh = intent.getStringExtra("hinhanh");
//            int soluong = intent.getIntExtra("soluong", 1);
//
//            gioHangList.clear();
//
//            CHITIETGIOHANG item = new CHITIETGIOHANG(
//                    0,
//                    masp,
//                    soluong,
//                    tensp,
//                    gia,
//                    hinhanh,
//                    SERVER.user.email
//            );
//            item.isSelected = true; // ⭐ RẤT QUAN TRỌNG
//
//            gioHangList.add(item);
//
//            adapter = new CartAdapter(this, gioHangList, null);
//            recyclerView.setAdapter(adapter);
//
//            capNhatTien();
//
//        } else {
//            // ===== LUỒNG THANH TOÁN GIỎ HÀNG =====
//            String gioHangJSON = intent.getStringExtra("gioHangListJSON");
//
//            if (gioHangJSON != null && !gioHangJSON.isEmpty()) {
//                gioHangList.clear();
//                try {
//                    JSONArray arr = new JSONArray(gioHangJSON);
//                    for (int i = 0; i < arr.length(); i++) {
//                        JSONObject obj = arr.getJSONObject(i);
//                        CHITIETGIOHANG item = new CHITIETGIOHANG(
//                                obj.optInt("magio", 0),
//                                obj.getInt("masp"),
//                                obj.getInt("soluong"),
//                                obj.getString("tensp"),
//                                obj.getInt("gia"),
//                                obj.getString("hinhanh"),
//                                obj.getString("email")
//                        );
//                        item.isSelected = true;
//                        gioHangList.add(item);
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//
//                adapter = new CartAdapter(this, gioHangList, null);
//                recyclerView.setAdapter(adapter);
//                capNhatTien();
//            }
//
//
//
//
//
//
////            else {
////                loadGioHang();
////            }
//        }

//        Intent intent = getIntent();
//        boolean isMuaNgay = intent.getBooleanExtra("isMuaNgay", false);
//
//        gioHangList.clear();
//
//        if (isMuaNgay) {
//            // ===== MUA NGAY =====
//            CHITIETGIOHANG item = new CHITIETGIOHANG(
//                    0,
//                    intent.getIntExtra("masp", 0),
//                    intent.getIntExtra("soluong", 1),
//                    intent.getStringExtra("tensp"),
//                    intent.getIntExtra("gia", 0),
//                    intent.getStringExtra("hinhanh"),
//                    SERVER.user.email
//            );
//            item.isSelected = true; // ⭐ BẮT BUỘC
//            gioHangList.add(item);
//
//        } else {
//            // ===== THANH TOÁN GIỎ HÀNG =====
//            String gioHangJSON = intent.getStringExtra("gioHangListJSON");
//
//            if (gioHangJSON == null || gioHangJSON.isEmpty()) {
//                Toast.makeText(this,
//                        "Không có sản phẩm để thanh toán",
//                        Toast.LENGTH_SHORT).show();
//                finish();
//                return;
//            }
//
//            try {
//                JSONArray arr = new JSONArray(gioHangJSON);
//                for (int i = 0; i < arr.length(); i++) {
//                    JSONObject obj = arr.getJSONObject(i);
//                    CHITIETGIOHANG item = new CHITIETGIOHANG(
//                            obj.getInt("magio"),
//                            obj.getInt("masp"),
//                            obj.getInt("soluong"),
//                            obj.getString("tensp"),
//                            obj.getInt("gia"),
//                            obj.getString("hinhanh"),
//                            obj.getString("email")
//                    );
//                    item.isSelected = true; // ⭐ BẮT BUỘC
//                    gioHangList.add(item);
//                }
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//
//// GẮN ADAPTER 1 LẦN DUY NHẤT
//        adapter = new CartAdapter(this, gioHangList, null);
//        recyclerView.setAdapter(adapter);
//        capNhatTien();

        Intent intent = getIntent();
        boolean isMuaNgay = intent.getBooleanExtra("isMuaNgay", false);
        gioHangList.clear();

        String gioHangJSON = intent.getStringExtra("gioHangListJSON");

        if (gioHangJSON != null && !gioHangJSON.isEmpty()) {
            // Dù mua ngay hay giỏ hàng, vẫn parse JSON
            try {
                JSONArray arr = new JSONArray(gioHangJSON);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    CHITIETGIOHANG item = new CHITIETGIOHANG(
                            obj.optInt("magio", 0),          // magio
                            obj.getInt("masp"),              // masp
                            obj.getString("email"),          // email
                            obj.getInt("soluong"),           // soluong
                            obj.getString("tensp"),          // tensp
                            obj.getString("hinhanh"),        // hinhanh
                            obj.getString("dungluong"),      // dungluong
                            obj.getInt("gia")        // giagiohang

                    );

                    item.isSelected = true;
                    gioHangList.add(item);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (isMuaNgay) {
            // Chỉ khi không có JSON, fallback sang lấy trực tiếp
            CHITIETGIOHANG item = new CHITIETGIOHANG(
                    0,                                      // magio
                    intent.getIntExtra("masp", 0),          // masp
                    SERVER.user.email,                      // email
                    intent.getIntExtra("soluong", 1),       // soluong
                    intent.getStringExtra("tensp"),         // tensp
                    intent.getStringExtra("hinhanh"),       // hinhanh
                    intent.getStringExtra("dungluong"),     // dungluong
                    intent.getIntExtra("gia", 0)         // giagiohang
                                                   // isSelected
            );

            item.isSelected = true;
            gioHangList.add(item);
        }

        adapter = new CartAdapter(this, gioHangList, null);
        recyclerView.setAdapter(adapter);
        capNhatTien();

        btnthoat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });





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
                String chonVC = parent.getItemAtPosition(position).toString();

                if (chonVC.equals("Giao hàng nhanh")) {
                    phiVanChuyen = 20000;
                } else if (chonVC.equals("Giao hàng tiết kiệm")) {
                    phiVanChuyen = 10000;
                } else {
                    phiVanChuyen = 0; // tiêu chuẩn
                }


                capNhatTien();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                phiVanChuyen = 0;
            }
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
                // themHoaDon();
                //  gioHangList.clear();

//                // Tạo danh sách sản phẩm đang thanh toán (bản sao)
//                ArrayList<CHITIETGIOHANG> gioHangListThanhToan = new ArrayList<>(gioHangList);
//                themHoaDon(gioHangListThanhToan);
//                ArrayList<CHITIETGIOHANG> listThanhToan = new ArrayList<>();
//                for (CHITIETGIOHANG item : gioHangList) {
//                    if (item.isSelected) listThanhToan.add(item);
//                }
//
//                if (listThanhToan.isEmpty()) {
//                    Toast.makeText(ThanhToanActivity.this, "Vui lòng chọn sản phẩm để thanh toán", Toast.LENGTH_SHORT).show();
//                    return;
//                }


//                ArrayList<CHITIETGIOHANG> listThanhToan = new ArrayList<>();
//
//                Intent intent = getIntent();
//                boolean isMuaNgay = intent.getBooleanExtra("isMuaNgay", false);
//
//                if (isMuaNgay) {
//                    // 👉 MUA NGAY: THANH TOÁN 1 SẢN PHẨM DUY NHẤT
//                    listThanhToan.addAll(gioHangList);
//                } else {
//                    // 👉 GIỎ HÀNG: CHỈ LẤY SẢN PHẨM ĐƯỢC CHỌN
//                    for (CHITIETGIOHANG item : gioHangList) {
//                        if (item.isSelected) {
//                            listThanhToan.add(item);
//                        }
//                    }
//                }
//
//                if (listThanhToan.isEmpty()) {
//                    Toast.makeText(ThanhToanActivity.this,
//                            "Vui lòng chọn sản phẩm để thanh toán",
//                            Toast.LENGTH_SHORT).show();
//
//                    return;
//                }

                ArrayList<CHITIETGIOHANG> listThanhToan = new ArrayList<>();

                for (CHITIETGIOHANG item : gioHangList) {
                    if (item.isSelected) {
                        listThanhToan.add(item);
                    }
                }

                if (listThanhToan.isEmpty()) {
                    Toast.makeText(ThanhToanActivity.this,
                            "Vui lòng chọn sản phẩm để thanh toán",
                            Toast.LENGTH_SHORT).show();
                    return;
                }



                // Gọi hàm thanh toán với danh sách sản phẩm được chọn
                themHoaDon(listThanhToan);

            }
        });
    }

    private void capNhatTien() {
        ArrayList<CHITIETGIOHANG> listChon = new ArrayList<>();
        for (CHITIETGIOHANG item : gioHangList) {
            if (item.isSelected) listChon.add(item);
        }

        int tongTien = getTongTien(listChon); // sử dụng phương thức mới

       // int tongTien = getTongTien();
        int soTienGiam = tongTien * phanTramGiam / 100;
        int tongSauGiam = tongTien - soTienGiam;

      //  int phiVC = 0;

        int tongCuoi = tongSauGiam + phiVanChuyen;

        tvTongTienThanhToan.setText("Tổng tiền gốc: " + NumberFormat.getNumberInstance().format(tongTien) + " đ");
        tvGiamGia.setText("Giảm: " + NumberFormat.getNumberInstance().format(soTienGiam) + " đ");
        tvTongSauGiam.setText("Còn lại: " + NumberFormat.getNumberInstance().format(tongCuoi) + " đ");
    }

//    private int getTongTien() {
//        int tong = 0;
//        for (CHITIETGIOHANG item : gioHangList) {
//            tong += item.gia * item.soluong;
//        }
//        return tong;
//    }

//    private int getTongTien() {
//        int tong = 0;
//        for (CHITIETGIOHANG item : gioHangList) {
//            if (item.isSelected) {
//                tong += item.gia * item.soluong;
//            }
//        }
//        return tong;
//    }


    private int getTongTien(ArrayList<CHITIETGIOHANG> list) {
        int tong = 0;
        for (CHITIETGIOHANG item : list) {
          //  tong += item.gia * item.soluong;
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
                                ldgh.getInt("magio"),           // magio
                                ldgh.getInt("masp"),            // masp
                                SERVER.user.email,              // email
                                ldgh.getInt("soluong"),         // soluong
                                ldgh.getString("tensp"),        // tensp
                                ldgh.getString("hinhanh"),      // hinhanh
                                ldgh.getString("dungluong"),    // dungluong
                                ldgh.getInt("gia")    // ⭐ GIÁ THEO DUNG LƯỢNG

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







    private void themHoaDon(ArrayList<CHITIETGIOHANG> gioHangListThanhToan) {

        // Tạo danh sách sản phẩm đang thanh toán (bản sao)
        // ArrayList<CHITIETGIOHANG> gioHangListThanhToan = new ArrayList<>(gioHangList);

        Response.Listener<String> thanhcong = new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                try {
                    JSONObject obj = new JSONObject(response);
                    if (obj.getString("status").equals("success")) {

//
//                        for (CHITIETGIOHANG item : gioHangListThanhToan) {
//                            gioHangList.remove(item);
//                            xoaGioHangTrenServer(item.masp);
//                        }

                        startActivity(new Intent(
                                ThanhToanActivity.this,
                                ChoXacNhanActivity.class
                        ));
                        finish();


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
                           // themhd.put("gia", item.gia);
                            themhd.put("gia", item.gia);

                            themhd.put("soluong", item.soluong);
                            themhd.put("hinhanh", item.hinhanh);
                            themhd.put("dungluong", item.dungluong);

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



                      //  int tongTienSauGiam = getTongTien() - getTongTien() * phanTramGiam / 100 ;
                        // int tongTienSauGiam = getTongTien(gioHangListThanhToan) - getTongTien(gioHangListThanhToan) * phanTramGiam / 100;
                        int tongTienSauGiam =
                                getTongTien(gioHangListThanhToan)
                                        - getTongTien(gioHangListThanhToan) * phanTramGiam / 100
                                        + phiVanChuyen;

                        intent.putExtra("tongTienCuoi", tongTienSauGiam);
                        intent.putExtra("phiVanChuyen", phiVanChuyen);


                        startActivity(intent);

                       // finish();

                        // gioHangList.clear();
                       // if (adapter != null) adapter.notifyDataSetChanged();
                       // capNhatTien();


                        // Xóa từng sản phẩm đã thanh toán khỏi giỏ hàng local và server
                        for (CHITIETGIOHANG item : gioHangListThanhToan) {
                            gioHangList.remove(item); // xoá local
                            xoaGioHangTrenServer(item.masp); // xoá server
                        }

                        if (adapter != null) adapter.notifyDataSetChanged();
                        capNhatTien();
                        // Xóa mã giảm giá đã sử dụng (SharedPreferences)
                        SharedPreferences sp = getSharedPreferences("GiamGiaSP", MODE_PRIVATE);
                        sp.edit().remove("maDaNhan").remove("giamPhanTram").apply();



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
                // int tongTienSauGiam = getTongTien() - getTongTien() * phanTramGiam / 100;
                //int tongTienSauGiam = getTongTien(gioHangListThanhToan) - getTongTien(gioHangListThanhToan) * phanTramGiam / 100;
                int tongTienSauGiam =
                        getTongTien(gioHangListThanhToan)
                                - getTongTien(gioHangListThanhToan) * phanTramGiam / 100
                                + phiVanChuyen;

                params.put("tongtien", String.valueOf(tongTienSauGiam));

//                int phiVC = 0;
//                String chonVC = spPTVC.getSelectedItem() != null ? spPTVC.getSelectedItem().toString() : "";
//                if (chonVC.contains("nhanh")) phiVC = 20000;
//                tongTienSauGiam += phiVC;

                params.put("email", SERVER.user.email);
                params.put("tongtien", String.valueOf(tongTienSauGiam));
                params.put("maGiamGia", etMaGiamGia.getText().toString().trim());
                params.put("phanTramGiam", String.valueOf(phanTramGiam));
                params.put("phuongThucThanhToan", spPTTT.getSelectedItem().toString());
                //params.put("phuongThucVanChuyen", chonVC);
                params.put("phiVanChuyen", String.valueOf(phiVanChuyen));
                params.put("phuongThucVanChuyen", spPTVC.getSelectedItem().toString());


                JSONArray arr = new JSONArray();
                try {
                    for (CHITIETGIOHANG item : gioHangListThanhToan) {
                        JSONObject objItem = new JSONObject();
                        objItem.put("masp", item.masp);
                        objItem.put("soluong", item.soluong);
                       // objItem.put("dongia", item.gia);
                       // objItem.put("thanhtien", item.gia * item.soluong);
                        objItem.put("dongia", item.gia);
                        objItem.put("thanhtien", item.gia * item.soluong);
                        objItem.put("dungluong", item.dungluong);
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









//    private void themHoaDon(ArrayList<CHITIETGIOHANG> gioHangListThanhToan) {
//
//        Response.Listener<String> thanhcong = new Response.Listener<String>() {
//            @Override
//            public void onResponse(String response) {
//                try {
//                    JSONObject obj = new JSONObject(response);
//                    if (obj.getString("status").equals("success")) {
//
//                        // XÓA SẢN PHẨM ĐÃ THANH TOÁN
//                        for (CHITIETGIOHANG item : gioHangListThanhToan) {
//                            gioHangList.remove(item);
//                            xoaGioHangTrenServer(item.masp);
//                        }
//
//                        Toast.makeText(
//                                ThanhToanActivity.this,
//                                "Thanh toán thành công!",
//                                Toast.LENGTH_SHORT
//                        ).show();
//
//                        // 👉 CHỈ CHO NGƯỜI MUA VÀO TRANG CHỜ XÁC NHẬN
//                        startActivity(new Intent(
//                                ThanhToanActivity.this,
//                                ChoXacNhanActivity.class
//                        ));
//                        finish();
//
//
//
//                    String hoten = tvHotenKH.getText().toString()
//                                .replace("Tên khách hàng :", "");
//                        String diachi = tvDiaChiKH.getText().toString()
//                                .replace("Địa chỉ nhận hàng:", "");
//                        String sdt = tvSDTKH.getText().toString()
//                                .replace("SĐT nhận hàng :", "");
//
//                        Intent intent = new Intent(
//                                ThanhToanActivity.this,
//                                ThongTinDatHangThanhCongActivity.class
//                        );
//
//                        JSONArray arr = new JSONArray();
//                        for (CHITIETGIOHANG item : gioHangList) {
//                            JSONObject themhd = new JSONObject();
//                            themhd.put("masp", item.masp);
//                            themhd.put("tensp", item.tensp);
//                            themhd.put("gia", item.gia);
//                            themhd.put("soluong", item.soluong);
//                            themhd.put("hinhanh", item.hinhanh);
//                            arr.put(themhd);
//                        }
//
//                        intent.putExtra("gioHangListJSON", arr.toString());
//                        intent.putExtra("hoten", hoten);
//                        intent.putExtra("diachi", diachi);
//                        intent.putExtra("sdt", sdt);
//                        intent.putExtra("maGiamGia",
//                                etMaGiamGia.getText().toString().trim());
//                        intent.putExtra("phanTramGiam", phanTramGiam);
//                        intent.putExtra("phuongThucThanhToan",
//                                spPTTT.getSelectedItem().toString());
//                        intent.putExtra("phuongThucVanChuyen",
//                                spPTVC.getSelectedItem().toString());
//
//                        int tongTienSauGiam =
//                                getTongTien(gioHangListThanhToan)
//                                        - getTongTien(gioHangListThanhToan)
//                                        * phanTramGiam / 100;
//
//                        intent.putExtra("tongTienCuoi", tongTienSauGiam);
//
//                        startActivity(intent);
//
//                    } else {
//                        Toast.makeText(ThanhToanActivity.this,
//                                obj.optString("message", "Thanh toán thất bại"),
//                                Toast.LENGTH_SHORT).show();
//                    }
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                    Toast.makeText(ThanhToanActivity.this,
//                            "Lỗi phản hồi server", Toast.LENGTH_SHORT).show();
//                }
//            }
//        };
//
//        Response.ErrorListener thatbai = error ->
//                Toast.makeText(ThanhToanActivity.this,
//                        "Không kết nối được server", Toast.LENGTH_SHORT).show();
//
//        StringRequest request = new StringRequest(
//                Request.Method.POST,
//                SERVER.url_Themhoadon,
//                thanhcong,
//                thatbai
//        ) {
//            @Nullable
//            @Override
//            protected Map<String, String> getParams() {
//                Map<String, String> params = new HashMap<>();
//
//                int tongTienSauGiam =
//                        getTongTien(gioHangListThanhToan)
//                                - getTongTien(gioHangListThanhToan)
//                                * phanTramGiam / 100;
//
//                int phiVC = 0;
//                String chonVC = spPTVC.getSelectedItem() != null
//                        ? spPTVC.getSelectedItem().toString()
//                        : "";
//                if (chonVC.contains("nhanh")) phiVC = 20000;
//                tongTienSauGiam += phiVC;
//
//                params.put("email", SERVER.user.email);
//                params.put("tongtien", String.valueOf(tongTienSauGiam));
//                params.put("maGiamGia",
//                        etMaGiamGia.getText().toString().trim());
//                params.put("phanTramGiam",
//                        String.valueOf(phanTramGiam));
//                params.put("phuongThucThanhToan",
//                        spPTTT.getSelectedItem().toString());
//                params.put("phuongThucVanChuyen", chonVC);
//
//                JSONArray arr = new JSONArray();
//                try {
//                    for (CHITIETGIOHANG item : gioHangListThanhToan) {
//                        JSONObject objItem = new JSONObject();
//                        objItem.put("masp", item.masp);
//                        objItem.put("soluong", item.soluong);
//                        objItem.put("dongia", item.gia);
//                        objItem.put("thanhtien",
//                                item.gia * item.soluong);
//                        arr.put(objItem);
//                    }
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//
//                params.put("chitiethoadon", arr.toString());
//                return params;
//            }
//        };
//
//        Volley.newRequestQueue(this).add(request);
//    }









    // Hàm xóa sản phẩm trên server
    private void xoaGioHangTrenServer(int masp) {
        StringRequest request = new StringRequest(Request.Method.POST, SERVER.url_xoaGiohang,
                response -> {}, error -> Toast.makeText(this, "Không xóa được sản phẩm trong giỏ hàng", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("email", SERVER.user.email);
                params.put("masp", String.valueOf(masp));
                return params;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }

    // Hàm tính tổng tiền cho danh sách sản phẩm bất kỳ
//    private int getTongTien(ArrayList<CHITIETGIOHANG> list) {
//        int tong = 0;
//        for (CHITIETGIOHANG item : list) {
//            tong += item.gia * item.soluong;
//        }
//        return tong;
//    }
//

//    private int getTongTien() {
//        int tong = 0;
//        for (CHITIETGIOHANG item : gioHangList) {
//            if (item.isSelected) {
//                tong += item.gia * item.soluong;
//            }
//        }
//        return tong;
//    }








    @Override
    protected void onResume() {
        super.onResume();
        loadThongTinKhachHang();
    }




}
