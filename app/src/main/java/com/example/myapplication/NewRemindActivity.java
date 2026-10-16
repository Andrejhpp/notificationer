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
        Button choice_music = findViewById(R.id.choice_music);
        TextView textMusic = findViewById(R.id.textMusic);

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

        posUri = params.getIntExtra("posUri", 0);
        valueUri = params.getStringExtra("valueUri");

        Intent resIntent = new Intent();
        resIntent.putExtra("mode", mode);

        if (mode == MODE_CREATE_REMIND) {
            valueUri = "None";
            LocalUriMusic = posUri + "<" + valueUri;

            create_but.setText("Создать");
            create_but.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (editText.getText().toString().isEmpty()) {
                        Toast.makeText(NewRemindActivity.this, "Введите текст", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    resIntent.putExtra("name", editText.getText().toString());

                    if (editTextMinute.getText().toString().isEmpty() && editTextHour.getText().toString().isEmpty()) {
                        resIntent.putExtra("withNotify", false);

                        setResult(RESULT_OK, resIntent);

                        finish();
                    }
                    else {
                        if (editTextHour.getText().toString().isEmpty() || Integer.parseInt(editTextHour.getText().toString()) >= 24 || Integer.parseInt(editTextHour.getText().toString()) < 0 || editTextHour.getText().toString().length() > 2 || editTextMinute.getText().toString().length() > 2) {
                            Toast.makeText(NewRemindActivity.this, "Недопустимое значение времени", Toast.LENGTH_SHORT).show();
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
                                    Toast.makeText(NewRemindActivity.this, "Недопустимое значение времени", Toast.LENGTH_SHORT).show();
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

                            resIntent.putExtra("withNotify", true);
                            resIntent.putExtra("time", str);
                            resIntent.putExtra("music", resultMusic);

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

            editText.setText(remind);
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

                    if (!(editTextMinute.getText().toString().isEmpty() && editTextHour.getText().toString().isEmpty())) {
                        if (editTextHour.getText().toString().isEmpty() || Integer.parseInt(editTextHour.getText().toString()) >= 24 || Integer.parseInt(editTextHour.getText().toString()) < 0 || editTextHour.getText().toString().length() > 2 || editTextMinute.getText().toString().length() > 2) {
                            Toast.makeText(NewRemindActivity.this, "Недопустимое значение времени", Toast.LENGTH_SHORT).show();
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
                                Toast.makeText(NewRemindActivity.this, "Недопустимое значение времени", Toast.LENGTH_SHORT).show();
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

                        resIntent.putExtra("withNotify", true);
                        resIntent.putExtra("time", str);
                        resIntent.putExtra("music", resultMusic);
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
