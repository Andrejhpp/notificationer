package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;

public class ChoiceMusicActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    MusicsListAdapter adapter;

    ArrayList<String> list, URIs;

    private void saveLists() {
        SharedPreferences preferencesL = getSharedPreferences("MUSIC_LIST", MODE_PRIVATE);

        JSONArray jsonList = new JSONArray();
        for (String s : adapter.items) {
            jsonList.put(s);
        }
        preferencesL.edit().putString("list", jsonList.toString()).apply();

        JSONArray jsonUri = new JSONArray();
        for (String s : adapter.URIs){
            jsonUri.put(s);
        }
        preferencesL.edit().putString("URIs", jsonUri.toString()).apply();
    }

    private void loadLists() throws JSONException {
        SharedPreferences preferencesL = getSharedPreferences("MUSIC_LIST", MODE_PRIVATE);

        String jsonList = preferencesL.getString("list", "[]");
        String jsonUri = preferencesL.getString("URIs", "[]");

        try {
            JSONArray jsonArrayL = new JSONArray(jsonList);
            JSONArray jsonArrayU = new JSONArray(jsonUri);
            for (int i = 0; i < jsonArrayU.length(); i++) {
                list.add(jsonArrayL.getString(i));
                URIs.add(jsonArrayU.getString(i));
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

    }

    ImageView but_ok;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.choice_music_layout);

        list = new ArrayList<>();
        URIs = new ArrayList<>();

        try {
            loadLists();
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        adapter = new MusicsListAdapter(list, URIs);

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

    @Override
    public void onDestroy() {
        super.onDestroy();

        saveLists();
    }
}
