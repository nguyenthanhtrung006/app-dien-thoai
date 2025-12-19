package com.example.doancuoikyappbandienthoai.ADAPTER;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doancuoikyappbandienthoai.DienthoaitheohangActivity;
import com.example.doancuoikyappbandienthoai.MODEL.HANGSX;
import com.example.doancuoikyappbandienthoai.R;
import com.example.doancuoikyappbandienthoai.SERVER;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class HangdienthoaiAdapter extends RecyclerView.Adapter<HangdienthoaiViewHolder> {

    Context context;
    ArrayList<HANGSX> hangArray;

public HangdienthoaiAdapter(Context context, ArrayList<HANGSX> cdArray) {
    this.context = context;
    this.hangArray = cdArray;
}

    @NonNull
    @Override
    public HangdienthoaiViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_hangdienthoai,null);
        return new HangdienthoaiViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HangdienthoaiViewHolder holder, int position) {
        HANGSX hangsx = hangArray.get(position);
        holder.tvTenhang.setText(hangsx.tenHang);
        Picasso.get().load(SERVER.server_img + hangsx.loGo).placeholder(R.drawable.no_image).into(holder.imgHinhhang);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, DienthoaitheohangActivity.class);
                intent.putExtra("MAHANGDIENTHOAI", hangsx.maHang);
                context.startActivity(intent);
            }
        });



    }

    @Override
    public int getItemCount() {
        return hangArray.size();
    }
}

    class HangdienthoaiViewHolder extends RecyclerView.ViewHolder {
        ImageView imgHinhhang;
        TextView tvTenhang;

        public HangdienthoaiViewHolder(@NonNull View itemView) {
            super(itemView);
            imgHinhhang = itemView.findViewById(R.id.imgHinhhang);
            tvTenhang = itemView.findViewById(R.id.tvTenhang);


        }

        }

