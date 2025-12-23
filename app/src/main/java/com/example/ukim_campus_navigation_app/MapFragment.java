package com.example.ukim_campus_navigation_app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapFragment extends Fragment implements OnMapReadyCallback {

    private GoogleMap mMap;

    private LatLng currentDestination;
    private String currentTitle;
    private String currentFloor;
    private String currentDescription;

    private LinearLayout buttonContainer;
    private Button btnNavigate, btnDetails;

    private LatLng pendingLocation;
    private String pendingTitle;
    private String pendingFloor;
    private String pendingDesc;

    public MapFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);

        buttonContainer = view.findViewById(R.id.button_container);
        btnNavigate = view.findViewById(R.id.btn_navigate);
        btnDetails = view.findViewById(R.id.btn_details);

        btnNavigate.setOnClickListener(v -> {
            if (currentDestination != null) {
                Uri gmmIntentUri = Uri.parse("google.navigation:q=" + currentDestination.latitude + "," + currentDestination.longitude);
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                try {
                    startActivity(mapIntent);
                } catch (Exception e) {
                    Toast.makeText(getContext(), "Google Maps not installed", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnDetails.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), DetailsActivity.class);
            intent.putExtra("title", currentTitle);
            intent.putExtra("floor", currentFloor);
            intent.putExtra("description", currentDescription);

            if (currentDestination != null) {
                intent.putExtra("lat", String.valueOf(currentDestination.latitude));
                intent.putExtra("lng", String.valueOf(currentDestination.longitude));
            }

            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Fragment mapFragment = getChildFragmentManager().findFragmentById(R.id.map_container);
        if (mapFragment instanceof SupportMapFragment) {
            ((SupportMapFragment) mapFragment).getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // --- NEW: Handle Manual Clicks on the Map ---
        mMap.setOnMapClickListener(latLng -> {
            // 1. Clear existing markers
            mMap.clear();

            // 2. Add the manual marker
            mMap.addMarker(new MarkerOptions().position(latLng).title("Selected Location"));

            // 3. Update current destination
            currentDestination = latLng;
            currentTitle = "Selected Location";
            currentFloor = null; // No details for manual pin
            currentDescription = null;

            // 4. Show Buttons, BUT HIDE DETAILS
            buttonContainer.setVisibility(View.VISIBLE);
            btnNavigate.setVisibility(View.VISIBLE);
            btnDetails.setVisibility(View.GONE); // Hide details for manual pins
        });
        // ---------------------------------------------

        if (pendingLocation == null) {
            LatLng ukim = new LatLng(42.0047, 21.4091);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(ukim, 15f));
            buttonContainer.setVisibility(View.GONE);
        } else {
            showMarker(pendingLocation, pendingTitle, pendingFloor, pendingDesc);
            pendingLocation = null;
        }
    }

    // This is called when you click an item in ListFragment or FavoriteFragment
    public void focusOnLocation(double lat, double lng, String title, String floor, String description) {
        LatLng location = new LatLng(lat, lng);

        if (mMap != null) {
            showMarker(location, title, floor, description);
        } else {
            pendingLocation = location;
            pendingTitle = title;
            pendingFloor = floor;
            pendingDesc = description;
        }
    }

    private void showMarker(LatLng location, String title, String floor, String description) {
        currentDestination = location;
        currentTitle = title;
        currentFloor = floor;
        currentDescription = description;

        mMap.clear();
        mMap.addMarker(new MarkerOptions().position(location).title(title));
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 18f));

        buttonContainer.setVisibility(View.VISIBLE);

        // Ensure BOTH buttons are visible for saved/listed locations
        btnNavigate.setVisibility(View.VISIBLE);
        btnDetails.setVisibility(View.VISIBLE);
    }
}   