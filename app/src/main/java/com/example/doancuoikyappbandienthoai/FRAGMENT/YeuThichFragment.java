package com.example.doancuoikyappbandienthoai.FRAGMENT;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.GridLayoutManager;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.doancuoikyappbandienthoai.ADAPTER.DienthoaiAdapter;
import com.example.doancuoikyappbandienthoai.MODEL.DIENTHOAI;
import com.example.doancuoikyappbandienthoai.SERVER;
import com.example.doancuoikyappbandienthoai.databinding.YeuthichFragmentLayoutBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class YeuThichFragment extends Fragment {

    YeuthichFragmentLayoutBinding binding;
    ArrayList<DIENTHOAI> dsYeuThich = new ArrayList<>();
    DienthoaiAdapter adapter;
    RequestQueue requestQueue;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = YeuthichFragmentLayoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        requestQueue = Volley.newRequestQueue(getContext());
        adapter = new DienthoaiAdapter(getContext(), dsYeuThich);
        binding.rvYeuThich.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.rvYeuThich.setAdapter(adapter);

        loadYeuThich();
//
//        // Nhận tín hiệu khi có cập nhật yêu thích
//        LocalBroadcastManager.getInstance(getContext()).registerReceiver(updateReceiver,
//                new IntentFilter("capnhat_yeuthich"));
//
        LocalBroadcastManager.getInstance(getContext())
                .registerReceiver(reloadReceiver,
                        new IntentFilter("reload_yeuthich"));


    }


    private void loadYeuThich() {
        dsYeuThich.clear();
        StringRequest request = new StringRequest(Request.Method.POST, SERVER.url_getYeuThich,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        boolean success = jsonObject.getBoolean("success");
                        if (success) {
                            JSONArray dataArray = jsonObject.getJSONArray("data");
                            for (int i = 0; i < dataArray.length(); i++) {
                                JSONObject obj = dataArray.getJSONObject(i);
                                DIENTHOAI dt = new DIENTHOAI();
                                dt.maSp = obj.getString("masp");
                                dt.tenSp = obj.getString("tensp");
                                dt.gia = obj.getInt("gia");
                                dt.mota = obj.getString("mota");
                                dt.hinhanh = obj.getString("hinhanh");
                                dt.mahang = obj.getString("mahang");
                                dt.ngaycapnhat = obj.getString("ngaycapnhat");
                                dt.soluongban = obj.getInt("soluongban");
                                dt.yeuThich = true;
                                dsYeuThich.add(dt);
                            }
                            adapter.notifyDataSetChanged();

                            // ✅ GỬI SỐ LƯỢNG LÊN ICON
                            Intent intent = new Intent("capnhat_yeuthich");
                            intent.putExtra("action", "set");
                            intent.putExtra("count", dsYeuThich.size());
                            LocalBroadcastManager.getInstance(getContext()).sendBroadcast(intent);


                        } else {
                            Toast.makeText(getContext(), jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(getContext(), "Lỗi parse JSON", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(getContext(), "Lỗi kết nối server", Toast.LENGTH_SHORT).show()
        ) {
            @Nullable
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> map = new HashMap<>();
                map.put("email", SERVER.user.email);
                return map;
            }
        };

        requestQueue.add(request);
    }

//    private final BroadcastReceiver updateReceiver = new BroadcastReceiver() {
//        @Override
//        public void onReceive(Context context, Intent intent) {
//
//            loadYeuThich();
//        }
//    };
private final BroadcastReceiver reloadReceiver = new BroadcastReceiver() {
    @Override
    public void onReceive(Context context, Intent intent) {
        loadYeuThich(); // load lại danh sách yêu thích
    }
};

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        LocalBroadcastManager.getInstance(getContext())
                .unregisterReceiver(reloadReceiver);
    }






//    @Override
//    public void onDestroyView() {
//        super.onDestroyView();
//        LocalBroadcastManager.getInstance(getContext()).unregisterReceiver(updateReceiver);
//    }
}
