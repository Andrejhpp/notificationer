package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;


public class OtherActivity extends AppCompatActivity {
    ImageView but_back;
    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate (Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.other_activity_layout);

        but_back = findViewById(R.id.but_back);
        bottomNavigationView = findViewById(R.id.bottom);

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
















