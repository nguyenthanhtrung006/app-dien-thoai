package com.example.doancuoikyappbandienthoai.ADAPTER;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.ArrayList;

public class ViewPager2MainAdapter extends FragmentStateAdapter {


    public ViewPager2MainAdapter(@NonNull FragmentManager fragmentManager, @NonNull Lifecycle lifecycle, ArrayList<Fragment> arrfagment) {
        super(fragmentManager, lifecycle);
        this.arrfagments = arrfagment;
    }

    ArrayList<Fragment> arrfagments;

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return arrfagments.get(position);
    }

    @Override
    public int getItemCount() {
        return arrfagments.size();
    }



}
