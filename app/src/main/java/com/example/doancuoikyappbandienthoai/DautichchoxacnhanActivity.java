package com.example.doancuoikyappbandienthoai;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class DautichchoxacnhanActivity extends AppCompatActivity {
    Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dautichchoxacnhan);

        // Khởi tạo nút
        btnBack = findViewById(R.id.btnBack);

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
    }
}
