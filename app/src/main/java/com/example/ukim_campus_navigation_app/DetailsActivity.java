package com.example.ukim_campus_navigation_app;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class DetailsActivity extends AppCompatActivity {

    DatabaseReference mDatabase;
    String currentUserId;
    String safeKey;
    boolean isFavorite = false;
    String lat, lng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        mDatabase = FirebaseDatabase.getInstance(BuildConfig.FIREBASE_DB_URL).getReference();

        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        currentUserId = sharedPreferences.getString("USER_INDEX", null);

        if (currentUserId == null) {
            Toast.makeText(this, "Error: User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        TextView titleHeader = findViewById(R.id.tv_title_header);
        TextView description = findViewById(R.id.tv_description);
        TextView floorText = findViewById(R.id.tv_floor);
        TextView btnShowMap = findViewById(R.id.btn_show_on_map_text);
        ImageButton btnBackArrow = findViewById(R.id.btn_back_arrow);
        Button btnAddFavorite = findViewById(R.id.btn_add_favorite);

        String title = getIntent().getStringExtra("title");
        String desc = getIntent().getStringExtra("description");
        String floor = getIntent().getStringExtra("floor");
        lat = getIntent().getStringExtra("lat");
        lng = getIntent().getStringExtra("lng");

        if (title != null) titleHeader.setText(title);
        if (desc != null) description.setText(desc);
        if (floor != null) floorText.setText(floor);

        if (title != null) {
            safeKey = title.replaceAll("[.#$\\[\\]/]", "_");
            checkIfFavorite(btnAddFavorite);
        }

        btnBackArrow.setOnClickListener(v -> finish());
        btnShowMap.setOnClickListener(v -> finish());

        btnAddFavorite.setOnClickListener(v -> {
            if (title != null && currentUserId != null) {
                if (isFavorite) {
                    removeFromFavorites(btnAddFavorite);
                } else {
                    addToFavorites(title, desc, floor, lat, lng, btnAddFavorite);
                }
            }
        });
    }

    private void checkIfFavorite(Button btn) {
        DatabaseReference favRef = mDatabase.child("favorites").child(currentUserId).child(safeKey);

        favRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    isFavorite = true;
                    updateButtonUI(btn, true);
                } else {
                    isFavorite = false;
                    updateButtonUI(btn, false);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    private void addToFavorites(String title, String desc, String floor, String lat, String lng, Button btn) {
        Map<String, String> favoritePlace = new HashMap<>();
        favoritePlace.put("title", title);
        favoritePlace.put("description", desc);
        favoritePlace.put("floor", floor);

        if(lat != null) favoritePlace.put("lat", lat);
        if(lng != null) favoritePlace.put("lng", lng);

        mDatabase.child("favorites").child(currentUserId).child(safeKey).setValue(favoritePlace)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(DetailsActivity.this, "Saved to Favorites", Toast.LENGTH_SHORT).show();
                    isFavorite = true;
                    updateButtonUI(btn, true);
                })
                .addOnFailureListener(e -> Toast.makeText(DetailsActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void removeFromFavorites(Button btn) {
        mDatabase.child("favorites").child(currentUserId).child(safeKey).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(DetailsActivity.this, "Removed", Toast.LENGTH_SHORT).show();
                    isFavorite = false;
                    updateButtonUI(btn, false);
                });
    }

    private void updateButtonUI(Button btn, boolean isSaved) {
        if (isSaved) {
            btn.setText("Saved");
        } else {
            btn.setText("Add to Favorites");
        }
    }
}