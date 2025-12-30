package com.example.doancuoikyappbandienthoai.FRAGMENT;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.doancuoikyappbandienthoai.ADAPTER.HangdienthoaiAdapter;
import com.example.doancuoikyappbandienthoai.ADAPTER.DienthoaiAdapter;
import com.example.doancuoikyappbandienthoai.MODEL.HANGSX;
import com.example.doancuoikyappbandienthoai.MODEL.DIENTHOAI;
import com.example.doancuoikyappbandienthoai.R;
import com.example.doancuoikyappbandienthoai.SERVER;
import com.example.doancuoikyappbandienthoai.databinding.HomeFragmentLayoutBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.squareup.picasso.Picasso;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class HomeFragment extends Fragment  {
    RequestQueue requestQueue;
    HomeFragmentLayoutBinding homeBinding;
    HangdienthoaiAdapter HangdienthoaiAdapter;
    ArrayList<HANGSX> hangsxArr = new ArrayList<>();
    DienthoaiAdapter dienthoaibanchayAdapter;
    DienthoaiAdapter dienthoaimoiyAdapter;
    ArrayList<DIENTHOAI> dienthoaiBanchayArray = new ArrayList<>();
    ArrayList<DIENTHOAI> dienthoaiMoiArray = new ArrayList<>();


    BottomNavigationView bottomNav;








    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        homeBinding = HomeFragmentLayoutBinding.inflate(inflater, container, false);
        return homeBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);



        bottomNav = requireActivity().findViewById(R.id.botton_navigation_view);
        bottomNav.setSelectedItemId(R.id.bottomButtons);



        requestQueue = Volley.newRequestQueue(getContext());
        loadViewFlipper();
        loadHangsx();
        loadDienthoaiBanchay();
        loadDienthoaiMoi();


        homeBinding.searchView.setIconifiedByDefault(false);
        homeBinding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {

                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
               dienthoaimoiyAdapter.getFilter().filter(newText);
               dienthoaibanchayAdapter.getFilter().filter(newText);
               return false;
            }
        });

        //1
        LocalBroadcastManager.getInstance(requireContext())
                .registerReceiver(capNhatTimHomeReceiver,
                        new IntentFilter("capnhat_tim_home"));



    }



private void loadViewFlipper() {
        Response.Listener<JSONArray> thanhcong = new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                if (response.length() > 0) {
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject rowqc = response.getJSONObject(i);
                            ImageView imageView = new ImageView(getContext());
                            Picasso.get().load(SERVER.server_slide + rowqc.getString("tenqc")).into(imageView);
                            imageView.setScaleType(ImageView.ScaleType.FIT_XY);
                            homeBinding.viewflipper.addView(imageView);

                        } catch (JSONException e) {
                            throw new RuntimeException(e);

                        }
                    }
                    homeBinding.viewflipper.setFlipInterval(2000);
                    homeBinding.viewflipper.startFlipping();
                }
            }
        };
        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Snackbar.make(getContext(),homeBinding.getRoot(),"Lỗi Rồi Bạn  ",Snackbar.LENGTH_LONG).show();
            }
        };

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(SERVER.url_getquangcao, thanhcong, thatbai);
        requestQueue.add(jsonArrayRequest);
    }








    private void loadDienthoaiBanchay() {
            dienthoaibanchayAdapter = new DienthoaiAdapter(getContext(), dienthoaiBanchayArray);
            homeBinding.rvdienthoaibanchay.setAdapter(dienthoaibanchayAdapter);
            homeBinding.rvdienthoaibanchay.setLayoutManager(new GridLayoutManager(getContext(), 2));

        Response.Listener<String> thanhcong = new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Snackbar.make(getContext(), homeBinding.getRoot(), "kết nối server thành công", Snackbar.LENGTH_LONG).show();

                if (response.length() > 0) {
                    try {

                        JSONArray jsonArray = new JSONArray(response);
                        for (int i = 0; i < jsonArray.length(); i++) {
                            DIENTHOAI dienthoai = new DIENTHOAI();
                            JSONObject rowdienthoai = jsonArray.getJSONObject(i);

                            dienthoai.maSp = rowdienthoai.getString("masp");
                            SharedPreferences pref = getContext().getSharedPreferences("YEUTHICH", Context.MODE_PRIVATE);
                            dienthoai.yeuThich = pref.getBoolean("yt_" + dienthoai.maSp, false);

                            dienthoai.tenSp = rowdienthoai.getString("tensp");
                            dienthoai.gia = rowdienthoai.getInt("gia");
                            dienthoai.mota = rowdienthoai.getString("mota");
                            dienthoai.hinhanh = rowdienthoai.getString("hinhanh");
                            dienthoai.mahang = rowdienthoai.getString("mahang");
                            dienthoai.ngaycapnhat = rowdienthoai.getString("ngaycapnhat");
                            dienthoai.soluongban = rowdienthoai.getInt("soluongban");
                            dienthoai.Hinhchitiet = rowdienthoai.getString("Hinhchitiet");
                            dienthoaiBanchayArray.add(dienthoai);
                        }
                        dienthoaibanchayAdapter.notifyDataSetChanged();

                        dienthoaibanchayAdapter.updateOriginalData(dienthoaiBanchayArray);

                    } catch (JSONException e) {

                        Snackbar.make(getContext(),homeBinding.getRoot(),"Lỗi Rồi Bạn  ",Snackbar.LENGTH_LONG).show();

                    }

                }
            }
        };
        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Snackbar.make(getContext(),homeBinding.getRoot(),"Lỗi Rồi Bạn  ",Snackbar.LENGTH_LONG).show();
            }
        };

        StringRequest stringRequest = new StringRequest(Request.Method.POST,
                SERVER.url_getDienthoai, thanhcong, thatbai) {

            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> thamso = new HashMap<>();
                thamso.put("dienthoaigi", "dienthoaibanchay");
                thamso.put("mahang", "");
                return thamso;
            }
        };
        requestQueue.add(stringRequest);

    }

    private void loadDienthoaiMoi() {
            dienthoaimoiyAdapter = new DienthoaiAdapter(getContext(), dienthoaiMoiArray);
            homeBinding.rvdienthoaimoi.setAdapter(dienthoaimoiyAdapter);
            homeBinding.rvdienthoaimoi.setLayoutManager(new GridLayoutManager(getContext(), 2));

        Response.Listener<String> thanhcong = new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Snackbar.make(getContext(),homeBinding.getRoot(),"Kết nối server thành công ",Snackbar.LENGTH_LONG).show();
                if (response.length() > 0) {
                    try {

                        JSONArray jsonArray = new JSONArray(response);
                        for (int i = 0; i < jsonArray.length(); i++) {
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

                            dienthoaiMoiArray.add(dienthoai);
                        }
                        dienthoaimoiyAdapter.notifyDataSetChanged();


                         dienthoaimoiyAdapter.updateOriginalData(dienthoaiMoiArray);


                    } catch (JSONException e) {
                        Snackbar.make(getContext(),homeBinding.getRoot(),"Lỗi Rồi Bạn  ",Snackbar.LENGTH_LONG).show();
                        Log.d("loi", e.getMessage());
                    }
                }
            }
        };
        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Snackbar.make(getContext(),homeBinding.getRoot(),"Lỗi Rồi Bạn  ",Snackbar.LENGTH_LONG).show();
            }
        };

        StringRequest stringRequest = new StringRequest(Request.Method.POST,
                SERVER.url_getDienthoai, thanhcong, thatbai) {

            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> thamso = new HashMap<>();
                thamso.put("dienthoaigi", "dienthoaimoi");
                thamso.put("mahang", "");
                return thamso;


            }

        };
        requestQueue.add(stringRequest);

    }


    private final BroadcastReceiver capNhatTimHomeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String masp = intent.getStringExtra("masp");
            boolean yeuThich = intent.getBooleanExtra("yeuThich", false);


            // cập nhật danh sách bán chạy
            for (DIENTHOAI sp : dienthoaiBanchayArray) {
                if (sp.maSp.equals(masp)) {
                    sp.yeuThich = yeuThich;
                }
            }

            // cập nhật danh sách mới
            for (DIENTHOAI sp : dienthoaiMoiArray) {
                if (sp.maSp.equals(masp)) {
                    sp.yeuThich = yeuThich;
                }
            }

            if (dienthoaibanchayAdapter != null)
                dienthoaibanchayAdapter.notifyDataSetChanged();

            if (dienthoaimoiyAdapter != null)
                dienthoaimoiyAdapter.notifyDataSetChanged();
        }

    };





    private void loadHangsx() {

        HangdienthoaiAdapter = new HangdienthoaiAdapter(getContext(), hangsxArr);
        homeBinding.rvhangdienthoai.setAdapter(HangdienthoaiAdapter);
        homeBinding.rvhangdienthoai.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        // nạp dữ liệu từ sever
        Response.Listener<JSONArray> thanhcong = new Response.Listener<JSONArray>() {
            @Override
            public void onResponse(JSONArray response) {
                Snackbar.make(getContext(),homeBinding.getRoot(),"Kết nối server thành công",Snackbar.LENGTH_LONG).show();
                if (response.length() > 0)
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject rowhang = response.getJSONObject(i);
                            HANGSX hangsx = new HANGSX();
                            hangsx.maHang = rowhang.getString("mahang");
                            hangsx.tenHang = rowhang.getString("tenhang");
                            hangsx.loGo = rowhang.getString("logo");
                            hangsxArr.add(hangsx);
                        } catch (JSONException e) {

                            Toast.makeText(getContext(), "lỗi json ", Toast.LENGTH_LONG).show();
                        }
                    }
                HangdienthoaiAdapter.notifyDataSetChanged();
            }
        };
        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Snackbar.make(getContext(),homeBinding.getRoot(),"Lỗi Rồi Bạn  ",Snackbar.LENGTH_LONG).show();
            }
        };

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(SERVER.url_gethangsx, thanhcong, thatbai);
        RequestQueue requestQueue = Volley.newRequestQueue(getContext());
        requestQueue.add(jsonArrayRequest);

    }



    @Override
    public void onDestroyView() {
        super.onDestroyView();
        LocalBroadcastManager.getInstance(requireContext())
                .unregisterReceiver(capNhatTimHomeReceiver);
    }


}







