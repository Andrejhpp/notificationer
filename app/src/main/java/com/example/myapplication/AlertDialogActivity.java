package com.example.myapplication;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;

import androidx.core.content.ContextCompat;

public class AlertDialogActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        new AlertDialog.Builder(this).setTitle("Вы уверены?").setMessage("Отключив напоминания вы потеряете всё установленное время")
                .setPositiveButton("Отключить", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int code) {
                        Intent serviceIntent = new Intent(AlertDialogActivity.this, TimerService.class);
                        serviceIntent.setAction("ALL_CLEAR_REMIND");

                        ContextCompat.startForegroundService(AlertDialogActivity.this, serviceIntent);

                        finish();
                    }
                })
                .setNegativeButton("Не отключать", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.cancel();

                        finish();
                    }
                }).setIcon(android.R.drawable.ic_dialog_alert).show();

    }
}
