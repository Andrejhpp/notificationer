package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ChoiceMusicActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    MusicsListAdapter adapter;

    ArrayList<String> list;

    ImageView but_ok;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.choice_music_layout);

        list = new ArrayList<>();
        list.add("MUSIC1");
        list.add("MUSIC2");

        adapter = new MusicsListAdapter(list);

        recyclerView = findViewById(R.id.recyclerMusics);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        but_ok = findViewById(R.id.imageView_OK);

        but_ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent result = new Intent();
                result.putExtra("result", list.get(adapter.selectedPosition));
                setResult(Activity.RESULT_OK, result);

                finish();
            }
        });
    }
}
