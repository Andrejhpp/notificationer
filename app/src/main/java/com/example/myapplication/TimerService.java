package com.example.myapplication;

import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import org.json.JSONArray;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;

public class TimerService extends Service {
    ArrayList<String> reminds = new ArrayList<>();
    ArrayList<String> times = new ArrayList<>();
    ArrayList<String> musics = new ArrayList<>();

    DateFormat df;

    NotificationManager notificationManager;
    PendingIntent stopPendingIntent, pendingIntent, shoozePendingInten;
    String channelId = "my_channel_id";
    String channelIdB = "channelIdB";

    PendingIntent fullScreenRendingIntent;

    int id = 2, id_music = -1;
    int shoozeTime = 10;
    boolean ActivityFlag = true;

    MediaPlayer mediaPlayer;

    Thread thread;
    boolean isRunning = true;

    public void saveRemind(ArrayList<String> remind, ArrayList<String> times, ArrayList<String> musics, boolean flag) {
        SharedPreferences preferencesR, preferencesT, preferencesM, prefsS;
        preferencesR = getSharedPreferences("SaveRemind", MODE_PRIVATE);
        preferencesT = getSharedPreferences("SaveTimes", MODE_PRIVATE);
        preferencesM = getSharedPreferences("SaveMusics", MODE_PRIVATE);
        prefsS = getSharedPreferences("SaveService", MODE_PRIVATE);

        JSONArray jsonArray = new JSONArray();
        for (String rem : remind) {
            jsonArray.put(rem);
        }
        preferencesR.edit().putString("remind", jsonArray.toString()).commit();

        JSONArray jsonArrayT = new JSONArray();
        for (String rem : times) {
            jsonArrayT.put(rem);
        }
        preferencesT.edit().putString("times", jsonArrayT.toString()).commit();

        JSONArray jsonArrayM = new JSONArray();
        for (String rem : musics) {
            jsonArrayM.put(rem);
        }
        preferencesM.edit().putString("musics", jsonArrayM.toString()).commit();

        prefsS.edit().putBoolean("ServiceFlag", flag).commit();
    }
    public void stopPlay() {
        NotificationManagerCompat.from(TimerService.this).cancel(id-1);
        Log.d("D", "id cancel: " + (id - 1));

        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
            try {
                mediaPlayer.prepare();
                mediaPlayer.seekTo(0);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
    public void restartActivity () {
        Intent intentA = new Intent(this, MainActivity.class);
        intentA.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intentA.putExtra("flag", true);
        intentA.putExtra("reminds", reminds);
        intentA.putExtra("times", times);
        intentA.putExtra("musics", musics);
        startActivity(intentA);
    }
    public void MyStartActivity (Intent intent) {
        startActivity(intent);
    }
    public boolean checkStopService () {
        boolean a = true;
        for (int i = 0; i < times.size(); i++) {
            if (!times.get(i).equals("0")) {
                a = false;
                break;
            }
        }

        if (a) {
            isRunning = false;
            stopSelf();
        }

        return a;
    }
    public boolean checkStopServiceForResult() {
        boolean a = true;
        for (int i = 0; i < times.size(); i++) {
            if (!times.get(i).equals("0")) {
                a = false;
                break;
            }
        }

        if (a) {
            isRunning = false;
        }

        return a;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        df = new SimpleDateFormat("HH:mm");
        String channelId2 = "my_channel_id2";
        String channelName = "My Notifications"; // имя канала (для пользователя)
        String channelDescription = "Channel for app notifications"; // описание

        int importance = NotificationManager.IMPORTANCE_HIGH;
        NotificationChannel channel = new NotificationChannel(channelId, channelName, importance);
        channel.setDescription(channelDescription);
        channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);

        Intent intent = new Intent(this, TimerService.class);
        intent.setAction("STOP_MUSIC");
        intent.putExtra("startActivity", true);
        pendingIntent = PendingIntent.getService(this, 1, intent, PendingIntent.FLAG_IMMUTABLE);

        Intent stopIntent = new Intent(this, TimerService.class);
        stopIntent.setAction("STOP_MUSIC");
        stopPendingIntent = PendingIntent.getService(this, 2, stopIntent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        Intent shoozeIntent = new Intent(this, TimerService.class);
        shoozeIntent.setAction("SHOOZE_MUSIC");
        shoozePendingInten = PendingIntent.getService(this, 3, shoozeIntent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        Intent intent1 = new Intent(this, remindActivity.class);

        fullScreenRendingIntent = PendingIntent.getActivity(this, 1, intent1, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        notificationManager.createNotificationChannel(channel);

        NotificationChannel channel2 = new NotificationChannel(channelId2, channelName, NotificationManager.IMPORTANCE_DEFAULT);
        channel2.setDescription(channelDescription);
        notificationManager.createNotificationChannel(channel2);

        Intent allClearRemind = new Intent(this, AlertDialogActivity.class);
        allClearRemind.setAction("ALL_CLEAR_REMIND");
        PendingIntent allClearRemindPend = PendingIntent.getActivity(this, 4, allClearRemind, PendingIntent.FLAG_IMMUTABLE);

        Notification notification2 = new NotificationCompat.Builder(TimerService.this, channelId2)
                .setSmallIcon(R.mipmap.ic_launcher).setContentTitle("Уведомления включены").setContentText("приложение можно выключить").setContentIntent(pendingIntent).addAction(android.R.drawable.ic_media_previous, "Отключить все напоминания", allClearRemindPend).build();

        startForeground(1, notification2);

        Uri uri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.music);

        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
        try {
            mediaPlayer.setDataSource(this, uri);
            mediaPlayer.setLooping(true);
            mediaPlayer.prepare();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        SharedPreferences saveSettings = getSharedPreferences("Settings", MODE_PRIVATE);
        shoozeTime = saveSettings.getInt("timeShooze", 10);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && "SET_LIST".equals(intent.getAction())) {
            reminds = intent.getStringArrayListExtra("ARRAY_LIST_REMIND");
            times = intent.getStringArrayListExtra("ARRAY_LIST_TIMES");
            musics = intent.getStringArrayListExtra("ARRAY_LIST_MUSICS");

            if (reminds == null || times == null || musics == null) {
                reminds = new ArrayList<>();
                times = new ArrayList<>();
                musics = new ArrayList<>();
            }

            Log.d("s", "R"+times.size());

            ActivityFlag = intent.getBooleanExtra("flag", false);

            checkStopService();
        }
        if (intent != null && "STOP_MUSIC".equals(intent.getAction())) {
            Log.d("AD", "STOP");
            stopPlay();

            if (id_music != -1 && !(id_music > times.size())){
                times.set(id_music, "0");
                musics.set(id_music, "false");
            }

            boolean a = checkStopServiceForResult();

            saveRemind(reminds, times, musics, !a);

            id_music = -1;

            if (intent.getBooleanExtra("startActivity", false)) {
                restartActivity();
            }
            else {
                if (ActivityFlag) {
                    Intent intentA = new Intent(TimerService.this, MainActivity.class);
                    intentA.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    intentA.putExtra("flag", true);
                    intentA.putExtra("reminds", reminds);
                    intentA.putExtra("times", times);
                    intentA.putExtra("musics", musics);
                    intentA.putExtra("a", a);
                    MyStartActivity(intentA);
                }
            }
            Log.d("A", "a: "+a);
            if (a) {
                isRunning = false;
                stopSelf();
            }
        }
        if (intent != null && "SHOOZE_MUSIC".equals(intent.getAction())) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

            LocalTime time = LocalTime.parse(times.get(id_music), formatter);

            LocalTime newTime = time.plusMinutes(shoozeTime);

            times.set(id_music, newTime.format(formatter));

            saveRemind(reminds, times, musics, true);
            Log.d("t", "FLAGS:" + ActivityFlag);
            if (ActivityFlag) {
                restartActivity();
            }

            id_music = -1;
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                stopPlay();
            }
        }
        if (intent != null && "SET_FLAG".equals(intent.getAction())) {
            ActivityFlag = intent.getBooleanExtra("flag", false);

            checkStopService();
        }
        if (intent != null && "ALL_CLEAR_REMIND".equals(intent.getAction())) {
            for (int i = 0; i < times.size(); i++) {
                times.set(i, "0");
            }
            saveRemind(reminds, times, musics, false);

            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                stopPlay();
            }

            stopSelf();
        }
        if (intent != null && "SET_SHOOZE_TIME".equals(intent.getAction())) {
            shoozeTime = intent.getIntExtra("time", 10);
            Log.d("TIME", "t: "+shoozeTime);
            checkStopService();
        }

        if (thread == null) {
            thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    while (isRunning) {
                        Log.d("A", "ID: "+id);
                        String curr_time = df.format(Calendar.getInstance().getTime());

                        for (int i = 0; i < reminds.size(); i++) {
                            if (times.get(i).equals(curr_time)) {

                                NotificationCompat.Builder builder = new NotificationCompat.Builder(TimerService.this, channelId)
                                        .setSmallIcon(R.mipmap.ic_launcher).setContentTitle("Напоминание").setContentIntent(pendingIntent).setAutoCancel(false);

                                builder.setContentText(reminds.get(i));

                                if (id_music != i) {
                                    if (!musics.get(i).equals("false")) {
                                        builder.addAction(android.R.drawable.ic_media_pause, "Выключить", stopPendingIntent);
                                        builder.addAction(android.R.drawable.ic_media_previous, "Отложить", shoozePendingInten);
                                        builder.setOngoing(true).setCategory(NotificationCompat.CATEGORY_ALARM).setFullScreenIntent(fullScreenRendingIntent, true).setPriority(NotificationCompat.PRIORITY_HIGH);

                                        String[] values = musics.get(i).split("<");
                                        Log.d("D", "value: " + values[0]);

                                        mediaPlayer = new MediaPlayer();
                                        mediaPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
                                        try {
                                            mediaPlayer.setDataSource(TimerService.this, Uri.parse(values[0]));
                                            mediaPlayer.setLooping(true);
                                            mediaPlayer.prepare();
                                        } catch (IOException e) {
                                            throw new RuntimeException(e);
                                        }
                                        mediaPlayer.start();
                                    }
                                    else {
                                        times.set(i, "0");
                                        musics.set(i, "false");
                                    }

                                    Notification notification = builder.build();
                                    notificationManager.notify(id, notification);
                                    Log.d("i", "id: " + id);
                                    id_music = i;
                                    id += 1;
                                }
                            }
                        }

                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                }
            });

            thread.start();
        }

        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        isRunning = false;
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            stopPlay();
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
