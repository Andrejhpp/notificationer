package com.example.myapplication;


import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.File;
import java.util.Calendar;

public class NewRemindActivity extends AppCompatActivity {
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

    public int MODE_CREATE_REMIND = 0;
    public int MODE_RECHANGE_REMIND = 1;

    int posUri;
    String valueUri;
    String LocalUriMusic;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.plus_layout);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.plus_layout), (v, insets) -> { Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button create_but = findViewById(R.id.create_button);
        Button cancel_but = findViewById(R.id.cancel_button);
        EditText editText = findViewById(R.id.editText);
        EditText editTextHour = findViewById(R.id.editTextHour);
        EditText editTextMinute = findViewById(R.id.editTextMinute);
        EditText editTextDay = findViewById(R.id.editTextDay);
        EditText editTextMonth = findViewById(R.id.editTextMonth);
        Button choice_music = findViewById(R.id.choice_music);
        TextView textMusic = findViewById(R.id.textMusic);

        Button setDateForToday = findViewById(R.id.setDateForToday);
        setDateForToday.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Calendar calendar = Calendar.getInstance();

                editTextDay.setText(String.valueOf(calendar.get(Calendar.DAY_OF_MONTH)));
                editTextMonth.setText(String.valueOf(calendar.get(Calendar.MONTH)+1));
            }
        });

        cancel_but.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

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

        Intent params = getIntent();
        int mode = params.getIntExtra("mode", 0);

        Intent resIntent = new Intent();
        resIntent.putExtra("mode", mode);

        if (mode == MODE_CREATE_REMIND) {
            valueUri = "None";
            LocalUriMusic = posUri + "<" + valueUri;

            Calendar calendar = Calendar.getInstance();

            editTextDay.setText(String.valueOf(calendar.get(Calendar.DAY_OF_MONTH)));
            editTextMonth.setText(String.valueOf(calendar.get(Calendar.MONTH)+1));

            create_but.setText("Создать");
            create_but.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (editText.getText().toString().isEmpty()) {
                        Toast.makeText(NewRemindActivity.this, "Введите текст", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    resIntent.putExtra("name", editText.getText().toString());

                    String hour = editTextHour.getText().toString();
                    String minute = editTextMinute.getText().toString();

                    if (minute.isEmpty() && hour.isEmpty()) {
                        resIntent.putExtra("withNotify", false);

                        setResult(RESULT_OK, resIntent);

                        finish();
                    }
                    else {
                        if (hour.isEmpty() || Integer.parseInt(hour) >= 24 || Integer.parseInt(hour) < 0 || hour.length() > 2 || minute.length() > 2) {
                            Toast.makeText(NewRemindActivity.this, "Недопустимое значение времени", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        else {
                            String time = "";
                            if (hour.length() == 1) {
                                time += '0';
                            }
                            time += hour;
                            time += ':';

                            if (minute.isEmpty()) {
                                time += "00";
                            }
                            else {
                                if (Integer.parseInt(minute) >= 60 || Integer.parseInt(minute) < 0) {
                                    Toast.makeText(NewRemindActivity.this, "Недопустимое значение времени", Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                if (minute.length() == 1) {
                                    time += '0';
                                }
                                time += minute;
                            }

                            String resultMusic = "false";
                            if (!valueUri.equals("None")){
                                resultMusic = LocalUriMusic;
                            }

                            String day = editTextDay.getText().toString();
                            String month = editTextMonth.getText().toString();

                            if (day.isEmpty() || month.isEmpty()) {
                                Toast.makeText(NewRemindActivity.this, "Дата не может быть пустой", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            if (Integer.parseInt(day) < 1 || Integer.parseInt(day) > 31 || Integer.parseInt(month) < 1 || Integer.parseInt(month) > 12) {
                                Toast.makeText(NewRemindActivity.this, "Недопустимая дата", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            String date = day + ":" + month;

                            resIntent.putExtra("withNotify", true);
                            resIntent.putExtra("time", time);
                            resIntent.putExtra("music", resultMusic);
                            resIntent.putExtra("date", date);

                            setResult(RESULT_OK, resIntent);

                            finish();
                        }
                    }
                }
            });

            choice_music.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(NewRemindActivity.this, ChoiceMusicActivity.class);
                    intent.putExtra("pos", posUri);
                    launcher.launch(intent);
                }
            });
        }

        if (mode == MODE_RECHANGE_REMIND) {
            int pos = params.getIntExtra("pos", 0);
            String remind = params.getStringExtra("remind");
            String time = params.getStringExtra("time");
            String music = params.getStringExtra("music");
            String date = params.getStringExtra("date");

            editText.setText(remind);
            if (!time.equals("0")) {
                String[] nums = time.split(":");
                editTextHour.setText(nums[0].toString());
                editTextMinute.setText(nums[1].toString());

                String[] nums2 = date.split(":");
                editTextDay.setText(nums2[0].toString());
                editTextMonth.setText(nums2[1].toString());
            }

            valueUri = "None";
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
                    textMusic.setText(getFileName(NewRemindActivity.this, Uri.parse(v[0])));
                }
            }
            else {
                textMusic.setText("Без музыки");
            }

            create_but.setText("Сохранить");
            create_but.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (editText.getText().toString().isEmpty()) {
                        Toast.makeText(NewRemindActivity.this, "Введите текст", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    resIntent.putExtra("name", editText.getText().toString());
                    resIntent.putExtra("pos", pos);

                    String hour = editTextHour.getText().toString();
                    String minute = editTextMinute.getText().toString();

                    if (!(minute.isEmpty() && hour.isEmpty())) {
                        if (hour.isEmpty() || Integer.parseInt(hour) >= 24 || Integer.parseInt(hour) < 0 || hour.length() > 2 || minute.length() > 2) {
                            Toast.makeText(NewRemindActivity.this, "Недопустимое значение времени", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        String time = "";
                        if (hour.length() == 1) {
                            time += '0';
                        }
                        time += hour;
                        time += ':';
                        if (minute.isEmpty()) {
                            time += '0';
                            time += '0';
                        }
                        else {
                            if (Integer.parseInt(minute) >= 60 || Integer.parseInt(minute) < 0) {
                                Toast.makeText(NewRemindActivity.this, "Недопустимое значение времени", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            if (minute.length() == 1) {
                                time += '0';
                            }
                            time += minute;
                        }

                        String resultMusic = "false";
                        if (!valueUri.equals("None")){
                            resultMusic = LocalUriMusic;
                        }

                        String day = editTextDay.getText().toString();
                        String month = editTextMonth.getText().toString();

                        if (day.isEmpty() || month.isEmpty()) {
                            Toast.makeText(NewRemindActivity.this, "Дата не может быть пустой", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (Integer.parseInt(day) < 1 || Integer.parseInt(day) > 31 || Integer.parseInt(month) < 1 || Integer.parseInt(month) > 12) {
                            Toast.makeText(NewRemindActivity.this, "Недопустимая дата", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String date = day + ":" + month;

                        resIntent.putExtra("withNotify", true);
                        resIntent.putExtra("time", time);
                        resIntent.putExtra("music", resultMusic);
                        resIntent.putExtra("date", date);
                    }
                    else {
                        resIntent.putExtra("withNotify", false);
                    }

                    setResult(RESULT_OK, resIntent);

                    finish();
                }
            });

            choice_music.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(NewRemindActivity.this, ChoiceMusicActivity.class);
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

    }
}
