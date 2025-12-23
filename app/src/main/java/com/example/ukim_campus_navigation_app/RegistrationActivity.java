package com.example.ukim_campus_navigation_app;

import android.os.Bundle;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

public class RegistrationActivity extends AppCompatActivity {

    Button btnSelectLogin, btnSelectSignup;
    ViewPager2 viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        btnSelectLogin = findViewById(R.id.btn_select_login);
        btnSelectSignup = findViewById(R.id.btn_select_signup);
        viewPager = findViewById(R.id.view_pager);

        AuthenticationPagerAdapter adapter = new AuthenticationPagerAdapter(this);
        viewPager.setAdapter(adapter);

        btnSelectLogin.setOnClickListener(v -> viewPager.setCurrentItem(0));
        btnSelectSignup.setOnClickListener(v -> viewPager.setCurrentItem(1));

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                if (position == 0) {
                    updateButtonStyles(true);
                } else {
                    updateButtonStyles(false);
                }
            }
        });
    }

    private void updateButtonStyles(boolean isLoginSelected) {
        if (isLoginSelected) {
            btnSelectLogin.setBackgroundColor(ContextCompat.getColor(this, R.color.white));
            btnSelectLogin.setTextColor(ContextCompat.getColor(this, R.color.black));

            btnSelectSignup.setBackgroundColor(ContextCompat.getColor(this, android.R.color.darker_gray));
            btnSelectSignup.setTextColor(ContextCompat.getColor(this, R.color.white));
        } else {
            btnSelectSignup.setBackgroundColor(ContextCompat.getColor(this, R.color.white));
            btnSelectSignup.setTextColor(ContextCompat.getColor(this, R.color.black));

            btnSelectLogin.setBackgroundColor(ContextCompat.getColor(this, android.R.color.darker_gray));
            btnSelectLogin.setTextColor(ContextCompat.getColor(this, R.color.white));
        }
    }

    private static class AuthenticationPagerAdapter extends FragmentStateAdapter {
        public AuthenticationPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            if (position == 0) {
                return new LoginFragment();
            } else {
                return new SignupFragment();
            }
        }

        @Override
        public int getItemCount() {
            return 2;
        }
    }
}