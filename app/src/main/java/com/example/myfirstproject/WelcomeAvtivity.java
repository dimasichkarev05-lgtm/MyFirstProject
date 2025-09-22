package com.example.myfirstproject;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
public class WelcomeAvtivity extends AppCompatActivity {
    Button btStart;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        btStart = findViewById(R.id.btStart);
        btStart.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeAvtivity.this,
                    ModeActivity.class);
            startActivity(intent);
        });
    }
}
