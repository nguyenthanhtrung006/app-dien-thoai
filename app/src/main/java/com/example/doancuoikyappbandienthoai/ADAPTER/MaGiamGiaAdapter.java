package com.example.doancuoikyappbandienthoai.ADAPTER;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doancuoikyappbandienthoai.MODEL.MaGiamGia;
import com.example.doancuoikyappbandienthoai.R;

import java.util.ArrayList;

public class MaGiamGiaAdapter extends  RecyclerView.Adapter<MaGiamGiaAdapter.ViewHolder>{
    Context context;
    ArrayList<MaGiamGia> danhSachMa;
    NhanMaClickListener listener;

    public interface NhanMaClickListener {
        void onNhan(MaGiamGia mg);
    }

    public MaGiamGiaAdapter (Context context, ArrayList<MaGiamGia> danhSachMa, NhanMaClickListener listener) {
        this.context = context;
        this.danhSachMa = danhSachMa;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_ma_giam_gia, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MaGiamGia mg = danhSachMa.get(position);

        holder.txtMa.setText(mg.ma);
        holder.btnNhan.setEnabled(!mg.daNhan);
        holder.btnNhan.setText(mg.daNhan ? "Đã nhận" : "Nhận");

        holder.btnNhan.setOnClickListener(v -> {
            mg.daNhan = true;
            notifyItemChanged(position);
            listener.onNhan(mg);

            Toast.makeText(context, "Đã nhận mã: " + mg.ma, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return danhSachMa.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtMa;
        Button btnNhan;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtMa = itemView.findViewById(R.id.txtMaGiamGia);
            btnNhan = itemView.findViewById(R.id.btnNhan);
        }
    }
}
