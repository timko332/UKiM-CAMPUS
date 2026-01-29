package com.example.ukim_campus_navigation_app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

// Import Realtime Database classes
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class SignupFragment extends Fragment {

    EditText etName, etIndex, etPassword;
    Button btnSignup;

    // 1. Define DatabaseReference
    DatabaseReference mDatabase;

    public SignupFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // FIXED: spelling changed from 'singup' to 'signup'
        View view = inflater.inflate(R.layout.fragment_signup, container, false);

        mDatabase = FirebaseDatabase.getInstance(BuildConfig.FIREBASE_DB_URL).getReference();

        // These will only work if the layout above is correct!
        etName = view.findViewById(R.id.et_name_signup);
        etIndex = view.findViewById(R.id.et_index_signup);
        etPassword = view.findViewById(R.id.et_password_signup);
        btnSignup = view.findViewById(R.id.btn_signup);

        btnSignup.setOnClickListener(v -> saveUserToRealtimeDB());

        return view;
    }

    private void saveUserToRealtimeDB() {
        String name = etName.getText().toString();
        String index = etIndex.getText().toString();
        String password = etPassword.getText().toString();

        if (name.isEmpty() || index.isEmpty() || password.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }


        Map<String, String> student = new HashMap<>();
        student.put("fullName", name);
        student.put("index", index);
        student.put("password", password);


        mDatabase.child("students").child(index).setValue(student)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Registration Successful!", Toast.LENGTH_SHORT).show();
                    // Optional: Clear fields
                    etName.setText("");
                    etIndex.setText("");
                    etPassword.setText("");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}