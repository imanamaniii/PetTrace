package com.example.pettrace.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import com.example.pettrace.R;


import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> {

            startActivity(
                    new Intent(
                            SplashActivity.this,
                            LoginActivity.class
                    )
            );

            finish();

        }, 3500); // 2.5 seconds
    }
}