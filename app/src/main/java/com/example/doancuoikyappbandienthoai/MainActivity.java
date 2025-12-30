package com.example.doancuoikyappbandienthoai;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;


import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.doancuoikyappbandienthoai.ADAPTER.DienthoaiAdapter;
import com.example.doancuoikyappbandienthoai.ADAPTER.ViewPager2MainAdapter;
import com.example.doancuoikyappbandienthoai.FRAGMENT.CartFragment;
import com.example.doancuoikyappbandienthoai.FRAGMENT.HomeFragment;
import com.example.doancuoikyappbandienthoai.FRAGMENT.TaiKhoanFragment;
import com.example.doancuoikyappbandienthoai.FRAGMENT.ThongbaoFragment;
import com.example.doancuoikyappbandienthoai.FRAGMENT.YeuThichFragment;
import com.example.doancuoikyappbandienthoai.MODEL.DIENTHOAI;
import com.example.doancuoikyappbandienthoai.MODEL.USER;
import com.example.doancuoikyappbandienthoai.databinding.ActivityMainBinding;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.badge.BadgeUtils;
import com.google.android.material.badge.ExperimentalBadgeUtils;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    ActivityMainBinding mainBinding;
    ArrayList<Fragment> fragmentArrayList = new ArrayList<>();
    ViewPager2MainAdapter viewPager2MainAdapter;
    SharedPreferences sharedPreferences;

    BadgeDrawable badgeDrawable;




    private static final int MA_MO_CAMERA = 100;
    ImageView imgAnhDaiDien;
    SharedPreferences luuAvatar;




    BadgeDrawable badgeYeuThich;
    int soLuongYeuThich = 0;


    BadgeDrawable badgeThongBao;
    int soLuongThongBao = 0; // số thông báo hiện tại














    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mainBinding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(mainBinding.getRoot());






        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{Manifest.permission.CAMERA},
                    101
            );
        }




        android.content.IntentFilter filter = new android.content.IntentFilter();
        filter.addAction("capnhat_yeuthich");

        androidx.localbroadcastmanager.content.LocalBroadcastManager
                .getInstance(this)
                .registerReceiver(yeuThichReceiver, filter);





        luuAvatar = getSharedPreferences("avatar_user", MODE_PRIVATE);

        View headerView = mainBinding.navigationview.getHeaderView(0);
        imgAnhDaiDien = headerView.findViewById(R.id.imganhdaidien);

// tải ảnh đã lưu (nếu có)
        taiAnhDaiDien();

        imgAnhDaiDien.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                moMayAnh();
            }
        });




        sharedPreferences = getSharedPreferences("nguoidung2", MODE_PRIVATE);


        // kiểm tra thông tin user
        if (SERVER.user == null) {
            if (sharedPreferences.getString("email", null) == null) {
                Intent intent = new Intent(this, DangNhapActivity.class);
                startActivity(intent);
            } else {
                SERVER.user = new USER();
                SERVER.user.email = sharedPreferences.getString("email", null);
                SERVER.user.matkhau = sharedPreferences.getString("matkhau", null);
                SERVER.user.hotenkh = sharedPreferences.getString("hotenkh", null);
                SERVER.user.diachi = sharedPreferences.getString("diachi", null);
                SERVER.user.sdt = sharedPreferences.getString("sdt", null);
            }
        }

        SharedPreferences sp = getSharedPreferences("giohang", MODE_PRIVATE);
        SERVER.itemTotal = sp.getInt("itemTotal", 0); // mặc định 0 nếu chưa có

        // Cập nhật badge ngay khi app mở
        capNhatBadge();

        setSupportActionBar(mainBinding.apptoolbar);
        ActionBarDrawerToggle actionBarDrawerToggle = new ActionBarDrawerToggle(this,
                mainBinding.drawerlayout,
                mainBinding.apptoolbar,
                R.string.open,
                R.string.close);
        mainBinding.drawerlayout.addDrawerListener(actionBarDrawerToggle);
        actionBarDrawerToggle.syncState();
        mainBinding.bottonNavigationView.setBackground(null);
        mainBinding.apptoolbar.setTitle("");




        // xin quyền
        if(ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)!= PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.CALL_PHONE},111);


        mainBinding.navigationview.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nvidiachishop) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.app.goo.gl/HYX6Jqz7Due4xxWb8"));
                    startActivity(intent);
                } else if (id == R.id.nviPhone) {
                    Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:0387776937"));
                    startActivity(intent);

                }
                return true;
            }
        });


        // load
        loadViewPage2();

        // 👉 NHẬN intent từ notification
        if (getIntent() != null) {
            String fragment = getIntent().getStringExtra("open_fragment");
            if ("thongbao".equals(fragment)) {
                mainBinding.viewpager2.setCurrentItem(3); // index ThongbaoFragment
                mainBinding.bottonNavigationView.setSelectedItemId(R.id.mnthongbao);
            }
        }






        badgeYeuThich = mainBinding.bottonNavigationView
                .getOrCreateBadge(R.id.mnyeuthich);

        badgeYeuThich.setVisible(false);


        // Tạo badge cho Thông Báo
        badgeThongBao = mainBinding.bottonNavigationView.getOrCreateBadge(R.id.mnthongbao);
        badgeThongBao.setVisible(false); // mặc định ẩn









        if (getIntent().getBooleanExtra("open_cart", false)) {
            mainBinding.viewpager2.setCurrentItem(0);
            mainBinding.bottonNavigationView.setSelectedItemId(R.id.mncart);
        }



        // xu ly bottom navigation view lien ket voi viewpager2
        bottonNavagitionViewSlected();
        // xu ly floating action button fab
        mainBinding.fabHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mainBinding.viewpager2.setCurrentItem(2);

            }
        });




    }

    private void moMayAnh() {

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {requestPermissions(new String[]{Manifest.permission.CAMERA}, 101);
            return;
        }

        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, MA_MO_CAMERA);
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 101) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                moMayAnh(); // có quyền thì mở camera
            }
        }
    }





    private void bottonNavagitionViewSlected() {
        mainBinding.bottonNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemid = item.getItemId();
                switch (itemid) {
                    case R.id.mncart:
                        mainBinding.viewpager2.setCurrentItem(0);
                        break;
                    case R.id.mnyeuthich:
                        mainBinding.viewpager2.setCurrentItem(1);
                        break;
                    case R.id.fabHome:
                        mainBinding.viewpager2.setCurrentItem(2);
                        break;
                    case R.id.mnthongbao:
                        mainBinding.viewpager2.setCurrentItem(3);
                        break;
                    case R.id.mntaikhoan:
                        mainBinding.viewpager2.setCurrentItem(4);
                }
                return true;
            }
        });

    }

    public void loadViewPage2() {

        fragmentArrayList.add(new CartFragment());
        fragmentArrayList.add(new YeuThichFragment());
        fragmentArrayList.add(new HomeFragment());
        fragmentArrayList.add(new ThongbaoFragment());
        fragmentArrayList.add(new TaiKhoanFragment());


        viewPager2MainAdapter = new ViewPager2MainAdapter(getSupportFragmentManager(), getLifecycle(), fragmentArrayList);
        mainBinding.viewpager2.setAdapter(viewPager2MainAdapter);
        mainBinding.viewpager2.setCurrentItem(2); // load main len dau tien
        mainBinding.bottonNavigationView.setSelectedItemId(R.id.fabHome);

        mainBinding.viewpager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                switch (position) {
                    case 0:
                        mainBinding.bottonNavigationView.setSelectedItemId(R.id.mncart);
                        break;
                    case 1:
                        mainBinding.bottonNavigationView.setSelectedItemId(R.id.mnyeuthich);

                        break;
                    case 2:
                        mainBinding.bottonNavigationView.setSelectedItemId(R.id.fabHome);
                        break;
                    case 3:
                        mainBinding.bottonNavigationView.setSelectedItemId(R.id.mnthongbao);
                        break;
                    case 4:
                        mainBinding.bottonNavigationView.setSelectedItemId(R.id.mntaikhoan);
                        break;
                }
            }
        });
    }
    @OptIn(markerClass = ExperimentalBadgeUtils.class)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.option_menu, menu);

        // tạo badge
        badgeDrawable = BadgeDrawable.create(this);
        // gắn vào icon giỏ hàng trên toolbar
        BadgeUtils.attachBadgeDrawable(badgeDrawable, mainBinding.apptoolbar, R.id.optionmenucart);

        // hiển thị số lượng
        badgeDrawable.setVisible(SERVER.itemTotal != 0);
        badgeDrawable.setNumber(SERVER.itemTotal);

        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (badgeDrawable != null) {
            badgeDrawable.setVisible(SERVER.itemTotal != 0);
            badgeDrawable.setNumber(SERVER.itemTotal);
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.optionmenucart) {

            mainBinding.viewpager2.setCurrentItem(0);
            mainBinding.bottonNavigationView.setSelectedItemId(R.id.mncart);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void capNhatBadge() {
        if (badgeDrawable != null) {
            badgeDrawable.setVisible(SERVER.itemTotal != 0);
            badgeDrawable.setNumber(SERVER.itemTotal);
        }
        // --- LƯU SỐ LƯỢNG VÀO SHARED PREFERENCES ---
        SharedPreferences sp = getSharedPreferences("giohang", MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();
        editor.putInt("itemTotal", SERVER.itemTotal);
        editor.apply();
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == MA_MO_CAMERA && resultCode == RESULT_OK && data != null) {
            Bitmap anh = (Bitmap) data.getExtras().get("data");
            imgAnhDaiDien.setImageBitmap(anh);
            luuAnhDaiDien(anh);
        }
    }

    private void luuAnhDaiDien(Bitmap anh) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        anh.compress(Bitmap.CompressFormat.PNG, 100, baos);
        byte[] mangByte = baos.toByteArray();

        String chuoiBase64 = Base64.encodeToString(mangByte, Base64.DEFAULT);

        SharedPreferences.Editor editor = luuAvatar.edit();
        editor.putString("avatar", chuoiBase64);
        editor.apply();
    }

    private void taiAnhDaiDien() {
        String chuoiBase64 = luuAvatar.getString("avatar", null);
        if (chuoiBase64 != null) {
            byte[] mangByte = Base64.decode(chuoiBase64, Base64.DEFAULT);
            Bitmap anh = BitmapFactory.decodeByteArray(mangByte, 0, mangByte.length);
            imgAnhDaiDien.setImageBitmap(anh);
        }



    }


    private final android.content.BroadcastReceiver yeuThichReceiver =
            new android.content.BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {

                    String action = intent.getStringExtra("action");

                    if ("add".equals(action)) {
                        soLuongYeuThich++;
                    } else if ("remove".equals(action)) {
                        soLuongYeuThich--;
                        if (soLuongYeuThich < 0) soLuongYeuThich = 0;
                    } else if ("set".equals(action)) {
                        soLuongYeuThich = intent.getIntExtra("count", 0);
                    }

                    capNhatBadgeYeuThich();
                }
            };



    private void capNhatBadgeYeuThich() {
        if (badgeYeuThich == null) return;

        if (soLuongYeuThich > 0) {
            badgeYeuThich.setVisible(true);
            badgeYeuThich.setNumber(soLuongYeuThich);
        } else {
            badgeYeuThich.setVisible(false);
        }
    }


    public void capNhatBadgeThongBao(int soLuong) {
        soLuongThongBao = soLuong;
        if (badgeThongBao != null) {
            if (soLuongThongBao > 0) {
                badgeThongBao.setVisible(true);
                badgeThongBao.setNumber(soLuongThongBao);
            } else {
                badgeThongBao.setVisible(false);
            }
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);

        String fragment = intent.getStringExtra("open_fragment");
        if ("thongbao".equals(fragment)) {
            mainBinding.viewpager2.setCurrentItem(3);
            mainBinding.bottonNavigationView.setSelectedItemId(R.id.mnthongbao);
        }
    }






}



