package com.example.doancuoikyappbandienthoai.ADAPTER;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.doancuoikyappbandienthoai.ChitietDienthoaiActivity;
import com.example.doancuoikyappbandienthoai.MODEL.DIENTHOAI;
import com.example.doancuoikyappbandienthoai.MainActivity;
import com.example.doancuoikyappbandienthoai.R;
import com.example.doancuoikyappbandienthoai.SERVER;
import com.google.android.material.snackbar.Snackbar;
import com.squareup.picasso.Picasso;

import java.nio.file.DirectoryStream;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class DienthoaiAdapter extends RecyclerView.Adapter<DienthoaiViewHolder> implements Filterable {


    Context context;
    ArrayList<DIENTHOAI> dienthoaiArray;
    ArrayList<DIENTHOAI> dienthoaiArray_goc;
    RequestQueue requestQueue;


    public DienthoaiAdapter(Context context, ArrayList<DIENTHOAI> dienthoaiArray) {
        this.context = context;
        this.dienthoaiArray = dienthoaiArray;
        this.dienthoaiArray_goc = new ArrayList<>(dienthoaiArray);
        requestQueue = Volley.newRequestQueue(context);


    }

    @NonNull
    @Override
    public DienthoaiViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = View.inflate(context, R.layout.item_dienthoai, null);
        return new DienthoaiViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DienthoaiViewHolder holder, int position) {
        DIENTHOAI sp = dienthoaiArray.get(position);

        holder.tvtenDienthoai.setText(sp.tenSp.length() > 20 ? sp.tenSp.substring(0, 20) + "..." : sp.tenSp);
        holder.tvGia.setText(NumberFormat.getNumberInstance().format(sp.gia) + " đ");

        Picasso.get().load(SERVER.server_img + sp.hinhanh)
                .placeholder(R.drawable.no_image)
                .into(holder.imgDienthoai);




        holder.imgYeuThich.setImageResource(sp.yeuThich ? R.drawable.iconytmau : R.drawable.iconytkomau);

        holder.imgYeuThich.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                if (sp.yeuThich) {
//                    XoaYeuThich(sp);
//                } else {
//                    ThemYeuThich(sp);
//                }
//                sp.yeuThich = !sp.yeuThich;
//                holder.imgYeuThich.setImageResource(sp.yeuThich ? R.drawable.iconytmau : R.drawable.iconytkomau);
//
//
//                notifyItemChanged(holder.getAdapterPosition());

//                Intent intent = new Intent("capnhat_yeuthich");
//                LocalBroadcastManager.getInstance(context).sendBroadcast(intent);
                sp.yeuThich = !sp.yeuThich;

                // 1️⃣ LƯU VÀO MÁY
                SharedPreferences pref = context.getSharedPreferences("YEUTHICH", Context.MODE_PRIVATE);
                pref.edit()
                        .putBoolean("yt_" + sp.maSp, sp.yeuThich)
                        .apply();

                // 2️⃣ ĐỔI ICON
                holder.imgYeuThich.setImageResource(
                        sp.yeuThich ? R.drawable.iconytmau : R.drawable.iconytkomau
                );

                // 3️⃣ GỌI API nếu muốn
                if (sp.yeuThich) {
                    ThemYeuThich(sp);
                } else {
                    XoaYeuThich(sp);
                }

                // 4️⃣ reload item
              //  notifyItemChanged(holder.getAdapterPosition());


            }
        });


        holder.itemView.startAnimation(AnimationUtils.loadAnimation(context, R.anim.fade_in));


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, ChitietDienthoaiActivity.class);
                intent.putExtra("DIENTHOAI", sp);

                context.startActivity(intent);

            }
        });
    }


    @Override
    public int getItemCount() {
        return dienthoaiArray.size();

    }


    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence charSequence) {
                String chuoitim = charSequence.toString();
                ArrayList<DIENTHOAI> mangtam = new ArrayList<>();
                if (chuoitim.isEmpty() || chuoitim.length() == 0)
                    mangtam = dienthoaiArray_goc;
                else {
                    for (DIENTHOAI dienthoai : dienthoaiArray_goc) {
                        if (dienthoai.tenSp.toLowerCase().startsWith(chuoitim.toLowerCase()))
                            mangtam.add(dienthoai);
                    }
                }
                FilterResults filterResults = new FilterResults();
                filterResults.values = mangtam;
                return filterResults;
            }

            @Override
            protected void publishResults(CharSequence charSequence, FilterResults filterResults) {
                dienthoaiArray.clear();
                dienthoaiArray.addAll((ArrayList) filterResults.values);
                notifyDataSetChanged();
            }
        };

    }

    public void updateOriginalData(ArrayList<DIENTHOAI> dulieumoi) {
        this.dienthoaiArray_goc = new ArrayList<>(dulieumoi);
    }

    private void ThemYeuThich(DIENTHOAI sp) {

//        Intent intent = new Intent("capnhat_yeuthich");
//        intent.putExtra("action", "add");
//        LocalBroadcastManager.getInstance(context).sendBroadcast(intent);


        Response.Listener<String> thanhcong = new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                    Toast.makeText(context,"Đã thêm vào yêu thích",Toast.LENGTH_SHORT).show();



                Intent intent = new Intent("capnhat_yeuthich");
                intent.putExtra("action", "add");
                LocalBroadcastManager.getInstance(context).sendBroadcast(intent);

                // reload danh sách
                Intent reloadIntent = new Intent("reload_yeuthich");
                LocalBroadcastManager.getInstance(context).sendBroadcast(reloadIntent);


            }
        };

        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Toast.makeText(context,"Lỗi thêm yêu thích",Toast.LENGTH_SHORT).show();
            }
        };

        StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_addYeuThich,
                thanhcong, thatbai) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> thamso = new HashMap<>();
                thamso.put("email", SERVER.user.email);
                thamso.put("masp", sp.maSp);
                thamso.put("tensp", sp.tenSp);
                thamso.put("gia", sp.gia + "");
                thamso.put("hinhanh", sp.hinhanh);
                return thamso;
            }
        };
        requestQueue.add(stringRequest);


       // Intent intent = new Intent("reload_yeuthich");
       // LocalBroadcastManager.getInstance(context).sendBroadcast(intent);

    }




    private void XoaYeuThich(DIENTHOAI sp) {
//        Intent intent = new Intent("capnhat_yeuthich");
//        intent.putExtra("action", "remove");
//        LocalBroadcastManager.getInstance(context).sendBroadcast(intent);


        Response.Listener<String> thanhcong = new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Toast.makeText(context, "Đã xóa khỏi yêu thích", Toast.LENGTH_SHORT).show();


                Intent intent = new Intent("capnhat_yeuthich");
                intent.putExtra("action", "remove");
                LocalBroadcastManager.getInstance(context).sendBroadcast(intent);



//                Intent reloadIntent = new Intent("reload_yeuthich");
//                LocalBroadcastManager.getInstance(context).sendBroadcast(reloadIntent);

                // 1️⃣ Reload danh sách YeuThich
                Intent reloadIntent = new Intent("reload_yeuthich");
                LocalBroadcastManager.getInstance(context).sendBroadcast(reloadIntent);

// 2️⃣ Báo Home đổi trạng thái tim
                Intent homeIntent = new Intent("capnhat_tim_home");
                homeIntent.putExtra("masp", sp.maSp);
                homeIntent.putExtra("yeuThich", false);
                LocalBroadcastManager.getInstance(context).sendBroadcast(homeIntent);


            }
        };


        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(context, "Lỗi xóa yêu thích", Toast.LENGTH_SHORT).show();
            }
        };


        StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_deleteYeuThich,
                thanhcong, thatbai) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> thamso = new HashMap<>();
                thamso.put("email", SERVER.user.email);
                thamso.put("masp", sp.maSp);
                return thamso;
            }
        };


        requestQueue.add(stringRequest);



    }

}
class DienthoaiViewHolder extends RecyclerView.ViewHolder {
        ImageView imgDienthoai, imgYeuThich;
        TextView tvtenDienthoai, tvGia;

        public DienthoaiViewHolder(@NonNull View itemView) {
            super(itemView);
            imgDienthoai = itemView.findViewById(R.id.imgDienthoai);
            tvtenDienthoai = itemView.findViewById(R.id.tvtenDienthoai);
            tvGia = itemView.findViewById(R.id.tvGia);
            imgYeuThich = itemView.findViewById(R.id.imgiconyeuthich);

        }
    }

