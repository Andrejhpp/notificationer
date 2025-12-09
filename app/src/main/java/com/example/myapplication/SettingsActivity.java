package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class SettingsActivity extends AppCompatActivity {
    ImageView but_back;
    EditText timeShooze;
    SharedPreferences saveSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings_layout);

        timeShooze = findViewById(R.id.timeShooze);

        saveSettings = getSharedPreferences("Settings", MODE_PRIVATE);
        timeShooze.setText(String.valueOf(saveSettings.getInt("timeShooze", 10)));

        but_back = findViewById(R.id.but_back);

        but_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (!timeShooze.getText().toString().isEmpty()) {
            saveSettings.edit().putInt("timeShooze", Integer.parseInt(timeShooze.getText().toString())).apply();
            Intent serviceIntent = new Intent(this, TimerService.class);

            serviceIntent.setAction("SET_SHOOZE_TIME");
            serviceIntent.putExtra("time", Integer.parseInt(timeShooze.getText().toString()));
            ContextCompat.startForegroundService(this, serviceIntent);
        }

    }
}
