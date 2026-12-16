package com.example.androidapplication;

import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubjectActivity extends AppCompatActivity {

    private final String[] subjects = {
            "Probability & Statistics (3 Credits)",
            "Information System Assurance & Security (4 Credits)",
            "AI for Information Systems (4 Credits)",
            "Government Information Systems (3 Credits)",
            "UI/UX Design (3 Credits)",
            "Academic Writing (2 Credits)",
            "Enterprise Resource Planning (3 Credits)",
            "Cloud Computing & DevOps (3 Credits)"
    };

    private final int[] credits = {3, 4, 4, 3, 3, 2, 3, 3};

    private ListView listViewSubjects;
    private TextView tvCurrentCredits;
    private Button btnEnroll;
    private ProgressBar progressBar;

    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject);

        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        listViewSubjects = findViewById(R.id.listViewSubjects);
        tvCurrentCredits = findViewById(R.id.tvCurrentCredits);
        btnEnroll = findViewById(R.id.btnEnroll);
        progressBar = findViewById(R.id.progressBar);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_multiple_choice,
                subjects
        );
        listViewSubjects.setAdapter(adapter);

        listViewSubjects.setOnItemClickListener((parent, view, position, id) -> calculateAndDisplayCredits());

        btnEnroll.setOnClickListener(v -> saveEnrollment());

        loadCurrentEnrollment();
    }

    private int calculateTotalCredits() {
        SparseBooleanArray checked = listViewSubjects.getCheckedItemPositions();
        int total = 0;
        for (int i = 0; i < subjects.length; i++) {
            if (checked.get(i)) {
                total += credits[i];
            }
        }
        return total;
    }

    private void calculateAndDisplayCredits() {
        int total = calculateTotalCredits();
        tvCurrentCredits.setText("Selected Credits: " + total + " / 24");
        if (total > 24) {
            tvCurrentCredits.setTextColor(ContextCompat.getColor(this, R.color.error));
        } else {
            tvCurrentCredits.setTextColor(ContextCompat.getColor(this, R.color.black));
        }
    }

    private void loadCurrentEnrollment() {
        if (currentUser == null) return;

        progressBar.setVisibility(View.VISIBLE);
        db.collection("students").document(currentUser.getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    progressBar.setVisibility(View.GONE);
                    if (documentSnapshot.exists()) {
                        List<String> enrolled = (List<String>) documentSnapshot.get("enrolledSubjects");
                        if (enrolled != null) {
                            for (int i = 0; i < subjects.length; i++) {
                                if (enrolled.contains(subjects[i])) {
                                    listViewSubjects.setItemChecked(i, true);
                                }
                            }
                        }
                    }
                    calculateAndDisplayCredits();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    calculateAndDisplayCredits();
                });
    }

    private void saveEnrollment() {
        int totalCredits = calculateTotalCredits();

        // 24 Credits limit check
        if (totalCredits > 24) {
            Toast.makeText(this, "Limit exceeded! Maximum allowed is 24 credits. Selected: " + totalCredits, Toast.LENGTH_LONG).show();
            return;
        }

        if (totalCredits == 0) {
            Toast.makeText(this, "Please select at least one subject.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUser == null) return;

        progressBar.setVisibility(View.VISIBLE);
        btnEnroll.setEnabled(false);

        List<String> selectedSubjects = new ArrayList<>();
        SparseBooleanArray checked = listViewSubjects.getCheckedItemPositions();
        for (int i = 0; i < subjects.length; i++) {
            if (checked.get(i)) {
                selectedSubjects.add(subjects[i]);
            }
        }

        Map<String, Object> updateData = new HashMap<>();
        updateData.put("enrolledSubjects", selectedSubjects);
        updateData.put("totalCredits", totalCredits);

        db.collection("students").document(currentUser.getUid())
                .update(updateData)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    btnEnroll.setEnabled(true);
                    Toast.makeText(SubjectActivity.this, "Enrollment saved successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnEnroll.setEnabled(true);
                    Toast.makeText(SubjectActivity.this, "Failed to save: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}