package com.example.myapplication;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.File;
import java.util.ArrayList;


public class MainActivity extends AppCompatActivity implements SwipeCallBack {
    public void getArrayStringInService (Context context, ArrayList<String> stringArrayList, ArrayList<String> timesList, ArrayList<String> musics) {
        Intent serviceIntent = new Intent(context, TimerService.class);
        serviceIntent.setAction("SET_LIST");
        serviceIntent.putStringArrayListExtra("ARRAY_LIST_REMIND", stringArrayList);
        serviceIntent.putStringArrayListExtra("ARRAY_LIST_TIMES", timesList);
        serviceIntent.putStringArrayListExtra("ARRAY_LIST_MUSICS", musics);
        ContextCompat.startForegroundService(context, serviceIntent);
    }
    public void getFlagInService (Context context, boolean flag) {
        Intent serviceIntent = new Intent(context, TimerService.class);
        serviceIntent.setAction("SET_FLAG");
        serviceIntent.putExtra("flag", flag);
        ContextCompat.startForegroundService(context, serviceIntent);
    }
    public void saveRemind (ArrayList<String> remind, ArrayList<String> times, ArrayList<String> musics) {
        SharedPreferences preferencesR, preferencesT, preferencesM;
        preferencesR = getSharedPreferences("SaveRemind", MODE_PRIVATE);
        preferencesT = getSharedPreferences("SaveTimes", MODE_PRIVATE);
        preferencesM = getSharedPreferences("SaveMusics", MODE_PRIVATE);

        JSONArray jsonArray = new JSONArray();
        for (String rem : remind) {
            jsonArray.put(rem);
        }
        preferencesR.edit().putString("remind", jsonArray.toString()).apply();

        JSONArray jsonArrayT = new JSONArray();
        for (String rem : times) {
            jsonArrayT.put(rem);
        }
        preferencesT.edit().putString("times", jsonArrayT.toString()).apply();

        JSONArray jsonArrayM = new JSONArray();
        for (String rem : musics) {
            jsonArrayM.put(rem);
        }
        preferencesM.edit().putString("musics", jsonArrayM.toString()).apply();
    }
    ImageView but_plus, but_settings;
    MyAdapter adapter;
    ArrayList<String> remindList = new ArrayList<>();
    ArrayList<String> timesList = new ArrayList<>();
    ArrayList<String> musicsList = new ArrayList<>();
    RecyclerView recyclerView;
    Button dop_but;
    SharedPreferences prefsR, prefsT, prefsS, prefsM, saveSettings;
    boolean flag = false;

    Intent otherActivity;

    ImageView imageView;
    int brights;

    public boolean checkStopServiceForResult() {
        boolean a = true;
        for (int i = 0; i < timesList.size(); i++) {
            if (!timesList.get(i).equals("0")) {
                a = false;
                break;
            }
        }

        return a;
    }

    ActivityResultLauncher<Intent> settingsLauncher;

    GestureDetector gestureDetector;

    @Override
    public void onSwipeRight() {
        startActivity(otherActivity);
    }
    @Override
    public void onSwipeLeft() {
        Intent settingsActivity = new Intent(MainActivity.this, SettingsActivity.class);
        settingsLauncher.launch(settingsActivity);
    }
    @Override
    public void onSwipeUp() {
        Log.d("L", "Up");
    }
    @Override
    public void onSwipeDown() {
        Log.d("L", "Down");
    }

    public int MODE_CREATE_REMIND = 0;
    public int MODE_RECHANGE_REMIND = 1;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> { Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        1001
                );
            }
        }

        recyclerView = findViewById(R.id.recycler);

        adapter = new MyAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        prefsS = getSharedPreferences("SaveService", MODE_PRIVATE);
        flag = prefsS.getBoolean("ServiceFlag", false);

        Intent getInt = getIntent();
        if (getInt.getBooleanExtra("flag", false)) {
            remindList = getInt.getStringArrayListExtra("reminds");
            timesList = getInt.getStringArrayListExtra("times");
            musicsList = getInt.getStringArrayListExtra("musics");

            saveRemind(remindList, timesList, musicsList);

            flag = !getInt.getBooleanExtra("a", false);
            Log.d("FLAg", "flag:"+flag);
            if (flag) {
                getArrayStringInService(this, remindList, timesList, musicsList);
                getFlagInService(this, true);
            }
        }
        else {
            prefsR = getSharedPreferences("SaveRemind", MODE_PRIVATE);
            prefsT = getSharedPreferences("SaveTimes", MODE_PRIVATE);
            prefsM = getSharedPreferences("SaveMusics", MODE_PRIVATE);

            String json = prefsR.getString("remind", "[]");
            String jsonT = prefsT.getString("times", "[]");
            String jsonM = prefsM.getString("musics", "[]");
            try {
                JSONArray jsonArray = new JSONArray(json);
                JSONArray jsonArrayT = new JSONArray(jsonT);
                JSONArray jsonArrayM = new JSONArray(jsonM);
                for (int i = 0; i < jsonArray.length(); i++) {
                    remindList.add(jsonArray.getString(i));
                    timesList.add(jsonArrayT.getString(i));
                    musicsList.add(jsonArrayM.getString(i));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.d("a", "stop sr: "+!checkStopServiceForResult());
            if (!checkStopServiceForResult()) {
                getArrayStringInService(this, remindList, timesList, musicsList);
                getFlagInService(this, true);
            }
        }

        imageView = findViewById(R.id.imageViewBackground);

        saveSettings = getSharedPreferences("Settings", MODE_PRIVATE);

        String s = saveSettings.getString("URI", "");
        if (!s.isEmpty()) {
            Uri uri = Uri.parse(s);
            imageView.setImageURI(uri);
        }

        brights = saveSettings.getInt("BRIGHTS", 255);
        imageView.setImageAlpha(brights);

        adapter.setReminds(remindList, timesList, musicsList);
        but_plus = findViewById(R.id.but_plus);
        dop_but = findViewById(R.id.dop_but);

        ActivityResultLauncher<Intent> launcherRemind = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    int mode = data.getIntExtra("mode", 0);

                    if (mode == MODE_CREATE_REMIND) {
                        String name = data.getStringExtra("name");

                        boolean withNotify = data.getBooleanExtra("withNotify", false);
                        if (!withNotify) {
                            adapter.addRemind(name, "0", "false");

                            if (flag) {
                                getArrayStringInService(MainActivity.this, adapter.remind, adapter.times, adapter.musics);
                            }

                            Toast.makeText(MainActivity.this, "Без уведомления", Toast.LENGTH_SHORT).show();
                        }
                        else {
                            String time = data.getStringExtra("time");
                            String music = data.getStringExtra("music");

                            adapter.addRemind(name, time, music);

                            getArrayStringInService(MainActivity.this, adapter.remind, adapter.times, adapter.musics);
                            getFlagInService(MainActivity.this, true);
                            flag = true;

                            Toast.makeText(MainActivity.this, "Напоминание на " + adapter.times.get(adapter.times.size() - 1), Toast.LENGTH_SHORT).show();
                        }
                    }
                    else if (mode == MODE_RECHANGE_REMIND) {
                        String name = data.getStringExtra("name");
                        int pos = data.getIntExtra("pos", 0);

                        adapter.remind.set(pos, name);

                        boolean withNotify = data.getBooleanExtra("withNotify", false);
                        if (!withNotify) {
                            adapter.times.set(pos, "0");
                            if (flag) {
                                getArrayStringInService(MainActivity.this, adapter.remind, adapter.times, adapter.musics);
                            }

                            Toast.makeText(MainActivity.this, "Без уведомления", Toast.LENGTH_SHORT).show();
                        }
                        else {
                            String time = data.getStringExtra("time");
                            String music = data.getStringExtra("music");

                            adapter.times.set(pos, time);
                            adapter.musics.set(pos, music);
                            getArrayStringInService(MainActivity.this, adapter.remind, adapter.times, adapter.musics);
                            getFlagInService(MainActivity.this, true);
                            flag = true;

                            Toast.makeText(MainActivity.this, "Напоминание на " + adapter.times.get(pos), Toast.LENGTH_SHORT).show();
                        }

                        adapter.notifyDataSetChanged();
                    }
                }
            }
        });

        adapter.setOnItemClickListener(new MyAdapter.OnItemClickListener() {
            @Override
            public void onRemindClick(String remind, String time, String music, int pos) {
                Intent intent = new Intent(MainActivity.this, NewRemindActivity.class);
                intent.putExtra("mode", MODE_RECHANGE_REMIND);
                intent.putExtra("pos", pos);
                intent.putExtra("remind", remind);
                intent.putExtra("time", time);
                intent.putExtra("music", music);

                launcherRemind.launch(intent);
            }
            @Override
            public void onDeleteClick(int pos) {
                adapter.RemoveRemind(pos);
                for (String str : adapter.times) {
                    if (!str.equals("0")) {
                        getArrayStringInService(MainActivity.this, adapter.remind, adapter.times, adapter.musics);
                        flag = true;
                        return;
                    }
                }
                if (flag) {
                    Intent serviceIntent = new Intent(MainActivity.this, TimerService.class);
                    stopService(serviceIntent);
                    flag = false;
                }
            }
        });

        but_plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, NewRemindActivity.class);
                intent.putExtra("mode", MODE_CREATE_REMIND);

                launcherRemind.launch(intent);
            }
        });

        otherActivity = new Intent(MainActivity.this, OtherActivity.class);
        dop_but.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(otherActivity);
            }
        });

        but_settings = findViewById(R.id.but_settings);

        settingsLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == MainActivity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    String u = data.getStringExtra("URI");
                    if (u != null) {
                        Uri uri = Uri.parse(u);
                        imageView.setImageURI(uri);
                    }

                    brights = data.getIntExtra("BRIGHTS_IMAGE", brights);
                    imageView.setImageAlpha(brights);
                }
            }
        });

        but_settings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent settingsActivity = new Intent(MainActivity.this, SettingsActivity.class);
                settingsLauncher.launch(settingsActivity);
            }
        });

        gestureDetector = new GestureDetector(this, new MyGestureListener(this));

        recyclerView.addOnItemTouchListener(new RecyclerView.OnItemTouchListener() {
            @Override
            public boolean onInterceptTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
                gestureDetector.onTouchEvent(e);
                return false;
            }

            @Override
            public void onTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {

            }

            @Override
            public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {

            }
        });
    }


    @Override
    public void onStop() {
        super.onStop();

        saveRemind(adapter.remind, adapter.times, adapter.musics);
        prefsS.edit().putBoolean("ServiceFlag", flag).apply();
        Log.d("f", "FLAGSTOP"+flag);
        if (flag) {
            if (!checkStopServiceForResult()) {
                getFlagInService(this, false);
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        saveRemind(adapter.remind, adapter.times, adapter.musics);
        prefsS.edit().putBoolean("ServiceFlag", flag).apply();

        if (flag) {
            if (!checkStopServiceForResult()) {
                getFlagInService(this, false);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d("FLAg", "Rflag:"+flag);

        if (flag) {
            if (!checkStopServiceForResult()) {
                getFlagInService(this, true);
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        saveRemind(adapter.remind, adapter.times, adapter.musics);
        prefsS.edit().putBoolean("ServiceFlag", flag).apply();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 1001) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(this, "Разрешение получено", Toast.LENGTH_SHORT).show();

            } else {
                Toast.makeText(this, "Разрешение отклонено", Toast.LENGTH_SHORT).show();
            }
        }
    }
}