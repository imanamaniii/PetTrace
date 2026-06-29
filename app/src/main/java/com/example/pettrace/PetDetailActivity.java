package com.example.pettrace.activities;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.pettrace.R;

public class PetDetailActivity extends AppCompatActivity {

    private ImageView imgPet, imgHeart;
    private TextView txtPetName, txtBreedAge, txtGender, txtStatus, txtBack;

    private String petId;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_detail);

        initViews();
        loadDataFromIntent();
    }

    private void initViews() {
        imgPet      = findViewById(R.id.imgPetDetail);
        imgHeart    = findViewById(R.id.imgHeartDetail);
        txtPetName  = findViewById(R.id.txtPetNameDetail);
        txtBreedAge = findViewById(R.id.txtBreedAgeDetail);
        txtGender   = findViewById(R.id.txtGenderDetail);
        txtStatus   = findViewById(R.id.txtStatusDetail);
        txtBack     = findViewById(R.id.txtBack);

        // Back button
        txtBack.setOnClickListener(v -> finish());

        // Heart toggle
        imgHeart.setOnClickListener(v -> {
            isFavorite = !isFavorite;
            imgHeart.setImageResource(
                    isFavorite ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline
            );
            Toast.makeText(this,
                    isFavorite ? "Added to favorites" : "Removed from favorites",
                    Toast.LENGTH_SHORT).show();
        });
    }

    private void loadDataFromIntent() {
        petId              = getIntent().getStringExtra("petId");
        String petName     = getIntent().getStringExtra("petName");
        String breed       = getIntent().getStringExtra("breed");
        String age         = getIntent().getStringExtra("age");
        String gender      = getIntent().getStringExtra("gender");
        String status      = getIntent().getStringExtra("status");
        String imageUrl    = getIntent().getStringExtra("imageUrl");

        txtPetName.setText(petName);
        txtBreedAge.setText(breed + " • " + age);
        txtGender.setText(gender);
        txtStatus.setText(status);

        // Status chip color
        if ("Available".equalsIgnoreCase(status)) {
            txtStatus.setBackgroundResource(R.drawable.chip_status_available);
            txtStatus.setTextColor(getColor(android.R.color.holo_green_dark));
        } else if ("Missing".equalsIgnoreCase(status)) {
            txtStatus.setBackgroundResource(R.drawable.chip_status_missing);
            txtStatus.setTextColor(getColor(android.R.color.holo_orange_dark));
        }

        // Load image
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_paw_placeholder)
                    .into(imgPet);
        } else {
            imgPet.setImageResource(R.drawable.ic_paw_placeholder);
        }
    }
}