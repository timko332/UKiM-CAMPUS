package com.example.ukim_campus_navigation_app;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.SimpleAdapter;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ListFragment extends Fragment {

    ListView facultyList, locationList;
    SearchView searchView;
    Button btnBack;
    TextView txtFacultyTitle;

    List<Map<String, String>> allFaculties = new ArrayList<>();
    List<Map<String, String>> locationDataList = new ArrayList<>();
    DatabaseReference db;

    public ListFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_list, container, false);

        facultyList = view.findViewById(R.id.facultyList);
        locationList = view.findViewById(R.id.locationList);
        searchView = view.findViewById(R.id.searchView);
        btnBack = view.findViewById(R.id.btn_back);
        txtFacultyTitle = view.findViewById(R.id.txt_faculty_title);

        db = FirebaseDatabase.getInstance(BuildConfig.FIREBASE_DB_URL).getReference();

        if (allFaculties.isEmpty()) {
            fillData();
        }
        setupFacultyAdapter(allFaculties);

        facultyList.setOnItemClickListener((parent, v, position, id) -> {
            Map<String, String> selectedItem = (Map<String, String>) parent.getItemAtPosition(position);
            String facultyId = selectedItem.get("id");
            String facultyName = selectedItem.get("title");

            loadLocationsForFaculty(facultyId, facultyName);
        });

        locationList.setOnItemClickListener((parent, v, position, id) -> {
            Map<String, String> item = (Map<String, String>) parent.getItemAtPosition(position);

            String title = item.get("title");
            String latStr = item.get("lat");
            String lngStr = item.get("lng");
            String floor = item.get("floor_raw");
            String desc = item.get("desc_raw");

            if (latStr != null && lngStr != null) {
                double lat = Double.parseDouble(latStr);
                double lng = Double.parseDouble(lngStr);

                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToMapLocation(lat, lng, title, floor, desc);
                }
            }
        });

        btnBack.setOnClickListener(v -> showFacultyView());

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });

        return view;
    }

    private void loadLocationsForFaculty(String facultyId, String facultyName) {
        Toast.makeText(getContext(), "Loading...", Toast.LENGTH_SHORT).show();

        db.child("faculties_data").child(facultyId).child("locations").get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        locationDataList.clear();
                        DataSnapshot snapshot = task.getResult();

                        if (snapshot.exists()) {
                            for (DataSnapshot locSnapshot : snapshot.getChildren()) {
                                String name = locSnapshot.child("name").getValue(String.class);
                                String floor = locSnapshot.child("floor").getValue(String.class);
                                String desc = locSnapshot.child("description").getValue(String.class);
                                Double lat = locSnapshot.child("latitude").getValue(Double.class);
                                Double lng = locSnapshot.child("longitude").getValue(Double.class);

                                Map<String, String> item = new HashMap<>();
                                item.put("title", name);
                                item.put("sub", floor + " | " + desc);

                                item.put("floor_raw", floor);
                                item.put("desc_raw", desc);

                                if (lat != null && lng != null) {
                                    item.put("lat", String.valueOf(lat));
                                    item.put("lng", String.valueOf(lng));
                                }

                                locationDataList.add(item);
                            }
                            showLocationView(facultyName);
                        } else {
                            Toast.makeText(getContext(), "No locations found.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void showLocationView(String title) {
        facultyList.setVisibility(View.GONE);
        searchView.setVisibility(View.GONE);

        locationList.setVisibility(View.VISIBLE);
        btnBack.setVisibility(View.VISIBLE);
        txtFacultyTitle.setVisibility(View.VISIBLE);
        txtFacultyTitle.setText(title);

        String[] from = {"title", "sub"};
        int[] to = {R.id.row_text, R.id.row_subtext};

        SimpleAdapter adapter = new SimpleAdapter(
                getContext(),
                locationDataList,
                R.layout.custom_list_row,
                from,
                to
        );
        locationList.setAdapter(adapter);
    }

    private void showFacultyView() {
        locationList.setVisibility(View.GONE);
        btnBack.setVisibility(View.GONE);
        txtFacultyTitle.setVisibility(View.GONE);

        facultyList.setVisibility(View.VISIBLE);
        searchView.setVisibility(View.VISIBLE);
    }

    private void filter(String text) {
        List<Map<String, String>> filteredList = new ArrayList<>();
        String query = text.toLowerCase();

        for (Map<String, String> item : allFaculties) {
            String title = item.get("title").toLowerCase();
            String sub = item.get("sub").toLowerCase();
            String enTitle = item.get("en_title").toLowerCase();

            if (title.contains(query) || sub.contains(query) || enTitle.contains(query)) {
                filteredList.add(item);
            }
        }
        setupFacultyAdapter(filteredList);
    }

    private void setupFacultyAdapter(List<Map<String, String>> data) {
        if (getContext() != null) {
            String[] from = {"title", "sub"};
            int[] to = {R.id.row_text, R.id.row_subtext};
            SimpleAdapter adapter = new SimpleAdapter(getContext(), data, R.layout.custom_list_row, from, to);
            facultyList.setAdapter(adapter);
        }
    }

    private void addItem(String title, String sub, String enTitle, String id) {
        Map<String, String> item = new HashMap<>();
        item.put("title", title);
        item.put("sub", sub);
        item.put("en_title", enTitle);
        item.put("id", id);
        allFaculties.add(item);
    }

    private void fillData() {
        addItem("Факултет за електротехника и информациски технологии", "ФЕИТ", "Fakultet za elektrotehnika i informaciski tehnologii", "FEIT");
        addItem("Факултет за информатички науки и компјутерско инженерство", "ФИНКИ", "Fakultet za informaticki nauki i kompjutersko inzenjerstvo", "FINKI");
        addItem("Машински факултет", "МФ", "Masinski fakultet", "MF");
        addItem("Технолошко-металуршки факултет", "ТМФ", "Tehnolosko-metalurski fakultet", "TMF");
        addItem("Природно-математички факултет", "ПМФ", "Prirodno-matematicki fakultet", "PMF");
        addItem("Градежен факултет", "ГФ", "Gradezen fakultet", "GF");
        addItem("Архитектонски факултет", "АФ", "Arhitektonski fakultet", "AF");
        addItem("Медицински факултет", "МФС", "Medicinski fakultet", "MFS_MED");
    }
}