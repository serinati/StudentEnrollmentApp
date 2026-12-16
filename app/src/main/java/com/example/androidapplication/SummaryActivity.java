package com.example.androidapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class SummaryActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvSubjects, tvTotalCredits;
    private ProgressBar progressBar;
    private LinearLayout summaryContainer;

    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvSubjects = findViewById(R.id.tvSubjects);
        tvTotalCredits = findViewById(R.id.tvTotalCredits);
        progressBar = findViewById(R.id.progressBar);
        summaryContainer = findViewById(R.id.summaryContainer);
        Button btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        loadStudentSummary();
    }

    private void loadStudentSummary() {
        if (currentUser == null) return;

        progressBar.setVisibility(View.VISIBLE);
        summaryContainer.setVisibility(View.GONE);

        db.collection("students").document(currentUser.getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    progressBar.setVisibility(View.GONE);
                    summaryContainer.setVisibility(View.VISIBLE);

                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        String email = documentSnapshot.getString("email");
                        Long totalCredits = documentSnapshot.getLong("totalCredits");
                        List<String> enrolledSubjects = (List<String>) documentSnapshot.get("enrolledSubjects");

                        tvName.setText("Name: " + (name != null ? name : "-"));
                        tvEmail.setText("Email: " + (email != null ? email : "-"));
                        tvTotalCredits.setText("Total Credits: " + (totalCredits != null ? totalCredits : 0) + " / 24");

                        if (enrolledSubjects != null && !enrolledSubjects.isEmpty()) {
                            StringBuilder sb = new StringBuilder();
                            for (int i = 0; i < enrolledSubjects.size(); i++) {
                                sb.append(i + 1).append(". ").append(enrolledSubjects.get(i)).append("\n");
                            }
                            tvSubjects.setText(sb.toString().trim());
                        } else {
                            tvSubjects.setText("No subjects enrolled yet.");
                        }
                    } else {
                        Toast.makeText(SummaryActivity.this, "Student profile not found.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(SummaryActivity.this, "Failed to load summary: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}