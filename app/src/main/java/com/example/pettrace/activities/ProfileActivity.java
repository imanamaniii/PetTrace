package com.example.pettrace.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.pettrace.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivAvatar;
    private TextView tvName, tvEmail, tvRescuedCount, tvReportedCount, tvReunionsCount;
    private CardView cardFavorites, cardRescued, cardReported, cardReunions;
    private Button btnLogout;

    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private DatabaseReference userRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        ImageView ivBack = findViewById(R.id.ivBack);
        ivBack.setOnClickListener(v -> {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        });

        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        bindViews();

        tvEmail.setText(currentUser.getEmail());
        if (currentUser.getEmail() != null) {
            // temporary name until we load the real one from the database
            tvName.setText(currentUser.getEmail().split("@")[0]);
        }

        userRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(currentUser.getUid());

        loadProfile();
        setupClicks();
    }

    private void bindViews() {
        ivAvatar = findViewById(R.id.ivAvatar);
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvRescuedCount = findViewById(R.id.tvRescuedCount);
        tvReportedCount = findViewById(R.id.tvReportedCount);
        tvReunionsCount = findViewById(R.id.tvReunionsCount);
        cardFavorites = findViewById(R.id.cardFavorites);
        cardRescued = findViewById(R.id.cardRescued);
        cardReported = findViewById(R.id.cardReported);
        cardReunions = findViewById(R.id.cardReunions);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void loadProfile() {
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) return;

                String name = snapshot.child("name").getValue(String.class);
                if (name != null && !name.isEmpty()) tvName.setText(name);

                // Counts default to 0 if the field doesn't exist yet
                tvRescuedCount.setText(countOf(snapshot, "rescuedCount"));
                tvReportedCount.setText(countOf(snapshot, "reportedCount"));
                tvReunionsCount.setText(countOf(snapshot, "reunionCount"));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProfileActivity.this,
                        "Failed to load: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private String countOf(DataSnapshot snapshot, String key) {
        Long value = snapshot.child(key).getValue(Long.class);
        return value == null ? "0" : String.valueOf(value);
    }

    private void setupClicks() {
        // Wire these to your real activities once they exist, e.g.:
        // cardFavorites.setOnClickListener(v ->
        //         startActivity(new Intent(this, FavoritesActivity.class)));
        cardFavorites.setOnClickListener(v -> comingSoon("My Favorites"));
        cardRescued.setOnClickListener(v -> comingSoon("Pets Rescued"));
        cardReported.setOnClickListener(v -> comingSoon("Pets Reported"));
        cardReunions.setOnClickListener(v -> comingSoon("Successful Reunions"));

        btnLogout.setOnClickListener(v -> logout());
    }

    private void comingSoon(String label) {
        Toast.makeText(this, label + " — coming soon", Toast.LENGTH_SHORT).show();
    }

    private void logout() {
        mAuth.signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}