package com.example.pettrace.activities;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.pettrace.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class ReportActivity extends AppCompatActivity {

    private ImageView ivBack, ivPhoto;
    private TextView tvPhotoTitle, tvPhotoSub, tvGpsTitle, tvGpsSub, btnFetchGps;
    private LinearLayout cardPhoto, cardStray, cardMissing, cardDog, cardCat, cardBird, cardOther;
    private Button btnContinue;

    private ActivityResultLauncher<Void> cameraLauncher;

    private boolean photoTaken = false;
    private boolean gpsFetched = false;
    private String selectedReportType = null;   // STRAY / MISSING
    private String selectedAnimal = null;        // Dog / Cat / Bird / Other
    private double gpsLat = 0, gpsLng = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        bindViews();
        setupCamera();
        setupListeners();
    }

    private void bindViews() {
        ivBack = findViewById(R.id.ivBack);
        ivPhoto = findViewById(R.id.ivPhoto);
        tvPhotoTitle = findViewById(R.id.tvPhotoTitle);
        tvPhotoSub = findViewById(R.id.tvPhotoSub);
        tvGpsTitle = findViewById(R.id.tvGpsTitle);
        tvGpsSub = findViewById(R.id.tvGpsSub);
        btnFetchGps = findViewById(R.id.btnFetchGps);
        cardPhoto = findViewById(R.id.cardPhoto);
        cardStray = findViewById(R.id.cardStray);
        cardMissing = findViewById(R.id.cardMissing);
        cardDog = findViewById(R.id.cardDog);
        cardCat = findViewById(R.id.cardCat);
        cardBird = findViewById(R.id.cardBird);
        cardOther = findViewById(R.id.cardOther);
        btnContinue = findViewById(R.id.btnContinue);
    }

    private void setupCamera() {
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicturePreview(),
                (Bitmap bitmap) -> {
                    if (bitmap != null) {
                        ivPhoto.setImageBitmap(bitmap);
                        ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        tvPhotoTitle.setText("Photo captured ✓");
                        tvPhotoSub.setVisibility(View.GONE);
                        photoTaken = true;
                    }
                });
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());
        cardPhoto.setOnClickListener(v -> cameraLauncher.launch(null));

        cardStray.setOnClickListener(v -> selectReportType("STRAY"));
        cardMissing.setOnClickListener(v -> selectReportType("MISSING"));

        cardDog.setOnClickListener(v -> selectAnimal("Dog", cardDog));
        cardCat.setOnClickListener(v -> selectAnimal("Cat", cardCat));
        cardBird.setOnClickListener(v -> selectAnimal("Bird", cardBird));
        cardOther.setOnClickListener(v -> selectAnimal("Other", cardOther));

        btnFetchGps.setOnClickListener(v -> fetchGps());
        btnContinue.setOnClickListener(v -> submit());
    }

    private void selectReportType(String type) {
        selectedReportType = type;
        cardStray.setBackgroundResource(type.equals("STRAY")
                ? R.drawable.bg_option_selected : R.drawable.bg_option_unselected);
        cardMissing.setBackgroundResource(type.equals("MISSING")
                ? R.drawable.bg_option_selected : R.drawable.bg_option_unselected);
    }

    private void selectAnimal(String animal, LinearLayout selected) {
        selectedAnimal = animal;
        cardDog.setBackgroundResource(R.drawable.bg_option_unselected);
        cardCat.setBackgroundResource(R.drawable.bg_option_unselected);
        cardBird.setBackgroundResource(R.drawable.bg_option_unselected);
        cardOther.setBackgroundResource(R.drawable.bg_option_unselected);
        selected.setBackgroundResource(R.drawable.bg_option_selected);
    }

    private void fetchGps() {
        // Placeholder coordinates so the flow works without location permissions.
        // For real GPS: request ACCESS_FINE_LOCATION, then use LocationManager
        // or FusedLocationProviderClient to get the device's last known location.
        gpsLat = 3.1390;
        gpsLng = 101.6869;
        gpsFetched = true;
        tvGpsTitle.setText("Location fetched");
        tvGpsSub.setText(gpsLat + ", " + gpsLng);
    }

    private void submit() {
        if (!photoTaken) { toast("Please add a photo first"); return; }
        if (selectedReportType == null) { toast("Choose a report type"); return; }
        if (selectedAnimal == null) { toast("Choose an animal type"); return; }
        if (!gpsFetched) { toast("Fetch the GPS location"); return; }

        saveReport();
    }

    private void saveReport() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        DatabaseReference reportsRef = FirebaseDatabase.getInstance().getReference("reports");
        String id = reportsRef.push().getKey();

        Map<String, Object> report = new HashMap<>();
        report.put("type", selectedReportType);
        report.put("animal", selectedAnimal);
        report.put("lat", gpsLat);
        report.put("lng", gpsLng);
        report.put("status", "open");
        report.put("reporterUid", user != null ? user.getUid() : "anonymous");
        report.put("timestamp", System.currentTimeMillis());

        if (id == null) { toast("Could not create report"); return; }

        btnContinue.setEnabled(false);
        reportsRef.child(id).setValue(report).addOnCompleteListener(task -> {
            btnContinue.setEnabled(true);
            if (task.isSuccessful()) {
                toast("Report submitted!");
                finish();
                // Next step would open a "Details" screen to add name, breed, photo upload, etc.
            } else {
                toast("Error: " + task.getException().getMessage());
            }
        });
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}