package com.example.doancuoikyappbandienthoai;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.doancuoikyappbandienthoai.databinding.ActivityXacthucotpBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import java.util.concurrent.TimeUnit;

public class XacthucotpActivity extends AppCompatActivity {


    ActivityXacthucotpBinding xtbinding;
    FirebaseAuth firebaseAuth;

    String OTPServer;
    PhoneAuthProvider.OnVerificationStateChangedCallbacks mCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        xtbinding = ActivityXacthucotpBinding.inflate(getLayoutInflater());
        setContentView(xtbinding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();


        mCallback =  new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            @Override
            public void onVerificationCompleted(@NonNull PhoneAuthCredential phoneAuthCredential) {
                String codesms = phoneAuthCredential.getSmsCode();
                if (codesms != null)
                    verifyOTPcode(codesms); // sms code
            }

            @Override
            public void onVerificationFailed(@NonNull FirebaseException e) {
                Toast.makeText(XacthucotpActivity.this,
                        "Gửi OTP thất bại: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }

            @Override
            public void onCodeSent(@NonNull String s, @NonNull PhoneAuthProvider.ForceResendingToken forceResendingToken) {
                super.onCodeSent(s, forceResendingToken);
                // s chính la otp trên server
                OTPServer = s;
                Toast.makeText(XacthucotpActivity.this,
                        "Gửi OTP thành công!",
                        Toast.LENGTH_SHORT).show();

            }
        };
        xtbinding.bntgotp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String ssdt = xtbinding.dnsdt.getText().toString().trim();
                if (!ssdt.isEmpty()) {
                    Toast.makeText(XacthucotpActivity.this,
                            "Đang gửi OTP...",
                            Toast.LENGTH_SHORT).show();
                    getOTP(ssdt);
                }
            }
            private void getOTP(String ssdt) {
                PhoneAuthOptions phoneAuthOptions = PhoneAuthOptions.newBuilder(firebaseAuth)
                        .setPhoneNumber(ssdt).setTimeout(60L, TimeUnit.SECONDS).setActivity(XacthucotpActivity.this)
                        .setCallbacks(mCallback)
                        .build();
                PhoneAuthProvider.verifyPhoneNumber(phoneAuthOptions);
            }
        });

        xtbinding.btndangnhap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                verifyOTPcode(xtbinding.nhapotp.getText().toString());
            }
        });

        // xin quyền  chạy  cho firebaseCloudMessaingService
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            if( ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)  != PackageManager.PERMISSION_GRANTED);{


                ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.POST_NOTIFICATIONS},111);
            }

        }
}

    private void verifyOTPcode(String codesms) {
        PhoneAuthCredential phoneAuthCredential = PhoneAuthProvider.getCredential(OTPServer,codesms);
        firebaseAuth.signInWithCredential(phoneAuthCredential).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {

                    // LƯU TRẠNG THÁI ĐÃ LOGIN
                    SharedPreferences pref = getSharedPreferences("LOGIN_STATE", MODE_PRIVATE);
                    SharedPreferences.Editor editor = pref.edit();
                    editor.putBoolean("isLoggedIn", true);
                    editor.apply();

                    Toast.makeText(XacthucotpActivity.this,
                            "Xác thực OTP thành công",
                            Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(XacthucotpActivity.this, MainActivity.class);
                    startActivity(intent);
                    finishAffinity(); // ❗ rất quan trọng
                }
                else

                    Toast.makeText(XacthucotpActivity.this, "OTP không đúng 👹👹👹", Toast.LENGTH_SHORT).show();

            }
        });
    }




}