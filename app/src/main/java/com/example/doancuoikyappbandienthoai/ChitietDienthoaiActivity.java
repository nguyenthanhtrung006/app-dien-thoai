package com.example.doancuoikyappbandienthoai;

import static com.example.doancuoikyappbandienthoai.SERVER.user;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.doancuoikyappbandienthoai.ADAPTER.DanhgiaAdapter;
import com.example.doancuoikyappbandienthoai.ADAPTER.DienthoaiAdapter;
import com.example.doancuoikyappbandienthoai.ADAPTER.SlideImageAdapter;
import com.example.doancuoikyappbandienthoai.MODEL.CHITIETGIOHANG;
import com.example.doancuoikyappbandienthoai.MODEL.DANHGIA;
import com.example.doancuoikyappbandienthoai.MODEL.DIENTHOAI;
import com.example.doancuoikyappbandienthoai.MODEL.HINH;
import com.example.doancuoikyappbandienthoai.databinding.ActivityChitietDienthoaiBinding;
import com.example.doancuoikyappbandienthoai.databinding.ActivityMainBinding;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.badge.BadgeUtils;
import com.google.android.material.badge.ExperimentalBadgeUtils;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ChitietDienthoaiActivity extends AppCompatActivity implements View.OnClickListener {

    BadgeDrawable badgeDrawable;
    DIENTHOAI dienthoai;
    ActivityChitietDienthoaiBinding binding;
    ArrayList<DANHGIA> danhGiaList;
    DanhgiaAdapter danhGiaAdapter;
    ArrayList<DIENTHOAI> dienthoaiArrayList = new ArrayList<>();
    DienthoaiAdapter dienthoaiAdapter;

    int giaGoc;          // giá ban đầu
    int giaHienTai;      // giá sau khi chọn GB




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChitietDienthoaiBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbarcts);
        getSupportActionBar().setTitle("");

        dienthoai = (DIENTHOAI) getIntent().getSerializableExtra("DIENTHOAI");

        loadChiTietDienThoai();
        loadSpinnerSoluong();
        loadSlide();
        loadCauHinhDienThoai();
        setupDanhGiaRecycler();
        loadDanhGia();
        loadSanPhamtuongtu(dienthoai);
        loadSpinnerDungLuong();



        binding.buttomback.setOnClickListener(this);
        binding.btnthemgiohang.setOnClickListener(this);
        binding.btnmuangay.setOnClickListener(this);
        binding.headerConfig.setOnClickListener(this);


        binding.btnguidanhgia.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String binhluan = binding.edtBinhLuan.getText().toString().trim();
                int sao = (int) binding.ratingBarDanhGiaMoi.getRating();

                if (binhluan.isEmpty()) {
                    Toast.makeText(v.getContext(), "Nhập đánh giá", Toast.LENGTH_SHORT).show();
                    return;
                }

                guiDanhGia(binhluan, sao);
            }
        });

        binding.headerConfig.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (binding.contentConfig.getVisibility() == View.GONE) {
                    binding.contentConfig.setVisibility(View.VISIBLE);
                    binding.nutmuitenxoxuong.setRotation(180);
                } else {
                    binding.contentConfig.setVisibility(View.GONE);
                    binding.nutmuitenxoxuong.setRotation(0);
                }
            }
        });


    }

    private void loadSpinnerDungLuong() {
        ArrayList<String> list = new ArrayList<>();
        list.add("64GB");
        list.add("128GB (+2.000.000đ)");
        list.add("256GB (+4.000.000đ)");

        binding.spinnerDungLuong.setAdapter(
                new android.widget.ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        list
                )
        );

        giaGoc = dienthoai.gia;
        giaHienTai = giaGoc;

        binding.spinnerDungLuong.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        if (position == 0) {
                            giaHienTai = giaGoc;
                        } else if (position == 1) {
                            giaHienTai = giaGoc + 2000000;
                        } else if (position == 2) {
                            giaHienTai = giaGoc + 4000000;
                        }

                        binding.tvgiaban.setText(
                                NumberFormat.getNumberInstance()
                                        .format(giaHienTai) + " đ"
                        );
                    }

                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) {}
                }
        );
    }







    private void loadSanPhamtuongtu(DIENTHOAI kiemtradienthoai) {
        dienthoaiArrayList.clear();
        dienthoaiAdapter = new DienthoaiAdapter(this,dienthoaiArrayList);
        binding.rvSanPhamTuongTu.setAdapter(dienthoaiAdapter);
        binding.rvSanPhamTuongTu.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        Response.Listener<String> thanhcong = new Response.Listener<String>() {

            @Override
            public void onResponse(String response) {
                if(response.length() > 0 ){
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        for (int i = 0; i < jsonArray.length(); i++)
                        {
                            DIENTHOAI dienthoai = new DIENTHOAI();
                            JSONObject rowdienthoai = jsonArray.getJSONObject(i);

                            dienthoai.maSp = rowdienthoai.getString("masp");
                            dienthoai.tenSp = rowdienthoai.getString("tensp");
                            dienthoai.gia = rowdienthoai.getInt("gia");
                            dienthoai.mota = rowdienthoai.getString("mota");
                            dienthoai.hinhanh = rowdienthoai.getString("hinhanh");
                            dienthoai.mahang = rowdienthoai.getString("mahang");
                            dienthoai.ngaycapnhat = rowdienthoai.getString("ngaycapnhat");
                            dienthoai.soluongban = rowdienthoai.getInt("soluongban");
                            dienthoai.Hinhchitiet = rowdienthoai.getString("Hinhchitiet");

                            if (!dienthoai.maSp.equals(kiemtradienthoai.maSp)) {
                                dienthoaiArrayList.add(dienthoai);
                            }


                        }
                        dienthoaiAdapter.notifyDataSetChanged();

                    } catch (JSONException e) {
                        Toast.makeText(getApplicationContext(), "khong dduoc phep joson" + e.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e("LAYSACHMOI", e.getMessage());
                    }
                }

                Toast.makeText(ChitietDienthoaiActivity.this, "thành công nha " , Toast.LENGTH_SHORT).show();
            }

        };

        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(ChitietDienthoaiActivity.this, "that bai nha" + error.toString(), Toast.LENGTH_SHORT).show();
            }
        };
        StringRequest stringRequest = new StringRequest(Request.Method.POST,SERVER.url_getDienthoai, thanhcong,thatbai){
            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("dienthoaigi", "");
                params.put("mahang", kiemtradienthoai.mahang);

                return params;
            }
        };


        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest) ;

    }




    private void loadCauHinhDienThoai() {
        StringRequest request = new StringRequest(Request.Method.POST, SERVER.url_getCauhinh,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject cauhinh = new JSONObject(response);
                            binding.tvmanhinh.setText("Màn hình: " + cauhinh.getString("manhinh"));
                            binding.tvchip.setText("Chip: " + cauhinh.getString("chip"));
                            binding.tvram.setText("RAM: " + cauhinh.getString("ram"));
                            binding.tvbonho.setText("Bộ nhớ: " + cauhinh.getString("bonho"));
                            binding.tvcamera.setText("Camera: " + cauhinh.getString("camera"));
                            binding.tvpin.setText("Pin: " + cauhinh.getString("pin"));
                            binding.tvhedieuhanh.setText("Hệ Điều Hành: " + cauhinh.getString("hedieuhanh"));
                        } catch (JSONException e) {
                            Toast.makeText(ChitietDienthoaiActivity.this, "Lỗi dữ liệu JSON", Toast.LENGTH_SHORT).show();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(ChitietDienthoaiActivity.this, "Không thể kết nối server", Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("masp", String.valueOf(dienthoai.maSp));

                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);
    }


    private void setupDanhGiaRecycler() {
        danhGiaList = new ArrayList<>();
        danhGiaAdapter = new DanhgiaAdapter(this, danhGiaList);
        binding.rvbangdanhgia.setLayoutManager(new LinearLayoutManager(this));
        binding.rvbangdanhgia.setAdapter(danhGiaAdapter);
    }


    private void loadDanhGia() {

        Response.Listener<String> thanhcong = new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                danhGiaList.clear();
                if (!response.trim().equals("fail")) {
                    try {
                        JSONArray array = new JSONArray(response);
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject danhgia = array.getJSONObject(i);
                            DANHGIA dg = new DANHGIA();
                            dg.email = danhgia.getString("email");
                            dg.binhluan = danhgia.getString("binhluan");
                            dg.sao = danhgia.getInt("sao");
                            dg.ngaydg = danhgia.getString("ngaydg");
                            danhGiaList.add(dg);
                        }
                        danhGiaAdapter.notifyDataSetChanged();
                        Toast.makeText(ChitietDienthoaiActivity.this, "Tải danh sách đánh giá thành công", Toast.LENGTH_SHORT).show();
                    } catch (JSONException e) {
                        Toast.makeText(ChitietDienthoaiActivity.this, "Lỗi dữ liệu JSON", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ChitietDienthoaiActivity.this, "Không có đánh giá nào", Toast.LENGTH_SHORT).show();
                }
            }
        };


        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(ChitietDienthoaiActivity.this, "Không thể kết nối server", Toast.LENGTH_SHORT).show();
            }
        };


        StringRequest request = new StringRequest(Request.Method.POST, SERVER.url_getDanhgia, thanhcong, thatbai) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("masp", String.valueOf(dienthoai.maSp));
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);
    }


    private void guiDanhGia(String binhluan, int sao) {

        Response.Listener<String> thanhcong = new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (response.trim().equals("success")) {
                    Toast.makeText(ChitietDienthoaiActivity.this, "Gửi đánh giá thành công", Toast.LENGTH_SHORT).show();
                    binding.edtBinhLuan.setText("");
                    binding.ratingBarDanhGiaMoi.setRating(0);
                    loadDanhGia();
                } else {
                    Toast.makeText(ChitietDienthoaiActivity.this, "Gửi đánh giá thất bại", Toast.LENGTH_SHORT).show();
                }
            }
        };


        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(ChitietDienthoaiActivity.this, "Không thể kết nối server", Toast.LENGTH_SHORT).show();
            }
        };

        StringRequest request = new StringRequest(Request.Method.POST, SERVER.url_guiDanhgia, thanhcong, thatbai) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String>  thamso = new HashMap<>();
                thamso.put("masp", String.valueOf(dienthoai.maSp));
                thamso.put("email", SERVER.user.email);
                thamso.put("sao", String.valueOf(sao));
                thamso.put("binhluan", binhluan);
                return thamso;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(request);
    }




    private void loadSlide() {
        ArrayList<HINH> hinhArrayList = new ArrayList<>();
        hinhArrayList.add(new HINH(dienthoai.hinhanh));

        if (dienthoai.Hinhchitiet != null && !"null".equals(dienthoai.Hinhchitiet) && !dienthoai.Hinhchitiet.isEmpty()) {
            String[] mangHinh = dienthoai.Hinhchitiet.split(";");
            for (String hinh : mangHinh) {
                hinhArrayList.add(new HINH(hinh));
            }
        }

        SlideImageAdapter adapter = new SlideImageAdapter(this, hinhArrayList);
        binding.viewpagerSlide.setAdapter(adapter);
        binding.indicator3.setViewPager(binding.viewpagerSlide);
    }

    private void loadSpinnerSoluong() {
        ArrayList<String> array = new ArrayList<>();
        for (int i = 1; i <= 10; i++) array.add(i + "");
        binding.soluongmuaChitietSpinner.setAdapter(
                new android.widget.ArrayAdapter<>(this, android.R.layout.simple_list_item_1, array)
        );
    }

    private void loadChiTietDienThoai() {
        binding.tvtenDienthoai.setText(dienthoai.tenSp);
        binding.tvgiaban.setText(NumberFormat.getNumberInstance().format(dienthoai.gia) + " đ");
        binding.tvngaycapnhat.setText(dienthoai.ngaycapnhat);
        binding.tvsoluongmua.setText(dienthoai.soluongban + "");
        binding.ctmota.setText(dienthoai.mota);
        binding.tvHangSX1.setText(dienthoai.mahang);


    }


    void updateNumberItems(int number) {
        SERVER.itemTotal += number;
        badgeDrawable.setVisible(SERVER.itemTotal != 0);
        badgeDrawable.setNumber(SERVER.itemTotal);
    }

    @OptIn(markerClass = ExperimentalBadgeUtils.class)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.ctdienthoai_menu, menu);
        badgeDrawable = BadgeDrawable.create(this);
        BadgeUtils.attachBadgeDrawable(badgeDrawable, binding.toolbarcts, R.id.chitietsach_menu_cart);
        badgeDrawable.setVisible(SERVER.itemTotal != 0);
        return true;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.buttomback)
            finish();
        else if (id == R.id.btnthemgiohang) {
            try {

                int soluong = Integer.parseInt(binding.soluongmuaChitietSpinner.getSelectedItem().toString());


                updateNumberItems(soluong);



                if (dienthoai != null) {


                    String masp_string = dienthoai.maSp;


                    int masp_int = Integer.parseInt(masp_string);

                    themVaoGioHang(masp_int, soluong);

                } else {
                    Toast.makeText(this, "Lỗi: Không tìm thấy thông tin sản phẩm", Toast.LENGTH_SHORT).show();
                }

            } catch (NumberFormatException e) {
                // Bẫy lỗi này sẽ bắt cả lỗi nếu soluong hoặc masp_string không phải là số
                Toast.makeText(this, "Lỗi: Dữ liệu số lượng hoặc mã SP không hợp lệ", Toast.LENGTH_SHORT).show();
            }

        }



        else if (id == R.id.btnmuangay) {
            try {

                int soluong = Integer.parseInt(binding.soluongmuaChitietSpinner.getSelectedItem().toString());

                if (dienthoai != null) {

                    Intent intent = new Intent(ChitietDienthoaiActivity.this, ThanhToanActivity.class);
                    intent.putExtra("isMuaNgay", true);

                    intent.putExtra("masp", dienthoai.maSp);
                    intent.putExtra("tensp", dienthoai.tenSp);
                    intent.putExtra("gia", dienthoai.gia);
                    intent.putExtra("soluong", soluong);
                    intent.putExtra("hinhanh", dienthoai.hinhanh);


                    intent.putExtra("gia", giaHienTai);
                    intent.putExtra("dungluong",
                            binding.spinnerDungLuong.getSelectedItem().toString());


                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Không tìm thấy thông tin sản phẩm", Toast.LENGTH_SHORT).show();
                }

            } catch (NumberFormatException e) {
                Toast.makeText(this, "Lỗi: Dữ liệu không hợp lệ", Toast.LENGTH_SHORT).show();
            }
        }



    }


//---------
//----------------------------------


    private void themVaoGioHang(int masp, int soluong) {

        // Đảm bảo URL này đúng với tên file PHP trên server của bạn
        // (Tôi thấy bạn dùng url_themGiohang, nếu đúng rồi thì giữ nguyên)
        String url = SERVER.url_themGiohang;

        StringRequest request = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        // Xử lý phản hồi dạng String từ file PHP của bạn
                        String trimmedResponse = response.trim(); // Xóa khoảng trắng thừa

                        if (trimmedResponse.equalsIgnoreCase("success") || trimmedResponse.equalsIgnoreCase("updated")) {

                            String message = trimmedResponse.equalsIgnoreCase("success") ? "Thêm vào giỏ hàng thành công" : "Cập nhật giỏ hàng thành công";

                            Snackbar snackbar = Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_INDEFINITE);
                            // Bạn phải chắc chắn có màu green và white trong file colors.xml
                            snackbar.setBackgroundTint(getColor(R.color.green));
                            snackbar.setTextColor(getColor(R.color.white));
                            snackbar.setAction("Đóng", new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    snackbar.dismiss();
                                }
                            });
                            snackbar.show();

                        } else {
                            // Nếu server trả về "error_update", "error_insert" hoặc lỗi khác
                            Toast.makeText(ChitietDienthoaiActivity.this, "Lỗi server: " + trimmedResponse, Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Nếu lỗi Volley (mất mạng, không tìm thấy URL, v.v.)
                        Toast.makeText(ChitietDienthoaiActivity.this, "Lỗi kết nối: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                // Gửi dữ liệu lên khớp với file PHP của bạn
                params.put("masp", String.valueOf(masp));
                params.put("soluong", String.valueOf(soluong));
                params.put("email", SERVER.user.email); // Dùng email của user đã đăng nhập



                params.put("gia", String.valueOf(giaHienTai));
                params.put("dungluong", binding.spinnerDungLuong.getSelectedItem().toString());

                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }

    @Override
    public void finish() {
        Intent data = new Intent();
        data.putExtra("reload_cart", true); // báo hiệu cần cập nhật lại
        setResult(RESULT_OK, data);
        super.finish();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.chitietsach_menu_cart) {
            // Khi bấm icon giỏ hàng -> quay lại MainActivity và mở tab Giỏ hàng
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("open_cart", true);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }



}
