package com.example.myfirstproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
public class ModeActivity extends AppCompatActivity {
    Button btnSaveMode, btnNoSaveMode, btnTimerMode;

    @Override
    protected void onCreate (Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mode);

        btnSaveMode = findViewById(R.id.btnSaveMode);
        btnNoSaveMode = findViewById(R.id.btnNoSaveMode);
        btnTimerMode = findViewById(R.id.btnTimerMode);

        btnSaveMode.setOnClickListener(v -> {
            Intent intent = new Intent(ModeActivity.this, MainActivity.class);
            intent.putExtra("MODE","SAVE");
            startActivity(intent);
        });

        btnNoSaveMode.setOnClickListener(v -> {
            Intent intent = new Intent(ModeActivity.this, MainActivity.class);
            intent.putExtra("MODE", "NOSAVE");
            startActivity(intent);
        });

        btnTimerMode.setOnClickListener(v -> {
            Intent intent = new Intent(ModeActivity.this, MainActivity.class);
            intent.putExtra("MODE", "TIMER");
            startActivity(intent);
        });
    }
}
