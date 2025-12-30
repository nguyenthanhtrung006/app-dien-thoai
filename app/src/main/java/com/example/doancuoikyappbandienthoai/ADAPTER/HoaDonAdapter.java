package com.example.doancuoikyappbandienthoai.ADAPTER;

// import static java.net.Authenticator.RequestorType.SERVER;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.example.doancuoikyappbandienthoai.SERVER;


import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.doancuoikyappbandienthoai.MODEL.HOADON;
import com.example.doancuoikyappbandienthoai.R;

import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class HoaDonAdapter extends RecyclerView.Adapter<HoaDonAdapter.ViewHolder> {

    Context context;
    ArrayList<HOADON> list;





    public HoaDonAdapter(Context context, ArrayList<HOADON> list) {
        this.context = context;
        this.list = list;
    }




    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_hoadon, parent, false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int i) {
        HOADON hd = list.get(i);

        h.tvMaHD.setText("Mã đơn: " + hd.mahd);
        h.tvNgay.setText("Ngày: " + hd.ngayhd);
        h.tvTongTien.setText("Tổng tiền: " + NumberFormat.getNumberInstance().format(hd.tongtien) + " đ");

        h.tvTrangThai.setText("Chờ xác nhận");
        h.tvTrangThai.setTextColor(Color.parseColor("#FF9800"));

        h.btnHuyDon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pos = h.getAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return;

                final int mahd = list.get(pos).mahd;

                new AlertDialog.Builder(context)
                        .setTitle("Xác nhận")
                        .setMessage("Bạn có chắc muốn hủy hóa đơn này không?")
                        .setPositiveButton("Hủy đơn", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                xoaHoaDonServer(mahd, pos);
                            }
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }
        });

    }

//    private void xoaHoaDonServer(int mahd, int position) {
//        String url = SERVER.url_deleteHoaDon;
//
//        StringRequest request = new StringRequest(Request.Method.POST, url,
//                response -> {
//                    Log.d("HuyDonLog", "Response raw: " + response);
//                    try {
//                        JSONObject obj = new JSONObject(response);
//                        if (obj.getBoolean("success")) {
//                            list.remove(position);
//                            notifyItemRemoved(position);
//                            Toast.makeText(context, obj.getString("message"), Toast.LENGTH_SHORT).show();
//                        } else {
//                            Toast.makeText(context, "Xóa thất bại: " + obj.getString("message"), Toast.LENGTH_SHORT).show();
//                        }
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                        Toast.makeText(context, "Lỗi dữ liệu trả về", Toast.LENGTH_SHORT).show();
//                    }
//                },
//                error -> Toast.makeText(context, "Lỗi kết nối server", Toast.LENGTH_SHORT).show()
//        ) {
//            @Override
//            protected Map<String, String> getParams() {
//                Map<String, String> params = new HashMap<>();
//                params.put("mahd", String.valueOf(mahd));
//                return params;
//            }
//        };
//
//        Volley.newRequestQueue(context).add(request);
//    }

    private void xoaHoaDonServer(final int mahd, final int position) {
        String url = SERVER.url_deleteHoaDon;

        StringRequest request = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject obj = new JSONObject(response);
                            if (obj.getBoolean("success")) {
                                list.remove(position);
                                notifyItemRemoved(position);
                                Toast.makeText(context, obj.getString("message"), Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(context, "Xóa thất bại: " + obj.getString("message"), Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(context, "Lỗi dữ liệu trả về", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(context, "Lỗi kết nối server", Toast.LENGTH_SHORT).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("mahd", String.valueOf(mahd));
                return params;
            }
        };

        Volley.newRequestQueue(context).add(request);
    }




    @Override
    public int getItemCount() {
        return list.size();
    }



    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMaHD, tvNgay, tvTongTien, tvTrangThai;
        Button btnHuyDon;


        public ViewHolder(@NonNull View v) {
            super(v);
            tvMaHD = v.findViewById(R.id.tvMaHD);
            tvNgay = v.findViewById(R.id.tvNgay);
            tvTongTien = v.findViewById(R.id.tvTongTien);
            tvTrangThai = v.findViewById(R.id.tvTrangThai);
            btnHuyDon = v.findViewById(R.id.btnHuyDon);

        }
    }
}
