package com.example.doancuoikyappbandienthoai.ADAPTER;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doancuoikyappbandienthoai.MODEL.THONGBAO;
import com.example.doancuoikyappbandienthoai.R;

import java.util.ArrayList;
import java.util.List;

public class ThongBaoAdapter extends RecyclerView.Adapter<ThongbaoviewHolder> {

    Context context;
    ArrayList<THONGBAO> arlthongbao;

    public ThongBaoAdapter(Context context, ArrayList<THONGBAO> arlthongbao) {
        this.context = context;
        this.arlthongbao = arlthongbao;
    }


    @NonNull
    @Override
    public ThongbaoviewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_thongbao, parent, false);
        return new ThongbaoviewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ThongbaoviewHolder holder, int position) {
        THONGBAO tb = arlthongbao.get(position);
        holder.txtTieuDe.setText(tb.tieude);
        holder.txtNoiDung.setText(tb.noidung);
        holder.txtThoiGian.setText(tb.thoigian);
    }

    @Override
    public int getItemCount() {
        return arlthongbao.size();
    }
}


    class ThongbaoviewHolder extends RecyclerView.ViewHolder {
        TextView txtTieuDe, txtNoiDung, txtThoiGian;

        ThongbaoviewHolder(@NonNull View itemView) {
            super(itemView);
            txtTieuDe = itemView.findViewById(R.id.txtTieuDe);
            txtNoiDung = itemView.findViewById(R.id.txtNoiDung);
            txtThoiGian = itemView.findViewById(R.id.txtThoiGian);
        }

}
