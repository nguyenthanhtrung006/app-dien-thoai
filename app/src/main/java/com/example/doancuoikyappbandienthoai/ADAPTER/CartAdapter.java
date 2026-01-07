package com.example.doancuoikyappbandienthoai.ADAPTER;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.doancuoikyappbandienthoai.MODEL.CHITIETGIOHANG;
import com.example.doancuoikyappbandienthoai.MainActivity;
import com.example.doancuoikyappbandienthoai.R;
import com.example.doancuoikyappbandienthoai.SERVER;
import com.example.doancuoikyappbandienthoai.databinding.ItemGiohangBinding;
import com.google.android.material.snackbar.Snackbar;
import com.squareup.picasso.Picasso;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CartAdapter extends RecyclerView.Adapter<ViewHolder> {

    Context context;
    ArrayList<CHITIETGIOHANG> arrlistchitietgiohang;
    OnCartChangeListener listener;

    public interface OnCartChangeListener {
        void onCartChanged();
    }

    public CartAdapter(Context context, ArrayList<CHITIETGIOHANG> arrlistchitietgiohang, OnCartChangeListener listener) {
        this.context = context;
        this.arrlistchitietgiohang = arrlistchitietgiohang;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGiohangBinding binding = ItemGiohangBinding.inflate(LayoutInflater.from(context), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        CHITIETGIOHANG item = arrlistchitietgiohang.get(position);

        holder.binding.tvTenSanPhamGioHang.setText(item.tensp);
        //holder.binding.tvGiaSanPhamGioHang.setText(NumberFormat.getNumberInstance().format(item.gia) + " đ");
        holder.binding.tvGiaSanPhamGioHang.setText(
                NumberFormat.getNumberInstance().format(item.gia) + " đ"
        );


        holder.binding.tvSoLuong.setText(String.valueOf(item.soluong));

       // holder.binding.tvDungLuong.setText(item.dungluong);

        if (item.dungluong != null && !item.dungluong.isEmpty()) {
            holder.binding.tvDungLuong.setText(item.dungluong);
        } else {
            holder.binding.tvDungLuong.setVisibility(View.GONE);
        }


        Picasso.get()
                .load(SERVER.server_img + item.hinhanh)
                .placeholder(R.drawable.no_image)
                .into(holder.binding.imgSanPhamGioHang);

        if (item.soluong > 1) {
            holder.binding.btnGiamSoLuong.setEnabled(true);
        } else {
            holder.binding.btnGiamSoLuong.setEnabled(false);
        }


        holder.binding.btnXoaSanPham.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                xoaSanPham(item.masp, position, v);
            }

        });


        holder.binding.btnTangSoLuong.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                item.soluong++;
                holder.binding.tvSoLuong.setText(String.valueOf(item.soluong));
                capNhatSoLuong(item.masp, item.soluong,item.dungluong);


                SERVER.itemTotal++; // tăng tổng số lượng giỏ hàng
                ((MainActivity) context).capNhatBadge();

                holder.binding.btnGiamSoLuong.setEnabled(true);
                if (listener != null) listener.onCartChanged();
            }
        });


        holder.binding.btnGiamSoLuong.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (item.soluong > 1) {
                    item.soluong--;
                    holder.binding.tvSoLuong.setText(String.valueOf(item.soluong));
                    capNhatSoLuong(item.masp, item.soluong,item.dungluong);

                    SERVER.itemTotal--; // giảm tổng số lượng giỏ hàng
                    if (SERVER.itemTotal < 0) SERVER.itemTotal = 0;
                    ((MainActivity) context).capNhatBadge();

                    holder.binding.btnGiamSoLuong.setEnabled(item.soluong > 1);
                    if (listener != null) listener.onCartChanged();
                } else {
                    Snackbar.make(holder.binding.getRoot(), "Số lượng tối thiểu là 1", Snackbar.LENGTH_SHORT).show();
                }

            }
        });

//        holder.binding.checkboxchonsp.setChecked(item.isSelected);
//       // holder.binding.checkboxchonsp.setOnClickListener((buttonVi));
//
//        holder.binding.checkboxchonsp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
//            @Override
//            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
//                item.isSelected = isChecked;
//                if (listener != null) listener.onCartChanged(); // cập nhật tổng tiền
//            }
//        });


        holder.binding.checkboxchonsp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                item.isSelected = isChecked;
                if (listener != null) listener.onCartChanged(); // để cập nhật tổng tiền nếu muốn
            }
        });




    }

    @Override
    public int getItemCount() {
        return arrlistchitietgiohang.size();
    }

    private void capNhatSoLuong(int masp, int soluong,String dungluong) {

        Response.Listener<String> thanhcong = new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                Toast.makeText(context, "Cập nhật số lượng thành công", Toast.LENGTH_SHORT).show();
            }
        };


        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(context, "Lỗi cập nhật số lượng", Toast.LENGTH_SHORT).show();
            }
        };


        StringRequest request = new StringRequest(Request.Method.POST, SERVER.url_capnhatslsanpham,
                thanhcong, thatbai) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("masp", String.valueOf(masp));
                params.put("email", SERVER.user.email);
                params.put("soluong", String.valueOf(soluong));
                params.put("dungluong", dungluong);
                return params;
            }
        };


        RequestQueue queue = Volley.newRequestQueue(context);
        queue.add(request);
    }



    private void xoaSanPham(int masp, int position, @NonNull View v) {
        CHITIETGIOHANG item = arrlistchitietgiohang.get(position); // lấy item từ position
        Response.Listener<String> thanhcong = new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                arrlistchitietgiohang.remove(position);
                notifyItemRemoved(position);
                Toast.makeText(context, "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show();


//                // --- CẬP NHẬT ITEM TOTAL VÀ BADGE ---
//                SERVER.itemTotal--;
//                if (SERVER.itemTotal < 0) SERVER.itemTotal = 0;
//                ((MainActivity) context).capNhatBadge();


                // --- Trừ đúng số lượng sản phẩm khỏi tổng ---
                SERVER.itemTotal -= item.soluong;
                if (SERVER.itemTotal < 0) SERVER.itemTotal = 0;
                ((MainActivity) context).capNhatBadge();


                if (listener != null) {
                    listener.onCartChanged();
                }
            }
        };


        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(context, "Lỗi xóa sản phẩm", Toast.LENGTH_SHORT).show();
            }
        };


        StringRequest request = new StringRequest(Request.Method.POST, SERVER.url_xoaGiohang,
                thanhcong, thatbai) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("masp", String.valueOf(masp));
                params.put("email", SERVER.user.email);
                params.put("dungluong", item.dungluong);
                return params;
            }
        };


        RequestQueue queue = Volley.newRequestQueue(context);
        queue.add(request);
    }

}





    class ViewHolder extends RecyclerView.ViewHolder {
        ItemGiohangBinding binding;

        public ViewHolder(@NonNull ItemGiohangBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

