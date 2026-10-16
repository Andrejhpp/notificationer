package com.example.myapplication;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PlusTextActivity extends AppCompatActivity {
    Button but_create, but_cancel;
    EditText editText, editTextHeadLine;
    String headLine, text;
    SeekBar seekBar;
    TextView textViewSize;

    SharedPreferences settings;

    ImageView but_clear, but_copy;

    boolean showAlert = true;

    public void cancelForNotEmpty(Intent intentForGet) {
        if ((!text.equals(editText.getText().toString()) || !headLine.equals(editTextHeadLine.getText().toString())) && showAlert) {
            new AlertDialog.Builder(PlusTextActivity.this)
                    .setTitle("Сохранить изменения")
                    .setMessage("Вы уверены что хотите выйти без сохранения")
                    .setPositiveButton("Сохранить", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            if (editTextHeadLine.getText().toString().isEmpty()) {
                                Toast.makeText(PlusTextActivity.this, "Введите заголовок", Toast.LENGTH_SHORT).show();
                                dialogInterface.cancel();
                                return;
                            }
                            Intent intent = new Intent();
                            intent.putExtra("headLine", editTextHeadLine.getText().toString());
                            intent.putExtra("text", editText.getText().toString());
                            intent.putExtra("pos", intentForGet.getIntExtra("pos", -1));

                            setResult(RESULT_OK, intent);

                            finish();
                        }
                    })
                    .setNegativeButton("Не сохранять", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            finish();
                        }
                    })
                    .setNeutralButton("Отменить", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            dialogInterface.cancel();
                        }
                    })
                    .setIcon(android.R.drawable.ic_dialog_alert).show();
        }
        else {
            finish();
        }
    }

    public void cancelForEmpty(Intent intentForGet) {
        if (showAlert && !editText.getText().toString().isEmpty() && !editTextHeadLine.getText().toString().isEmpty()) {
            new AlertDialog.Builder(PlusTextActivity.this)
                    .setTitle("Сохранить данные")
                    .setMessage("Вы уверены что хотите выйти без сохранения")
                    .setPositiveButton("Сохранить", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            if (editTextHeadLine.getText().toString().isEmpty()) {
                                Toast.makeText(PlusTextActivity.this, "Введите заголовок", Toast.LENGTH_SHORT).show();
                                dialogInterface.cancel();
                                return;
                            }
                            Intent intent = new Intent();
                            intent.putExtra("headLine", editTextHeadLine.getText().toString());
                            intent.putExtra("text", editText.getText().toString());
                            intent.putExtra("pos", -1);

                            setResult(RESULT_OK, intent);

                            finish();
                        }
                    })
                    .setNegativeButton("Не сохранять", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            finish();
                        }
                    })
                    .setNeutralButton("Отменить", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            dialogInterface.cancel();
                        }
                    })
                    .setIcon(android.R.drawable.ic_dialog_alert).show();
        }
        else {
            finish();
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate (Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.plus_text);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.plus_text), (v, insets) -> { Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intentForGet = getIntent();
        headLine = intentForGet.getStringExtra("headLine");
        text = intentForGet.getStringExtra("text");
        Log.d("!", "TEXT: "+text.isEmpty());

        but_create = findViewById(R.id.buttonCreate);
        but_cancel = findViewById(R.id.buttonCancel);
        editText = findViewById(R.id.editTextText);
        editTextHeadLine = findViewById(R.id.editTextHeadLine);
        seekBar = findViewById(R.id.seekBar);
        textViewSize = findViewById(R.id.textViewSize);

        editText.post(() -> {
            int height = editText.getHeight() - 150;
            editText.setPadding(
                    editText.getPaddingLeft(),
                    editText.getPaddingTop(),
                    editText.getPaddingRight(),
                    height
            );
        });

        settings = getSharedPreferences("Settings", MODE_PRIVATE);
        showAlert = settings.getBoolean("switchAlert", true);

        editText.setText(text);
        editTextHeadLine.setText(headLine);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                editText.setTextSize(TypedValue.COMPLEX_UNIT_SP, i);
                textViewSize.setText(String.valueOf(i));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        but_clear = findViewById(R.id.but_clear);
        but_clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new AlertDialog.Builder(PlusTextActivity.this)
                        .setTitle("Отчистить?")
                        .setPositiveButton("Да", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                editText.setText("");
                            }
                        })
                        .setNegativeButton("Нет", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {

                            }
                        })
                        .setIcon(android.R.drawable.ic_dialog_alert).show();
            }
        });

        but_copy = findViewById(R.id.but_copy);
        but_copy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("label", editText.getText().toString());
                clipboard.setPrimaryClip(clip);

                Toast.makeText(PlusTextActivity.this, "Скопировано", Toast.LENGTH_SHORT).show();
            }
        });

        if (!(text.isEmpty() && headLine.isEmpty())) {
            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    cancelForNotEmpty(intentForGet);
                }
            });

            but_cancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    cancelForNotEmpty(intentForGet);
                }
            });

            but_create.setText("Сохранить");
            but_create.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (editTextHeadLine.getText().toString().isEmpty()) {
                        Toast.makeText(PlusTextActivity.this, "Введите заголовок", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Intent intent = new Intent();
                    intent.putExtra("headLine", editTextHeadLine.getText().toString());
                    intent.putExtra("text", editText.getText().toString());
                    intent.putExtra("pos", intentForGet.getIntExtra("pos", -1));

                    setResult(RESULT_OK, intent);

                    finish();
                }
            });
        }
        else {
            editTextHeadLine.post(() -> {
                editTextHeadLine.requestFocus();
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);

                imm.showSoftInput(editTextHeadLine, InputMethodManager.SHOW_IMPLICIT);
            });

            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    cancelForEmpty(intentForGet);
                }
            });

            but_cancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    cancelForEmpty(intentForGet);
                }
            });

            but_create.setText("Создать");
            but_create.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (editTextHeadLine.getText().toString().isEmpty()) {
                        Toast.makeText(PlusTextActivity.this, "Введите заголовок", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Intent intent = new Intent();
                    intent.putExtra("headLine", editTextHeadLine.getText().toString());
                    intent.putExtra("text", editText.getText().toString());
                    intent.putExtra("pos", -1);

                    setResult(RESULT_OK, intent);

                    finish();
                }
            });
        }
    }
}
