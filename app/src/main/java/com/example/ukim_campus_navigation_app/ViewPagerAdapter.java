package com.example.ukim_campus_navigation_app;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class ViewPagerAdapter extends FragmentStateAdapter {

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // Return the correct fragment for each tab
        switch (position) {
            case 0:
                return new ListFragment(); // Tab 1: List
            case 1:
                return new MapFragment();  // Tab 2: Map
            case 2:
                return new FavoriteFragment(); // Tab 3: Favorites (Using ListFragment for now)
            default:
                return new MapFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3; // We have 3 tabs
    }
}