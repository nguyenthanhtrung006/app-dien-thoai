package com.example.doancuoikyappbandienthoai.FRAGMENT;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.doancuoikyappbandienthoai.ADAPTER.CartAdapter;
import com.example.doancuoikyappbandienthoai.MODEL.CHITIETGIOHANG;
import com.example.doancuoikyappbandienthoai.MainActivity;
import com.example.doancuoikyappbandienthoai.R;
import com.example.doancuoikyappbandienthoai.SERVER;
import com.example.doancuoikyappbandienthoai.ThanhToanActivity;
import com.example.doancuoikyappbandienthoai.databinding.CartFramentLayoutBinding;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;

public class CartFragment extends Fragment {

    private CartFramentLayoutBinding ghbinding;
    private ArrayList<CHITIETGIOHANG> arrlistchitietgiohang = new ArrayList<>();
    private CartAdapter ghadapter;
    private RequestQueue requestQueue;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        ghbinding = CartFramentLayoutBinding.inflate(inflater, container, false);
        return ghbinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        requestQueue = Volley.newRequestQueue(getContext());

        ghbinding.rvGiohang.setLayoutManager(new LinearLayoutManager(getContext()));

        loadGioHang();

//        ghbinding.btnmuahang.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                if (arrlistchitietgiohang.isEmpty()) {
//                    Toast.makeText(getContext(), "Giỏ hàng trống!", Toast.LENGTH_SHORT).show();
//                    return;
//                }
//                startActivity(new Intent(getContext(), ThanhToanActivity.class));
//            }
//        });

        // Nút mua hàng
        ghbinding.btnmuahang.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArrayList<CHITIETGIOHANG> listChon = new ArrayList<>();
                for (CHITIETGIOHANG item : arrlistchitietgiohang) {
                    if (item.isSelected) listChon.add(item);
                }

                if (listChon.isEmpty()) {
                    Toast.makeText(getContext(), "Vui lòng chọn sản phẩm để thanh toán", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Truyền danh sách sản phẩm đã chọn sang ThanhToanActivity
                Intent intent = new Intent(getContext(), ThanhToanActivity.class);
                JSONArray arr = new JSONArray();
                try {
                    for (CHITIETGIOHANG item : listChon) {
                        JSONObject obj = new JSONObject();
                        obj.put("magio", item.magio);
                        obj.put("masp", item.masp);
                        obj.put("soluong", item.soluong);
                        obj.put("tensp", item.tensp);
                       // obj.put("gia", item.gia);
                        obj.put("gia", item.gia);
                        obj.put("thanhtien", item.gia * item.soluong);
                        obj.put("hinhanh", item.hinhanh);
                        obj.put("email", item.email);
                        //obj.put("dungluong", item.dungluong);
                        obj.put("dungluong", item.dungluong != null ? item.dungluong : "");
                        arr.put(obj);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                intent.putExtra("gioHangListJSON", arr.toString());
                intent.putExtra("isMuaNgay", true); // đánh dấu là mua ngay các sản phẩm đã chọn
                startActivity(intent);


                // --- CẬP NHẬT GIỎ HÀNG SAU KHI MUA ---
                // arrlistchitietgiohang.removeAll(listChon);
                // if (ghadapter != null) ghadapter.notifyDataSetChanged();

//                // --- CẬP NHẬT ITEM TOTAL VÀ BADGE ---
//                SERVER.itemTotal -= listChon.size();
//                if (SERVER.itemTotal < 0) SERVER.itemTotal = 0;
//                ((MainActivity) getActivity()).capNhatBadge();

                int tongSoLuongChon = 0;
                for (CHITIETGIOHANG item : listChon) {
                    tongSoLuongChon += item.soluong; // tính tổng số lượng thực của sản phẩm đã chọn
                }
                // SERVER.itemTotal -= tongSoLuongChon;
                // if (SERVER.itemTotal < 0) SERVER.itemTotal = 0;

// Cập nhật badge và lưu SharedPreferences
                ((MainActivity) getActivity()).capNhatBadge();


                // Cập nhật tổng tiền
                tinhTongTien();



            }

        });

    }

    @Override
    public void onResume() {
        super.onResume();
        loadGioHang();
    }

    private void loadGioHang() {

        Response.Listener<JSONArray> thanhcong = new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
               arrlistchitietgiohang.clear();
                try {
                    int tongTien = 0;
                    int tongSoLuong = 0; // tổng số lượng tất cả sản phẩm
                    for (int i = 0; i < response.length(); i++) {
                        JSONObject giohang = response.getJSONObject(i);
                        CHITIETGIOHANG gh = new CHITIETGIOHANG(
                                giohang.getInt("magio"),       // 1. magio
                                giohang.getInt("masp"),        // 2. masp
                                SERVER.user.email,             // 3. email
                                giohang.getInt("soluong"),     // 4. soluong
                                giohang.getString("tensp"),    // 5. tensp
                                giohang.getString("hinhanh"),  // 6. hinhanh
                                giohang.getString("dungluong"),// 7. dungluong
                                giohang.getInt("gia") // 8. giagiohang

                        );

                        arrlistchitietgiohang.add(gh);
                       // tongTien += gh.gia * gh.soluong;
                        tongTien += gh.gia * gh.soluong;

                        tongSoLuong += gh.soluong; // cộng số lượng sản phẩm
                    }
                    // Cập nhật SERVER.itemTotal đúng với dữ liệu server
                    SERVER.itemTotal = tongSoLuong;
                    ((MainActivity) getActivity()).capNhatBadge(); // cập nhật badge


                    ghadapter = new CartAdapter(getContext(), arrlistchitietgiohang, new CartAdapter.OnCartChangeListener() {
                        @Override
                        public void onCartChanged() {

                            tinhTongTien();



                            // đồng thời cập nhật tổng số lượng khi tăng/giảm sản phẩm
                            int tongSL = 0;
                            for (CHITIETGIOHANG item : arrlistchitietgiohang) {
                                tongSL += item.soluong;
                            }
                            SERVER.itemTotal = tongSL;
                            ((MainActivity) getActivity()).capNhatBadge();


                        }
                    });
                    ghbinding.rvGiohang.setAdapter(ghadapter);

                    tinhTongTien();

                } catch (Exception e) {
                    e.printStackTrace();

                    Snackbar.make(getContext(), ghbinding.getRoot(), "Lỗi tải giỏ hàng", Snackbar.LENGTH_SHORT).show();
                }
            }
        };

        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Snackbar.make(getContext(), ghbinding.getRoot(), "Lỗi kết nối server", Snackbar.LENGTH_SHORT).show();

            }
        };


        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(SERVER.url_loadGiohang + "?email=" + SERVER.user.email,
                thanhcong, thatbai);

        RequestQueue requestQueue = Volley.newRequestQueue(getContext());
        requestQueue.add(jsonArrayRequest);
    }




//    private void tinhTongTien() {
//        int tongTien = 0;
//        for (CHITIETGIOHANG item : arrlistchitietgiohang) {
//            tongTien += item.gia * item.soluong;
//        }
//        ghbinding.tvtongtiensp.setText(NumberFormat.getNumberInstance().format(tongTien) + " đ");
//    }

//private void tinhTongTien() {
//    int tongTien = 0;
//    for (CHITIETGIOHANG item : arrlistchitietgiohang) {
//        if (item.isSelected) { // chỉ tính các sản phẩm được chọn
//            // tongTien += item.gia * item.soluong;
//            giohang.getInt("giagiohang"), // ← sửa ở đây
//        }
//    }
//    ghbinding.tvtongtiensp.setText(NumberFormat.getNumberInstance().format(tongTien) + " đ");
//}
private void tinhTongTien() {
    int tongTien = 0;
    for (CHITIETGIOHANG item : arrlistchitietgiohang) {
        if (item.isSelected) { // chỉ tính các sản phẩm được chọn
            tongTien += item.gia * item.soluong; // ← đúng
        }
    }
    ghbinding.tvtongtiensp.setText(NumberFormat.getNumberInstance().format(tongTien) + " đ");
}


}