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
    ConstraintLayout ll;
    MyAdapter adapter;
    ArrayList<String> remindList = new ArrayList<>();
    ArrayList<String> timesList = new ArrayList<>();
    ArrayList<String> musicsList = new ArrayList<>();
    RecyclerView recyclerView;
    Button cancel_but, create_but, dop_but, choice_music;
    EditText editText, editTextHour, editTextMinute;
    //Chip chip_music;
    SharedPreferences prefsR, prefsT, prefsS, prefsM, saveSettings;
    boolean flag = false;

    Intent otherActivity;

    ImageView imageView;
    int brights;

    String valueUri;
    int posUri = 0;
    String LocalUriMusic;

    TextView textMusic;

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

        ll = findViewById(R.id.main);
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

        View otherLayout = getLayoutInflater().inflate(R.layout.plus_layout, null);
        cancel_but = otherLayout.findViewById(R.id.cancel_button);
        create_but = otherLayout.findViewById(R.id.create_button);
        editText = otherLayout.findViewById(R.id.editText);
        editTextHour = otherLayout.findViewById(R.id.editTextHour);
        editTextMinute = otherLayout.findViewById(R.id.editTextMinute);
        choice_music = otherLayout.findViewById(R.id.choice_music);
        textMusic = otherLayout.findViewById(R.id.textMusic);

        valueUri = "None";
        LocalUriMusic = valueUri + "<" + posUri;

        ActivityResultLauncher<Intent> launcher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    valueUri = data.getStringExtra("result");

                    File f = new File("" + valueUri);
                    if (f.getName().equals("None")) {
                        textMusic.setText("Без музыки");
                    } else if (f.getName().equals("2131755008")) {
                        textMusic.setText("Default");
                    } else {
                        textMusic.setText(getFileName(this, Uri.parse(valueUri)));
                    }

                    posUri = data.getIntExtra("pos", 0);
                    LocalUriMusic = valueUri + "<" + posUri;
                }
            }
        });

        adapter.setOnItemClickListener(new MyAdapter.OnItemClickListener() {
            @Override
            public void onRemindClick(String remind, String time, String music, int pos) {
                setContentView(otherLayout); editText.setText(remind);
                if (!time.equals("0")) {
                    String[] nums = time.split(":");
                    editTextHour.setText(nums[0].toString());
                    editTextMinute.setText(nums[1].toString());
                }
                Log.d("M", "music: "+music);
                if (!music.equals("false")) {
                    LocalUriMusic = music;
                    String[] v = LocalUriMusic.split("<");
                    valueUri = v[0];
                    File f = new File(v[0]);
                    if (f.getName().equals("None")) {
                        textMusic.setText("Без музыки");
                    } else if (f.getName().equals("2131755008")) {
                        textMusic.setText("Default");
                    } else {
                        textMusic.setText(getFileName(MainActivity.this, Uri.parse(v[0])));
                    }
                }
                else {
                    textMusic.setText("Без музыки");
                }

                create_but.setText("Сохранить");
                create_but.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        adapter.remind.set(pos, editText.getText().toString());
                        if (!(editTextMinute.getText().toString().isEmpty() && editTextHour.getText().toString().isEmpty())) {
                            if (editTextHour.getText().toString().isEmpty() || Integer.parseInt(editTextHour.getText().toString()) >= 24 || Integer.parseInt(editTextHour.getText().toString()) < 0 || editTextHour.getText().toString().length() > 2 || editTextMinute.getText().toString().length() > 2) {
                                Toast.makeText(MainActivity.this, "Недопустимое значение времени", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            String str = "";
                            if (editTextHour.getText().toString().length() == 1) {
                                str += '0';
                            }
                            str += editTextHour.getText().toString();
                            str += ':';
                            if (editTextMinute.getText().toString().isEmpty()) {
                                str += '0';
                                str += '0';
                            }
                            else {
                                if (Integer.parseInt(editTextMinute.getText().toString()) >= 60 || Integer.parseInt(editTextMinute.getText().toString()) < 0) {
                                    Toast.makeText(MainActivity.this, "Недопустимое значение времени", Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                if (editTextMinute.getText().toString().length() == 1) {
                                    str += '0';
                                }
                                str += editTextMinute.getText().toString();
                            }

                            String resultMusic = "false";
                            if (!valueUri.equals("None")){
                                resultMusic = LocalUriMusic;
                            }

                            adapter.times.set(pos, str);
                            adapter.musics.set(pos, resultMusic);
                            getArrayStringInService(MainActivity.this, adapter.remind, adapter.times, adapter.musics);
                            getFlagInService(MainActivity.this, true);
                            flag = true;

                            Toast.makeText(MainActivity.this, "Напоминание на " + adapter.times.get(pos), Toast.LENGTH_SHORT).show();
                        }
                        else {
                            adapter.times.set(pos, "0");
                            if (flag) {
                                getArrayStringInService(MainActivity.this, adapter.remind, adapter.times, adapter.musics);
                            }

                            Toast.makeText(MainActivity.this, "Без уведомления", Toast.LENGTH_SHORT).show();
                        }
                        adapter.setReminds(adapter.remind, adapter.times, adapter.musics);
                        editText.setText("");
                        editTextHour.setText("");
                        editTextMinute.setText("");
                        setContentView(ll);
                    }
                });

                choice_music.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(MainActivity.this, ChoiceMusicActivity.class);
                        if (!music.equals("false")) {
                            String[] values = LocalUriMusic.split("<");
                            Log.d("A", LocalUriMusic);
                            intent.putExtra("pos", Integer.parseInt(values[1]));
                        }
                        else {
                            intent.putExtra("pos", 0);
                        }
                        launcher.launch(intent);
                    }
                });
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

        cancel_but.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                editText.setText("");
                editTextHour.setText("");
                editTextMinute.setText("");
                setContentView(ll);
            }
        });

        but_plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setContentView(otherLayout);

                posUri = 0;
                valueUri = "None";
                LocalUriMusic = valueUri + "<" + posUri;

                textMusic.setText("Без музыки");

                create_but.setText("Создать");
                create_but.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (editText.getText().toString().isEmpty()) {
                            Toast.makeText(MainActivity.this, "Введите текст", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (editTextMinute.getText().toString().isEmpty() && editTextHour.getText().toString().isEmpty()) {
                            adapter.addRemind(editText.getText().toString(), "0", "false");

                            if (flag) {
                                getArrayStringInService(MainActivity.this, adapter.remind, adapter.times, adapter.musics);
                            }

                            Toast.makeText(MainActivity.this, "Без уведомления", Toast.LENGTH_SHORT).show();
                        }
                        else {
                            if (editTextHour.getText().toString().isEmpty() || Integer.parseInt(editTextHour.getText().toString()) >= 24 || Integer.parseInt(editTextHour.getText().toString()) < 0 || editTextHour.getText().toString().length() > 2 || editTextMinute.getText().toString().length() > 2) {
                                Toast.makeText(MainActivity.this, "Недопустимое значение времени", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            else {
                                String str = "";
                                if (editTextHour.getText().toString().length() == 1) {
                                    str += '0';
                                }
                                str += editTextHour.getText().toString();
                                str += ':';

                                if (editTextMinute.getText().toString().isEmpty()) {
                                    str += "00";
                                }
                                else {
                                    if (Integer.parseInt(editTextMinute.getText().toString()) >= 60 || Integer.parseInt(editTextMinute.getText().toString()) < 0) {
                                        Toast.makeText(MainActivity.this, "Недопустимое значение времени", Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    if (editTextMinute.getText().toString().length() == 1) {
                                        str += '0';
                                    }
                                    str += editTextMinute.getText().toString();
                                }

                                String resultMusic = "false";
                                if (!valueUri.equals("None")){
                                    resultMusic = LocalUriMusic;
                                }

                                adapter.addRemind(editText.getText().toString(), str, resultMusic);

                                getArrayStringInService(MainActivity.this, adapter.remind, adapter.times, adapter.musics);
                                getFlagInService(MainActivity.this, true);
                                flag = true;

                                Toast.makeText(MainActivity.this, "Напоминание на " + adapter.times.get(adapter.times.size() - 1), Toast.LENGTH_SHORT).show();
                            }
                        }
                        editText.setText("");
                        editTextHour.setText("");
                        editTextMinute.setText("");
                        setContentView(ll);
                    }
                });

                choice_music.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(MainActivity.this, ChoiceMusicActivity.class);
                        intent.putExtra("pos", posUri);
                        launcher.launch(intent);
                    }
                });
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