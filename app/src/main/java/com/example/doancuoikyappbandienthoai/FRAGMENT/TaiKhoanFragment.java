package com.example.doancuoikyappbandienthoai.FRAGMENT;



import static android.content.Context.MODE_PRIVATE;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.doancuoikyappbandienthoai.CaiDatTaiKhoanActivity;
import com.example.doancuoikyappbandienthoai.ChoXacNhanActivity;
import com.example.doancuoikyappbandienthoai.DangNhapActivity;
import com.example.doancuoikyappbandienthoai.MagiamgiaActivity;
import com.example.doancuoikyappbandienthoai.R;
import com.example.doancuoikyappbandienthoai.SERVER;
import com.example.doancuoikyappbandienthoai.TroGiupActivity;
import com.example.doancuoikyappbandienthoai.databinding.TaikhoanFragmentLayoutBinding;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.firebase.auth.FirebaseAuth;

import java.io.ByteArrayOutputStream;

public class TaiKhoanFragment extends Fragment {

    private TaikhoanFragmentLayoutBinding binding;

    ImageView imgAvatar;
    SharedPreferences luuAvatar;

    private GoogleSignInClient googleSignInClient;







    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {



        binding = TaikhoanFragmentLayoutBinding.inflate(inflater, container, false);
        View view = binding.getRoot();


//        SharedPreferences prefs = getActivity().getSharedPreferences("nguoidung2", MODE_PRIVATE);
//        String hotenkh = prefs.getString("hotenkh", "Khách hàng");
//        String email = prefs.getString("email", "Chưa đăng nhập");

        if (SERVER.user != null) {
            binding.tvTenNguoiDung.setText(SERVER.user.hotenkh);
            binding.tvEmailNguoiDung.setText(SERVER.user.email);
        } else {
            binding.tvTenNguoiDung.setText("Khách hàng");
            binding.tvEmailNguoiDung.setText("Chưa đăng nhập");
        }



       // binding.tvTenNguoiDung.setText(hotenkh);
       // binding.tvEmailNguoiDung.setText(email);
        imgAvatar = binding.imgAvatar;
        luuAvatar = getActivity().getSharedPreferences("avatar_user", MODE_PRIVATE);
        taiAnhDaiDien();

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(
                GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(requireContext(), gso);





        binding.layoutChoXacNhan.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), ChoXacNhanActivity.class));
        });

        binding.tvViVoucher.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getActivity(), MagiamgiaActivity.class));
            }
        });

        binding.tvTrungTamTroGiup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getActivity(), TroGiupActivity.class));
            }
        });

        binding.tvCaiDat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getActivity(), CaiDatTaiKhoanActivity.class));
            }
        });
//
//        binding.tvDangXuat.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                SERVER.itemTotal = 0;
//                Toast.makeText(getContext(), "Đăng xuất thành công!", Toast.LENGTH_SHORT).show();
//                startActivity(new Intent(getActivity(), DangNhapActivity.class));
//                getActivity().finish();
//            }
//        });

//        binding.tvDangXuat.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                SharedPreferences pref = getActivity()
//                        .getSharedPreferences("LOGIN_STATE", getActivity().MODE_PRIVATE);
//                pref.edit().clear().apply();
//
//                // (nếu dùng Firebase)
//                // FirebaseAuth.getInstance().signOut();
//
//                SERVER.itemTotal = 0;
//
//                Toast.makeText(getContext(),
//                        "Đăng xuất thành công!",
//                        Toast.LENGTH_SHORT).show();
//
//                Intent intent = new Intent(getActivity(), DangNhapActivity.class);
//                startActivity(intent);
//                getActivity().finishAffinity();
//            }
//        });

        binding.tvDangXuat.setOnClickListener(v -> {

            // 1️⃣ Xóa login thường
            SharedPreferences pref = requireActivity()
                    .getSharedPreferences("LOGIN_STATE", MODE_PRIVATE);
            pref.edit().clear().apply();

            // 2️⃣ Đăng xuất Firebase
            FirebaseAuth.getInstance().signOut();

            // 3️⃣ Đăng xuất Google (CÁI QUAN TRỌNG NHẤT)
            googleSignInClient.signOut().addOnCompleteListener(task -> {

                SERVER.itemTotal = 0;

                Toast.makeText(getContext(),
                        "Đăng xuất thành công!",
                        Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(getActivity(), DangNhapActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        });


        return view;
    }


    private void taiAnhDaiDien() {
        String chuoiBase64 = luuAvatar.getString("avatar", null);
        if (chuoiBase64 != null) {
            byte[] mangByte = Base64.decode(chuoiBase64, Base64.DEFAULT);
            Bitmap anh = BitmapFactory.decodeByteArray(mangByte, 0, mangByte.length);
            imgAvatar.setImageBitmap(anh);
        }
    }
    @Override
    public void onResume() {
        super.onResume();
        if (luuAvatar != null) {
            taiAnhDaiDien();
        }
    }







    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
