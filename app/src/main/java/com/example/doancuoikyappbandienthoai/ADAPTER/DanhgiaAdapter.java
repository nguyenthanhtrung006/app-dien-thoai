package com.example.doancuoikyappbandienthoai.ADAPTER;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doancuoikyappbandienthoai.MODEL.DANHGIA;
import com.example.doancuoikyappbandienthoai.R;

import java.util.ArrayList;

public class DanhgiaAdapter extends RecyclerView.Adapter<DanhgiaViewHolder> {
    Context context;
    ArrayList<DANHGIA> danhGiaArray;

    public DanhgiaAdapter(Context context, ArrayList<DANHGIA> danhGiaArray) {
        this.context = context;
        this.danhGiaArray = danhGiaArray;
    }

    @NonNull
    @Override

    public DanhgiaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_danhgia, parent, false);
        return new DanhgiaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DanhgiaViewHolder holder, int position) {
        DANHGIA dg = danhGiaArray.get(position);

        holder.tvEmail.setText(dg.email);
        holder.tvBinhLuan.setText(dg.binhluan);
        holder.tvNgay.setText(dg.ngaydg);
        holder.ratingBar.setRating(dg.sao);
    }

    @Override
    public int getItemCount() {
        return danhGiaArray.size();
    }
}

class DanhgiaViewHolder extends RecyclerView.ViewHolder {
    TextView tvEmail, tvBinhLuan, tvNgay;
    RatingBar ratingBar;

    public DanhgiaViewHolder(@NonNull View itemView) {
        super(itemView);
        tvEmail = itemView.findViewById(R.id.tvEmailDG);
        tvBinhLuan = itemView.findViewById(R.id.tvBinhLuanDG);
        tvNgay = itemView.findViewById(R.id.tvNgayDG);
        ratingBar = itemView.findViewById(R.id.ratingBarDG);
    }
}
