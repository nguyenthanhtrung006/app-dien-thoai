package com.example.doancuoikyappbandienthoai;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.doancuoikyappbandienthoai.MODEL.USER;
import com.example.doancuoikyappbandienthoai.databinding.ActivityDangNhapBinding;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class DangNhapActivity extends AppCompatActivity {


    ActivityDangNhapBinding dangNhapBinding;
    SharedPreferences sharedPreferences;

    FirebaseAuth firebaseAuth;

    // String OTPServer;
    // PhoneAuthProvider.OnVerificationStateChangedCallbacks mCallback;

    private GoogleSignInClient mGoogleSignInClient;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        // 🔥 KHỞI TẠO FIREBASE TRƯỚC
        firebaseAuth = FirebaseAuth.getInstance();

        // 1️⃣ AUTO LOGIN GOOGLE
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null) {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }



//        if (currentUser != null) {
//            // Đã đăng nhập Google trước đó → vào thẳng HOME
//            Intent intent = new Intent(DangNhapActivity.this, MainActivity.class);
//            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//            startActivity(intent);
//            finish();
//            return;
//        }


        // 2️⃣ HIỆN UI LOGIN
        dangNhapBinding = ActivityDangNhapBinding.inflate(getLayoutInflater());
        setContentView(dangNhapBinding.getRoot());

        setupGoogleSignIn();

        sharedPreferences = getSharedPreferences("nguoidung2", MODE_PRIVATE);

//        // load email cũ (nếu có)
//        if (sharedPreferences.getString("email", null) != null) {
//            dangNhapBinding.dnEmail.setText(sharedPreferences.getString("email", ""));
//            dangNhapBinding.dnMatKhau.setText(sharedPreferences.getString("matkhau", ""));
//        }



//         // CHỈ KHI CHƯA LOGIN MỚI HIỆN UI LOGIN
//        dangNhapBinding = ActivityDangNhapBinding.inflate(getLayoutInflater());
//         setContentView(dangNhapBinding.getRoot());
//
//         firebaseAuth = FirebaseAuth.getInstance();
//         setupGoogleSignIn();
//
//         sharedPreferences = getSharedPreferences("nguoidung2", MODE_PRIVATE);




//





//    private void verifyOTPcode(String codesms) {
//        PhoneAuthCredential phoneAuthCredential = PhoneAuthProvider.getCredential(OTPServer,codesms);
//        firebaseAuth.signInWithCredential(phoneAuthCredential).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
//            @Override
//            public void onComplete(@NonNull Task<AuthResult> task) {
//                if (task.isSuccessful()) {
//                    Toast.makeText(DangNhapActivity.this, "Đăng nhập thành công ", Toast.LENGTH_SHORT).show();
//                    Intent intent = new Intent(DangNhapActivity.this, MainActivity.class);
//                    startActivity(intent);
//                    finish();
//                    // FirebaseAuth user = task.getResult().getUser();
//                } else
//
//                    Toast.makeText(DangNhapActivity.this, "OTP không đúng 👹👹👹", Toast.LENGTH_SHORT).show();
//
//            }
//
//
//
//         });
//    }


        if (sharedPreferences.getString("email", null) != null) {

            dangNhapBinding.dnEmail.setText(sharedPreferences.getString("email", ""));
            dangNhapBinding.dnMatKhau.setText(sharedPreferences.getString("matkhau", ""));

        }


        dangNhapBinding.btndangnhap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String email = dangNhapBinding.dnEmail.getText().toString().trim();
                String matkhau = dangNhapBinding.dnMatKhau.getText().toString().trim();

                if (email.isEmpty() || matkhau.isEmpty()) {
                    Snackbar.make(v, "Vui lòng nhập đầy đủ thông tin", Snackbar.LENGTH_SHORT).show();
                }
                if (!email.matches("[a-zA-Z0-9._-]+@[a-z]+\\.[a-z]+")) {
                    Snackbar.make(dangNhapBinding.getRoot(), "Email không hợp lệ!", Snackbar.LENGTH_SHORT).show();
                    return;
                }

                if (matkhau.length() < 8) {
                    Snackbar.make(dangNhapBinding.getRoot(), "Mật khẩu phải có ít nhất 8 ký tự!", Snackbar.LENGTH_SHORT).show();
                    return;
                } else {
                    Response.Listener<String> thanhcong = new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            if (response.equals("fail")) {
                                Snackbar.make(v, "Sai tên đăng nhập hoặc mật khẩu", Snackbar.LENGTH_SHORT).show();
                            } else {
                                try {
                                    JSONObject obj = new JSONObject(response);
                                    USER user1 = new USER();
                                    user1.email = email;
                                    user1.matkhau = matkhau;
                                    user1.hotenkh = obj.getString("hotenkh");
                                    user1.diachi = obj.getString("diachi");
                                    user1.sdt = obj.getString("sdt");

                                    SERVER.user = user1;

                                    SharedPreferences.Editor editor = sharedPreferences.edit();
                                    editor.putString("email", email);
                                    editor.putString("matkhau", matkhau);
                                    editor.putString("hotenkh", user1.hotenkh);
                                    editor.putString("diachi", user1.diachi);
                                    editor.putString("sdt", user1.sdt);
                                    editor.commit();

                                    Snackbar.make(v, "Đăng nhập thành công!", Snackbar.LENGTH_SHORT).show();


                                    Intent intent = new Intent(DangNhapActivity.this, XacthucotpActivity.class);
                                    startActivity(intent);


                                } catch (JSONException e) {
                                    Snackbar.make(v, "Lỗi phản hồi từ server: " + e.getMessage(), Snackbar.LENGTH_SHORT).show();
                                }
                            }
                        }
                    };

                    Response.ErrorListener thatbai = new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.e("Login", "Error: ", error);
                            Snackbar.make(v, "Đăng nhập thất bại: " + error.getMessage(), Snackbar.LENGTH_LONG).show();
                        }
                    };

                    StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER.url_getKhachhang, thanhcong, thatbai) {
                        @Nullable
                        @Override
                        protected Map<String, String> getParams() throws AuthFailureError {
                            HashMap<String, String> params = new HashMap<>();
                            params.put("email", email);
                            params.put("matkhau", matkhau);
                            return params;
                        }
                    };

                    RequestQueue requestQueue = Volley.newRequestQueue(getApplicationContext());
                    requestQueue.add(stringRequest);
                }
            }


        });


        ActivityResultLauncher<Intent> actvresultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult o) {
                        Intent intent = o.getData();
                        dangNhapBinding.dnEmail.setText(intent.getStringExtra("email")); // sau khi dang ky thanh cong thi lay thong tin da dang ky truyen qua man hinh dang nhap
                        dangNhapBinding.dnMatKhau.setText(intent.getStringExtra("matkhau"));


                    }
                });









        dangNhapBinding.btndangkydn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DangNhapActivity.this, DangKyActivity.class);
                actvresultLauncher.launch(intent);

            }
        });

     }

    // ===================== Google Sign-In =========================
    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        dangNhapBinding.btndngoogle.setOnClickListener(view -> signInWithGoogle());
    }

    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, 100);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                Toast.makeText(this, "Google Sign-In thất bại: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

//    private void firebaseAuthWithGoogle(String idToken) {
//        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
//        firebaseAuth.signInWithCredential(credential)
//                .addOnCompleteListener(this, task -> {
//                    if (task.isSuccessful()) {
//                        FirebaseUser user = firebaseAuth.getCurrentUser();
//                        Toast.makeText(this, "Đăng nhập Google thành công", Toast.LENGTH_SHORT).show();
//                        startActivity(new Intent(DangNhapActivity.this, MainActivity.class));
//                        finish();
//                    } else {
//                        Toast.makeText(this, "Đăng nhập Google thất bại", Toast.LENGTH_SHORT).show();
//                    }
//                });
//    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {

                        // ✅ LẤY USER GOOGLE
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        if (user == null) {
                            Toast.makeText(this, "Không lấy được user Google", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String email = user.getEmail();
                        String name = user.getDisplayName();

                        // ✅ GỬI EMAIL + TÊN VỀ MYSQL
                        StringRequest request = new StringRequest(
                                Request.Method.POST,
                                SERVER.url_login_google,
                                response -> {
                                    try {
                                        JSONObject obj = new JSONObject(response);

                                        // ✅ LƯU USER DÙNG CHUNG TOÀN APP
                                        SERVER.user = new USER();
                                        SERVER.user.email = obj.getString("email");
                                        SERVER.user.hotenkh = obj.getString("hotenkh");
                                        SERVER.user.diachi = obj.getString("diachi");
                                        SERVER.user.sdt = obj.getString("sdt");

                                        Toast.makeText(this, "Đăng nhập Google thành công", Toast.LENGTH_SHORT).show();

                                        startActivity(new Intent(DangNhapActivity.this, MainActivity.class));
                                        finish();

                                    } catch (Exception e) {
                                        Toast.makeText(this, "Lỗi parse user", Toast.LENGTH_SHORT).show();
                                    }
                                },
                                error -> Toast.makeText(this, "Lỗi server", Toast.LENGTH_SHORT).show()
                        ) {
                            @Override
                            protected Map<String, String> getParams() {
                                Map<String, String> params = new HashMap<>();
                                params.put("email", email);
                                params.put("hotenkh", name);
                                return params;
                            }
                        };

                        Volley.newRequestQueue(this).add(request);

                    } else {
                        Toast.makeText(this, "Đăng nhập Google thất bại", Toast.LENGTH_SHORT).show();
                    }
                });
    }




}