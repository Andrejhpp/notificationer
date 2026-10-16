package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class PlusListActivity extends AppCompatActivity {
    Button but_cancel, but_create;
    EditText editTextHeadLine;
    RecyclerView recyclerView;
    ImageView plus_but;

    ArrayList<String> headLines;
    ListAdapter adapter;

    String text;

    SharedPreferences settings;

    boolean showAlert = true;

    public void cancelForEmpty() {
        if (showAlert && !(editTextHeadLine.getText().toString().isEmpty() && adapter.headLines.isEmpty())) {
            new AlertDialog.Builder(PlusListActivity.this)
                    .setTitle("Сохранить данные")
                    .setMessage("Вы уверены что хотите выйти без сохранения")
                    .setPositiveButton("Сохранить", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            if (editTextHeadLine.getText().toString().isEmpty()) {
                                Toast.makeText(PlusListActivity.this, "Введите заголовок", Toast.LENGTH_SHORT).show();
                                dialogInterface.cancel();
                                return;
                            }

                            Intent intent = new Intent();

                            intent.putExtra("headLine", editTextHeadLine.getText().toString());
                            intent.putExtra("list", adapter.headLines);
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
    public void cancelForNotEmpty(Intent getInt) {
        if (showAlert) {
            new AlertDialog.Builder(PlusListActivity.this)
                    .setTitle("Сохранить изменения")
                    .setMessage("Вы уверены что хотите выйти без сохранения")
                    .setPositiveButton("Сохранить", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            if (editTextHeadLine.getText().toString().isEmpty()) {
                                Toast.makeText(PlusListActivity.this, "Введите заголовок", Toast.LENGTH_SHORT).show();
                                dialogInterface.cancel();
                                return;
                            }

                            Intent intent = new Intent();

                            intent.putExtra("headLine", editTextHeadLine.getText().toString());
                            intent.putExtra("list", adapter.headLines);
                            intent.putExtra("pos", getInt.getIntExtra("pos", -1));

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.plus_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.plus_list), (v, insets) -> { Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        but_cancel = findViewById(R.id.buttonCancel);
        but_create = findViewById(R.id.buttonCreate);
        editTextHeadLine = findViewById(R.id.editTextHeadLine);
        recyclerView = findViewById(R.id.recycler);
        plus_but = findViewById(R.id.but_plus);

        Intent getInt = getIntent();

        text = getInt.getStringExtra("headLine");
        editTextHeadLine.setText(text);

        headLines = getInt.getStringArrayListExtra("list");
        adapter = new ListAdapter();
        adapter.setHeadLines(new ArrayList<>(headLines));
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        settings = getSharedPreferences("Settings", MODE_PRIVATE);
        showAlert = settings.getBoolean("switchAlert", true);

        plus_but.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                adapter.addHeadLines("");

                recyclerView.scrollToPosition(0);

                recyclerView.post(() -> {
                   RecyclerView.ViewHolder holder = recyclerView.findViewHolderForAdapterPosition(0);
                   if (holder != null) {
                       EditText editText = holder.itemView.findViewById(R.id.my_text);
                       editText.requestFocus();
                   }
                });
            }
        });

        adapter.setOnItemClickListener(new ListAdapter.OnItemClickListener() {
            @Override
            public void onDeleteClick(int pos) {
                adapter.removeHeadLines(pos);
            }
        });

        if (text.isEmpty()) {
            editTextHeadLine.post(() -> {
                editTextHeadLine.requestFocus();

                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);

                imm.showSoftInput(editTextHeadLine, InputMethodManager.SHOW_IMPLICIT);
            });

            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    cancelForEmpty();
                }
            });

            but_cancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    cancelForEmpty();
                }
            });

            but_create.setText("Создать");
            but_create.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (editTextHeadLine.getText().toString().isEmpty()) {
                        Toast.makeText(PlusListActivity.this, "Введите текст", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Intent intent = new Intent();

                    intent.putExtra("headLine", editTextHeadLine.getText().toString());
                    intent.putExtra("list", adapter.headLines);
                    intent.putExtra("pos", -1);

                    setResult(RESULT_OK, intent);

                    finish();
                }
            });
        }
        else {
            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    boolean a = false;
                    if (!text.equals(editTextHeadLine.getText().toString())){
                        a = true;
                    }
                    if (!a) {
                        if (headLines.size() == adapter.headLines.size()) {
                            for (int i = 0; i < headLines.size(); i++) {
                                if (!headLines.get(i).equals(adapter.headLines.get(i))) {
                                    a = true;
                                    break;
                                }
                            }
                        } else {
                            a = true;
                        }
                    }
                    if (a) {
                        cancelForNotEmpty(getInt);
                    }
                    else {
                        finish();
                    }
                }
            });
            but_cancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    boolean a = false;
                    if (!text.equals(editTextHeadLine.getText().toString())){
                        a = true;
                    }
                    if (!a) {
                        if (headLines.size() == adapter.headLines.size()) {
                            for (int i = 0; i < headLines.size(); i++) {
                                if (!headLines.get(i).equals(adapter.headLines.get(i))) {
                                    a = true;
                                    break;
                                }
                            }
                        } else {
                            a = true;
                        }
                    }
                    if (a) {
                        cancelForNotEmpty(getInt);
                    }
                    else {
                        finish();
                    }
                }
            });

            but_create.setText("Сохранить");
            but_create.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (editTextHeadLine.getText().toString().isEmpty()) {
                        Toast.makeText(PlusListActivity.this, "Введите текст", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Intent intent = new Intent();

                    intent.putExtra("headLine", editTextHeadLine.getText().toString());
                    intent.putExtra("list", adapter.headLines);
                    intent.putExtra("pos", getInt.getIntExtra("pos", -1));

                    setResult(RESULT_OK, intent);

                    finish();
                }
            });
        }
    }
}













