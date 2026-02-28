package com.example.myapplication;

import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;


public class OtherActivity extends AppCompatActivity {
    ImageView but_back;
    ImageView background;
    BottomNavigationView bottomNavigationView;
    SharedPreferences settingsPref;

    public void switchFragment(Fragment fragment, int menuItemId) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frameLayout, fragment)
                .addToBackStack(null)
                .commit();

        bottomNavigationView.setSelectedItemId(menuItemId);
    }

    public void back() {
        finish();
    }

    @Override
    protected void onCreate (Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.other_activity_layout);

        but_back = findViewById(R.id.but_back);
        bottomNavigationView = findViewById(R.id.bottom);
        background = findViewById(R.id.imageView);

        settingsPref = getSharedPreferences("Settings", MODE_PRIVATE);
        String uri = settingsPref.getString("URI", "");
        if (!uri.isEmpty()) {
            background.setImageURI(Uri.parse(uri));
        }

        int brights = settingsPref.getInt("BRIGHTS", 255);
        background.setImageAlpha(brights);

        but_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        getSupportFragmentManager().beginTransaction().replace(R.id.frameLayout, new TextsFragment()).commit();
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_texts) {
                getSupportFragmentManager().beginTransaction().replace(R.id.frameLayout, new TextsFragment()).commit();
            }
            else if (item.getItemId() == R.id.nav_lists) {
                getSupportFragmentManager().beginTransaction().replace(R.id.frameLayout, new ListsFragment()).commit();
            }

            return true;
        });
    }
}
















