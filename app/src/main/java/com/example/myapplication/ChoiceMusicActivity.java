package com.example.myapplication;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.File;
import java.io.IOException;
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
            for (int i = 2; i < jsonArrayU.length(); i++) {
                list.add(jsonArrayL.getString(i));
                URIs.add(jsonArrayU.getString(i));
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

    }

    ActivityResultLauncher<Intent> launcher;
    void openMusicPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.setType("audio/*");

        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        launcher.launch(intent);
    }

    String getFileName(Context context, Uri uri) {
        String result = null;

        if ("content".equals(uri.getScheme())) {

            try (Cursor cursor = context.getContentResolver().query(uri, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);

                    if (idx != -1) {
                        result = cursor.getString(idx);
                    }
                }
            }
        }

        if (result == null) {
            result = uri.getLastPathSegment();
        }

        return result;
    }

    ImageView but_ok, but_plus;

    Button butL;
    MediaPlayer mp;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.choice_music_layout);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.choice_music_layout), (v, insets) -> { Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent MyIntent = getIntent();

        list = new ArrayList<>();
        URIs = new ArrayList<>();
        list.add("Без музыки");
        URIs.add("None");
        list.add("Default");
        URIs.add("android.resource://" + getPackageName() + "/" + R.raw.music);

        try {
            loadLists();
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        adapter = new MusicsListAdapter(list, URIs);
        adapter.selectedPosition = MyIntent.getIntExtra("pos", 0);
        recyclerView = findViewById(R.id.recyclerMusics);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        launcher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();

                Uri musicUri = data.getData();

                getContentResolver().takePersistableUriPermission(musicUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);

                adapter.addItem(getFileName(this, musicUri), musicUri.toString());
                Log.d("S", musicUri.toString());
            }
        });

        but_plus = findViewById(R.id.but_plus);

        but_plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openMusicPicker();
            }
        });

        but_ok = findViewById(R.id.imageView_OK);

        but_ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent result = new Intent();
                result.putExtra("result", adapter.URIs.get(adapter.selectedPosition));
                result.putExtra("pos", adapter.selectedPosition);
                setResult(Activity.RESULT_OK, result);

                finish();
            }
        });

        mp = new MediaPlayer();
        butL = findViewById(R.id.buttonListen);

        butL.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (adapter.selectedPosition != 0) {
                    if (mp.isPlaying()){
                        mp.stop();
                        mp.reset();
                    }

                    try {
                        mp.setDataSource(ChoiceMusicActivity.this, Uri.parse(adapter.URIs.get(adapter.selectedPosition)));
                        mp.setLooping(true);
                        mp.prepare();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }

                    mp.start();
                }
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        saveLists();

        if (mp != null) {
            mp.stop();
            mp = null;
        }
    }
}
