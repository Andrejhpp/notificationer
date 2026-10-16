package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SettingsActivity extends AppCompatActivity implements SwipeCallBack {
    ImageView but_back;
    EditText timeShooze;
    SharedPreferences saveSettings;
    Button but_file, but_del_file;
    SeekBar seekBar;
    SwitchCompat switchAlert;

    ActivityResultLauncher<Intent> imagePickerLaunch;

    int last_time;

    GestureDetector gestureDetector;

    @Override
    public void onSwipeRight() {
        back();
    }
    @Override
    public void onSwipeLeft() {
        back();
    }
    @Override
    public void onSwipeUp() {
        Log.d("L", "Up");
    }
    @Override
    public void onSwipeDown() {
        Log.d("L", "Down");
    }

    void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.setType("image/*");

        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        imagePickerLaunch.launch(intent);
    }

    void back() {
        if (!timeShooze.getText().toString().isEmpty()) {
            if (Integer.parseInt(timeShooze.getText().toString()) != last_time) {
                saveSettings.edit().putInt("timeShooze", Integer.parseInt(timeShooze.getText().toString())).apply();
                Intent serviceIntent = new Intent(SettingsActivity.this, TimerService.class);

                serviceIntent.setAction("SET_SHOOZE_TIME");
                serviceIntent.putExtra("time", Integer.parseInt(timeShooze.getText().toString()));
                ContextCompat.startForegroundService(SettingsActivity.this, serviceIntent);
            }
        }

        saveSettings.edit().putInt("BRIGHTS", seekBar.getProgress()).apply();
        saveSettings.edit().putBoolean("switchAlert", switchAlert.isChecked()).apply();

        Intent activityIntent = new Intent(SettingsActivity.this, MainActivity.class);
        activityIntent.putExtra("BRIGHTS_IMAGE", seekBar.getProgress());

        setResult(MainActivity.RESULT_OK, activityIntent);

        finish();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings_layout);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.settings_layout), (v, insets) -> { Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        timeShooze = findViewById(R.id.timeShooze);
        seekBar = findViewById(R.id.brightSeekBar);
        but_back = findViewById(R.id.but_back);
        switchAlert = findViewById(R.id.AlertSwitch);

        saveSettings = getSharedPreferences("Settings", MODE_PRIVATE);
        last_time = saveSettings.getInt("timeShooze", 10);
        timeShooze.setText(String.valueOf(last_time));
        seekBar.setProgress(saveSettings.getInt("BRIGHTS", 10));
        switchAlert.setChecked(saveSettings.getBoolean("switchAlert", false));

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                back();
            }
        });

        but_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                back();
            }
        });

        imagePickerLaunch = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();

                if (data != null) {
                    Uri imageUri = data.getData();
                    Log.d("d", "OK");
                    getContentResolver().takePersistableUriPermission(imageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);

                    saveSettings.edit().putString("URI", imageUri.toString()).apply();

                    Intent activityIntent = new Intent(this, MainActivity.class);
                    activityIntent.putExtra("URI", imageUri.toString());

                    setResult(RESULT_OK, activityIntent);

                    finish();
                }
            }
        });

        but_file = findViewById(R.id.but_file);
        but_file.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openImagePicker();
            }
        });

        but_del_file = findViewById(R.id.but_del_file);
        but_del_file.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveSettings.edit().putString("URI", "").apply();

                Intent activityIntent = new Intent(SettingsActivity.this, MainActivity.class);
                activityIntent.putExtra("URI", "");

                setResult(RESULT_OK, activityIntent);

                finish();

            }
        });

        ScrollView scrollView = findViewById(R.id.scrollView);

        gestureDetector = new GestureDetector(this, new MyGestureListener(this));

        scrollView.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            return false;
        } );
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}
























