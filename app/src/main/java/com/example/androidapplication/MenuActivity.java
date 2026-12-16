package com.example.androidapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        Button btnSelectSubjects = findViewById(R.id.btnSelectSubjects);
        Button btnEnrollmentSummary = findViewById(R.id.btnEnrollmentSummary);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnSelectSubjects.setOnClickListener(v -> {
            startActivity(new Intent(MenuActivity.this, SubjectActivity.class));
        });

        btnEnrollmentSummary.setOnClickListener(v -> {
            startActivity(new Intent(MenuActivity.this, SummaryActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(MenuActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}