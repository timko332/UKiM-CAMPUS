package com.example.ukim_campus_navigation_app;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    ViewPager2 viewPager;
    BottomNavigationView bottomNav;
    TextView pageTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewPager = findViewById(R.id.view_pager);
        bottomNav = findViewById(R.id.bottom_navigation);
        pageTitle = findViewById(R.id.page_title);

        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.list_item) {
                viewPager.setCurrentItem(0);
                pageTitle.setText("Faculties List");
                return true;
            } else if (itemId == R.id.map_item) {
                viewPager.setCurrentItem(1);
                pageTitle.setText("Campus Map");
                return true;
            } else if (itemId == R.id.favorite_list) {
                viewPager.setCurrentItem(2);
                pageTitle.setText("Favorites");
                return true;
            }
            return false;
        });

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);

                if (position == 1) {
                    viewPager.setUserInputEnabled(false);
                    bottomNav.getMenu().findItem(R.id.map_item).setChecked(true);
                    pageTitle.setText("Campus Map");
                } else {
                    viewPager.setUserInputEnabled(true);
                    if (position == 0) {
                        bottomNav.getMenu().findItem(R.id.list_item).setChecked(true);
                        pageTitle.setText("Faculties List");
                    } else if (position == 2) {
                        bottomNav.getMenu().findItem(R.id.favorite_list).setChecked(true);
                        pageTitle.setText("Favorites");
                    }
                }
            }
        });
    }

    public void navigateToMapLocation(double lat, double lng, String title, String floor, String description) {
        viewPager.setCurrentItem(1);

        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (fragment instanceof MapFragment) {
                ((MapFragment) fragment).focusOnLocation(lat, lng, title, floor, description);
                break;
            }
        }
    }
}