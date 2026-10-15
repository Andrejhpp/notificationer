package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class remindActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setShowWhenLocked(true);
        setTurnScreenOn(true);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        setContentView(R.layout.remind_layout);

        Intent intent = getIntent();
        String remind = intent.getStringExtra("remind");

        TextView textView = findViewById(R.id.textViewRemind);
        textView.setText(remind);

        Button shooze = findViewById(R.id.but_shooze);
        shooze.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent serviceIntent = new Intent(remindActivity.this, TimerService.class);
                serviceIntent.setAction("SHOOZE_MUSIC");
                ContextCompat.startForegroundService(remindActivity.this, serviceIntent);

                finish();
            }
        });

        Button stop = findViewById(R.id.but_stop);
        stop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent serviceIntent = new Intent(remindActivity.this, TimerService.class);
                serviceIntent.setAction("STOP_MUSIC");
                ContextCompat.startForegroundService(remindActivity.this, serviceIntent);

                finish();
            }
        });
    }
}
