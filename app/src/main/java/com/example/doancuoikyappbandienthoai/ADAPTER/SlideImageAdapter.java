package com.example.doancuoikyappbandienthoai.ADAPTER;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.doancuoikyappbandienthoai.MODEL.HINH;
import com.example.doancuoikyappbandienthoai.R;
import com.example.doancuoikyappbandienthoai.SERVER;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class SlideImageAdapter extends RecyclerView.Adapter<IMAGE_VIEWHOLDER> {
    Context context;
    ArrayList<HINH> arrhinhslide;

    public SlideImageAdapter(Context context, ArrayList<HINH> arrhinhslide) {
        this.context = context;
        this.arrhinhslide = arrhinhslide;
    }

    @NonNull
    @Override
    public IMAGE_VIEWHOLDER onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new IMAGE_VIEWHOLDER(LayoutInflater.from(context).inflate(R.layout.item_image,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull IMAGE_VIEWHOLDER holder, int position) {

        HINH hinh = arrhinhslide.get(position);
        Picasso.get().load(SERVER.server_img + hinh.hinhslide).into(holder.imageHinhSlide);

    }

    @Override
    public int getItemCount() {
        return arrhinhslide.size();
    }
}


class IMAGE_VIEWHOLDER extends RecyclerView.ViewHolder{
    ImageView imageHinhSlide;


    public IMAGE_VIEWHOLDER(@NonNull View itemView) {
        super(itemView);
        imageHinhSlide = itemView.findViewById(R.id.imgHinhSlide);

    }
}