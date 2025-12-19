package com.example.doancuoikyappbandienthoai;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.doancuoikyappbandienthoai.ADAPTER.DienthoaiAdapter;
import com.example.doancuoikyappbandienthoai.MODEL.DIENTHOAI;
import com.example.doancuoikyappbandienthoai.databinding.ActivityDienthoaitheohangBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class DienthoaitheohangActivity extends AppCompatActivity {
    ArrayList<DIENTHOAI> dienthoaiArrayList = new ArrayList<>();
    DienthoaiAdapter dienthoaiAdapter;
    ActivityDienthoaitheohangBinding dienthoaitheohangBinding;

    Button btnback1;





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        dienthoaitheohangBinding = ActivityDienthoaitheohangBinding.inflate(getLayoutInflater());
        setContentView(dienthoaitheohangBinding.getRoot());
        Intent intent = getIntent();
        String mahang = intent.getStringExtra("MAHANGDIENTHOAI");

        dienthoaitheohangBinding.buttomback1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });


        loaddienthoaitheohang(mahang);


    }



    private void loaddienthoaitheohang(String mahang) {

        dienthoaiAdapter = new DienthoaiAdapter(this,dienthoaiArrayList);
        dienthoaitheohangBinding.rvdienthoaitheohang.setAdapter(dienthoaiAdapter);
        dienthoaitheohangBinding.rvdienthoaitheohang.setLayoutManager(new GridLayoutManager(this,2));
        Response.Listener<String> thanhcong = new Response.Listener<String>() {

            @Override
            public void onResponse(String response) {
                if(response.length() > 0 ){
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        for (int i = 0; i < jsonArray.length(); i++)
                        {
                            DIENTHOAI dienthoai = new DIENTHOAI();
                            JSONObject rowdienthoai = jsonArray.getJSONObject(i);

                            dienthoai.maSp = rowdienthoai.getString("masp");
                            dienthoai.tenSp = rowdienthoai.getString("tensp");
                            dienthoai.gia = rowdienthoai.getInt("gia");
                            dienthoai.mota = rowdienthoai.getString("mota");
                            dienthoai.hinhanh = rowdienthoai.getString("hinhanh");
                            dienthoai.mahang = rowdienthoai.getString("mahang");
                            dienthoai.ngaycapnhat = rowdienthoai.getString("ngaycapnhat");
                            dienthoai.soluongban = rowdienthoai.getInt("soluongban");
                            dienthoai.Hinhchitiet = rowdienthoai.getString("Hinhchitiet");

                            dienthoaiArrayList.add(dienthoai);
                        }
                        dienthoaiAdapter.notifyDataSetChanged();

                    } catch (JSONException e) {
                        Toast.makeText(getApplicationContext(), "khong dduoc phep joson" + e.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e("LAYSACHMOI", e.getMessage());
                    }
                }

                Toast.makeText(DienthoaitheohangActivity.this, "thành công nha " , Toast.LENGTH_SHORT).show();
            }

        };

        Response.ErrorListener thatbai = new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(DienthoaitheohangActivity.this, "that bai nha" + error.toString(), Toast.LENGTH_SHORT).show();
            }
        };
        StringRequest stringRequest = new StringRequest(Request.Method.POST,SERVER.url_getDienthoai, thanhcong,thatbai){
            @Nullable
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("dienthoaigi", "");
                params.put("mahang", mahang);

                return params;
            }
        };


        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest) ;
    }






}