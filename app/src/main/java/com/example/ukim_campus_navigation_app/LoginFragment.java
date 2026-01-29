package com.example.ukim_campus_navigation_app;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class LoginFragment extends Fragment {

    EditText etIndex, etPassword;
    Button btnLogin;
    DatabaseReference mDatabase;

    public LoginFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        // 1. Initialize Firebase
        mDatabase = FirebaseDatabase.getInstance(BuildConfig.FIREBASE_DB_URL).getReference();

        // 2. Find Views
        etIndex = view.findViewById(R.id.et_index_login);
        etPassword = view.findViewById(R.id.et_password_login);
        btnLogin = view.findViewById(R.id.btn_login);

        // 3. Set Listener
        btnLogin.setOnClickListener(v -> checkLogin());

        return view;
    }

    private void checkLogin() {
        String index = etIndex.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (index.isEmpty() || password.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // 4. Check Firebase for this specific Index
        mDatabase.child("students").child(index).get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if (task.isSuccessful()) {
                    DataSnapshot snapshot = task.getResult();

                    if (snapshot.exists()) {
                        // User Exists! Now check the password.
                        String storedPassword = snapshot.child("password").getValue(String.class);

                        if (storedPassword != null && storedPassword.equals(password)) {
                            // --- LOGIN SUCCESS ---

                            // IMPORTANT: Save the session so DetailsActivity knows who is logged in
                            saveUserSession(index);

                            Toast.makeText(getContext(), "Login Successful!", Toast.LENGTH_SHORT).show();
                            openMainActivity();
                        } else {
                            // WRONG PASSWORD
                            Toast.makeText(getContext(), "Incorrect Password", Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        // USER DOES NOT EXIST
                        Toast.makeText(getContext(), "User not found. Please Sign Up.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getContext(), "Network Error", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // This method saves the User ID (index) to the phone's storage
    private void saveUserSession(String index) {
        if (getActivity() != null) {
            SharedPreferences sharedPreferences = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("USER_INDEX", index); // We save the index (e.g., "2232023")
            editor.apply();
        }
    }

    private void openMainActivity() {
        // Start the Main Activity
        Intent intent = new Intent(getActivity(), MainActivity.class);
        startActivity(intent);

        // Close the Login Activity so the user can't go back
        if (getActivity() != null) {
            getActivity().finish();
        }
    }
}