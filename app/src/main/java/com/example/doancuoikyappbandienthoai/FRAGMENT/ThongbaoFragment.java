package com.example.doancuoikyappbandienthoai.FRAGMENT;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.doancuoikyappbandienthoai.ADAPTER.ThongBaoAdapter;
import com.example.doancuoikyappbandienthoai.MODEL.THONGBAO;
import com.example.doancuoikyappbandienthoai.MainActivity;
import com.example.doancuoikyappbandienthoai.databinding.ThongbaoFragmentLayoutBinding;

import java.util.ArrayList;

public class ThongbaoFragment extends Fragment {

    ThongbaoFragmentLayoutBinding binding;
    ArrayList<THONGBAO> thongBaoList;
    ThongBaoAdapter thongBaoAdapteradapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = ThongbaoFragmentLayoutBinding.inflate(inflater, container, false);
        thongBaoList = new ArrayList<>();
        thongBaoAdapteradapter = new ThongBaoAdapter(getContext(), thongBaoList);

        binding.recyclerThongBao.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerThongBao.setAdapter(thongBaoAdapteradapter);

        loadThongBao();



        binding.btnXoaTatCa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                xoaTatCaThongBao();
            }
        });

        return binding.getRoot();
    }

    private void loadThongBao() {
        thongBaoList.clear();

        // Lấy dữ liệu từ SharedPreferences
        SharedPreferences prefs = requireActivity().getSharedPreferences("ThongBaoPrefs", Context.MODE_PRIVATE);
         String jsonStr = prefs.getString("listThongBao", null);
       // String jsonStr = prefs.getString("listThongBao", "[]");

        try {
            ArrayList<THONGBAO> tempList = new ArrayList<>();
            org.json.JSONArray arr = new org.json.JSONArray(jsonStr);
            for (int i = arr.length() - 1; i >= 0; i--) {
                org.json.JSONObject tb = arr.getJSONObject(i);
                THONGBAO thongBao = new THONGBAO(
                        tb.getString("tieude"),
                        tb.getString("noidung"),
                        tb.getString("thoigian")
                );
                tempList.add(thongBao);
            }
            thongBaoList.addAll(tempList);
            thongBaoAdapteradapter.notifyDataSetChanged();

        } catch (Exception e) {
            e.printStackTrace();
        }

        // gọi MainActivity để cập nhật badge
        if (getActivity() instanceof MainActivity) {
            MainActivity main = (MainActivity) getActivity();
            main.capNhatBadgeThongBao(thongBaoList.size()); // thongBaoList là danh sách hiện tại
        }




    }

    private void xoaTatCaThongBao() {

        SharedPreferences prefs = requireActivity().getSharedPreferences("ThongBaoPrefs", Context.MODE_PRIVATE);
        prefs.edit().remove("listThongBao").apply();

//
//        thongBaoList.clear();
//        thongBaoAdapteradapter.notifyDataSetChanged();
        // xóa tất cả
        thongBaoList.clear();
        thongBaoAdapteradapter.notifyDataSetChanged();

// cập nhật badge
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).capNhatBadgeThongBao(0);
        }

//        if (getActivity() instanceof MainActivity) {
//            ((MainActivity) getActivity()).capNhatBadgeThongBao(thongBaoList.size());
//        }



        Toast.makeText(getContext(), "Đã xóa tất cả thông báo", Toast.LENGTH_SHORT).show();
    }


}

