package com.example.ukim_campus_navigation_app;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FavoriteFragment extends Fragment {

    ListView favoritesList;
    DatabaseReference db;
    List<Map<String, String>> favoriteData = new ArrayList<>();
    String currentUserId;

    public FavoriteFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorite, container, false);

        favoritesList = view.findViewById(R.id.favoritesList);
        db = FirebaseDatabase.getInstance(BuildConfig.FIREBASE_DB_URL).getReference();

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        currentUserId = sharedPreferences.getString("USER_INDEX", null);

        if (currentUserId != null) {
            loadFavorites();
        } else {
            Toast.makeText(getContext(), "Please log in to see favorites", Toast.LENGTH_SHORT).show();
        }

        favoritesList.setOnItemClickListener((parent, v, position, id) -> {
            Map<String, String> item = favoriteData.get(position);

            String title = item.get("title");
            String floor = item.get("floor");
            String desc = item.get("description");
            String latStr = item.get("lat");
            String lngStr = item.get("lng");

            if (latStr != null && lngStr != null) {
                try {
                    double lat = Double.parseDouble(latStr);
                    double lng = Double.parseDouble(lngStr);

                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).navigateToMapLocation(lat, lng, title, floor, desc);
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(getContext(), "Invalid coordinates", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "Location data missing coordinates. Try re-saving it.", Toast.LENGTH_LONG).show();
            }
        });

        return view;
    }

    private void loadFavorites() {
        db.child("favorites").child(currentUserId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                favoriteData.clear();

                if (snapshot.exists()) {
                    for (DataSnapshot data : snapshot.getChildren()) {
                        String title = data.child("title").getValue(String.class);
                        String desc = data.child("description").getValue(String.class);
                        String floor = data.child("floor").getValue(String.class);

                        String lat = null;
                        Object latObj = data.child("lat").getValue();
                        if (latObj != null) lat = String.valueOf(latObj);

                        String lng = null;
                        Object lngObj = data.child("lng").getValue();
                        if (lngObj != null) lng = String.valueOf(lngObj);

                        Map<String, String> item = new HashMap<>();
                        item.put("title", title != null ? title : "Unknown");
                        item.put("floor", floor);
                        item.put("description", desc);
                        item.put("lat", lat);
                        item.put("lng", lng);
                        item.put("sub", (floor != null ? floor : "") + " | " + (desc != null ? desc : ""));

                        favoriteData.add(item);
                    }
                    setupAdapter();
                } else {
                    setupAdapter();
                    Toast.makeText(getContext(), "No favorites yet", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Error loading", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupAdapter() {
        if (getContext() != null) {
            String[] from = {"title", "sub"};
            int[] to = {R.id.row_text, R.id.row_subtext};

            SimpleAdapter adapter = new SimpleAdapter(
                    getContext(),
                    favoriteData,
                    R.layout.custom_list_row,
                    from,
                    to
            );
            favoritesList.setAdapter(adapter);
        }
    }
}