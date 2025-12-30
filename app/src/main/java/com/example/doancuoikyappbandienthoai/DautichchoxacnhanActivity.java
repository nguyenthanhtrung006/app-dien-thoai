package com.example.doancuoikyappbandienthoai;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class DautichchoxacnhanActivity extends AppCompatActivity {
    Button btnBack;
    Button btnquayvotrangchoxn;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dautichchoxacnhan);

        // Khởi tạo nút
        btnBack = findViewById(R.id.btnBack);
        btnquayvotrangchoxn = findViewById(R.id.btnquayvotrangchoxn);


        // Bắt sự kiện nhấn nút
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Quay lại MainActivity
                Intent intent = new Intent(DautichchoxacnhanActivity.this,  MainActivity.class);
                startActivity(intent);
                finish();
            }
        });

        btnquayvotrangchoxn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Quay lại MainActivity
                Intent intent = new Intent(DautichchoxacnhanActivity.this,  ChoXacNhanActivity.class);
                startActivity(intent);
                finish();

            }
        });


    }
}

