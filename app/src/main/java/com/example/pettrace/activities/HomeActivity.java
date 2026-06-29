package com.example.pettrace.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pettrace.R;
import com.example.pettrace.models.Pet;
import com.example.pettrace.adapters.PetAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private TextView tvGreeting, tvUserName, chipAll, chipStray, chipMissing;
    private EditText etSearch;
    private RecyclerView rvReports;

    private PetAdapter adapter;
    private final List<Pet> allPets = new ArrayList<>();
    private final List<Pet> shownPets = new ArrayList<>();

    private String typeFilter = "ALL";   // ALL, STRAY, MISSING

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        bindViews();
        setGreeting();
        loadSampleData();
        setupRecycler();
        setupChips();
        setupSearch();
        setupBottomNav();
    }

    private void bindViews() {
        tvGreeting = findViewById(R.id.tvGreeting);
        tvUserName = findViewById(R.id.tvUserName);
        chipAll = findViewById(R.id.chipAll);
        chipStray = findViewById(R.id.chipStray);
        chipMissing = findViewById(R.id.chipMissing);
        etSearch = findViewById(R.id.etSearch);
        rvReports = findViewById(R.id.rvReports);
    }

    private void setGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) tvGreeting.setText("Good morning,");
        else if (hour < 18) tvGreeting.setText("Good afternoon,");
        else tvGreeting.setText("Good evening,");

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getEmail() != null) {
            tvUserName.setText(user.getEmail().split("@")[0] + " 👋");
        }
    }

    private void loadSampleData() {
        // new Pet(petId, petName, breed, age, gender, imageUrl, status, favorite)
        allPets.add(new Pet("1", "Buddy", "Golden Retriever", "2 yrs", "Male", null, "STRAY", false));
        allPets.add(new Pet("2", "Whiskers", "Persian", "3 yrs", "Female", null, "MISSING", false));
        allPets.add(new Pet("3", "Coco", "Shih Tzu", "1 yr", "Male", null, "MISSING", false));
        allPets.add(new Pet("4", "Tiger", "Puspin", "4 yrs", "Male", null, "STRAY", false));
        allPets.add(new Pet("5", "Max", "Labrador Mix", "5 yrs", "Male", null, "STRAY", false));
    }

    private void setupRecycler() {
        adapter = new PetAdapter(shownPets);
        rvReports.setLayoutManager(new LinearLayoutManager(this));
        rvReports.setAdapter(adapter);
        applyFilters();
    }

    private void setupChips() {
        chipAll.setOnClickListener(v -> selectChip("ALL"));
        chipStray.setOnClickListener(v -> selectChip("STRAY"));
        chipMissing.setOnClickListener(v -> selectChip("MISSING"));
    }

    private void selectChip(String filter) {
        typeFilter = filter;
        styleChip(chipAll, false);
        styleChip(chipStray, false);
        styleChip(chipMissing, false);
        if (filter.equals("ALL")) styleChip(chipAll, true);
        else if (filter.equals("STRAY")) styleChip(chipStray, true);
        else styleChip(chipMissing, true);
        applyFilters();
    }

    private void styleChip(TextView chip, boolean selected) {
        if (selected) {
            chip.setBackgroundResource(R.drawable.bg_chip_selected);
            chip.setTextColor(0xFFFFFFFF);
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip_unselected);
            chip.setTextColor(0xFF5A5A6E);
        }
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { applyFilters(); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void applyFilters() {
        String query = etSearch.getText().toString().trim().toLowerCase();
        shownPets.clear();

        for (Pet p : allPets) {
            boolean matchesType = typeFilter.equals("ALL")
                    || typeFilter.equalsIgnoreCase(p.getStatus());
            boolean matchesSearch = query.isEmpty()
                    || (p.getPetName() != null && p.getPetName().toLowerCase().contains(query))
                    || (p.getBreed() != null && p.getBreed().toLowerCase().contains(query));
            if (matchesType && matchesSearch) shownPets.add(p);
        }
        adapter.notifyDataSetChanged();
    }

    private void setupBottomNav() {
        findViewById(R.id.navProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        findViewById(R.id.fabReport).setOnClickListener(v ->
                startActivity(new Intent(this, ReportActivity.class)));

        findViewById(R.id.navMap).setOnClickListener(v -> comingSoon("Map"));
        findViewById(R.id.navAlerts).setOnClickListener(v -> comingSoon("Alerts"));
    }

    private void comingSoon(String label) {
        Toast.makeText(this, label + " — coming soon", Toast.LENGTH_SHORT).show();
    }
}