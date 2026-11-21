package com.example.myapplication;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.ArrayList;
import java.util.Locale;

public class TimerService extends Service {
    private static final String TAG = "TimerService";

    // SET_LIST is now only a command to start/refresh the service.
    // Reminder arrays are no longer transferred through Intent extras.
    private static final String ACTION_SET_LIST = "SET_LIST";
    private static final String ACTION_STOP_MUSIC = "STOP_MUSIC";
    private static final String ACTION_SNOOZE_MUSIC = "SHOOZE_MUSIC";
    private static final String ACTION_ALL_CLEAR = "ALL_CLEAR_REMIND";
    private static final String ACTION_SET_SNOOZE_TIME = "SET_SHOOZE_TIME";

    private static final String CHANNEL_ALARM = "my_channel_id";
    private static final String CHANNEL_SERVICE = "my_channel_id2";
    private static final int FOREGROUND_NOTIFICATION_ID = 1;
    private static final int REMINDER_NOTIFICATION_BASE_ID = 100;
    private static final long CHECK_INTERVAL_MS = 1000L;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private remindsManager manager;
    private NotificationManager notificationManager;
    private MediaPlayer mediaPlayer;

    private int snoozeTime = 10;
    private int activeReminderIndex = -1;
    private int activeNotificationId = -1;
    private boolean destroyed = false;

    private final Runnable reminderChecker = new Runnable() {
        @Override
        public void run() {
            if (destroyed) {
                return;
            }

            checkReminders();
            if (!destroyed) {
                handler.postDelayed(this, CHECK_INTERVAL_MS);
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();

        manager = remindsManager.getInstance(getApplicationContext());
        notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        createNotificationChannels();
        createForegroundNotification();

        SharedPreferences settings = getSharedPreferences("Settings", MODE_PRIVATE);
        snoozeTime = Math.max(1, settings.getInt("timeShooze", 10));

        handler.post(reminderChecker);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            if (!hasActiveReminders()) {
                saveCurrentState();
                stopSelf(startId);
            }
            return START_STICKY;
        }

        String action = intent.getAction();

        if (ACTION_SET_LIST.equals(action)) {
            // The Singleton already contains the latest lists. No data copying is needed.
            manager.saveReminds(this);
            if (!hasActiveReminders()) {
                saveCurrentState();
                stopSelf(startId);
            } else {
                saveServiceFlag(true);
            }
        } else if (ACTION_STOP_MUSIC.equals(action)) {
            handleStopMusic(intent);
        } else if (ACTION_SNOOZE_MUSIC.equals(action)) {
            handleSnoozeMusic(intent);
        } else if (ACTION_ALL_CLEAR.equals(action)) {
            clearAllReminders();
            stopSelf(startId);
        } else if (ACTION_SET_SNOOZE_TIME.equals(action)) {
            snoozeTime = Math.max(1, intent.getIntExtra("time", 10));
            getSharedPreferences("Settings", MODE_PRIVATE).edit()
                    .putInt("timeShooze", snoozeTime)
                    .apply();
        }

        return START_STICKY;
    }

    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }

        NotificationChannel alarmChannel = new NotificationChannel(
                CHANNEL_ALARM, "Напоминания", NotificationManager.IMPORTANCE_HIGH);
        alarmChannel.setDescription("Уведомления о напоминаниях");
        alarmChannel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        notificationManager.createNotificationChannel(alarmChannel);

        NotificationChannel serviceChannel = new NotificationChannel(
                CHANNEL_SERVICE, "Работа напоминаний", NotificationManager.IMPORTANCE_DEFAULT);
        serviceChannel.setDescription("Показывает, что служба напоминаний работает");
        notificationManager.createNotificationChannel(serviceChannel);
    }

    private void createForegroundNotification() {
        Intent openMainIntent = new Intent(this, MainActivity.class);
        openMainIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(
                this, 10, openMainIntent, pendingIntentFlags());

        Intent clearIntent = new Intent(this, AlertDialogActivity.class);
        clearIntent.setAction(ACTION_ALL_CLEAR);
        PendingIntent clearPendingIntent = PendingIntent.getActivity(
                this, 11, clearIntent, pendingIntentFlags());

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_SERVICE)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Напоминания включены")
                .setContentText("Служба напоминаний работает")
                .setContentIntent(contentIntent)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel,
                        "Отключить все напоминания", clearPendingIntent)
                .setOngoing(true)
                .build();

        startForeground(FOREGROUND_NOTIFICATION_ID, notification);
    }

    private int pendingIntentFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.FLAG_UPDATE_CURRENT;
    }

    private boolean listsAreValid() {
        return manager != null
                && manager.reminds != null
                && manager.times != null
                && manager.musics != null
                && manager.reminds.size() == manager.times.size()
                && manager.reminds.size() == manager.musics.size();
    }

    private void checkReminders() {
        if (!listsAreValid() || manager.times.isEmpty()) {
            return;
        }

        String currentTime = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(Calendar.getInstance().getTime());
        String currentDate = new SimpleDateFormat("dd:MM", Locale.getDefault()).format(Calendar.getInstance().getTime());

        for (int i = 0; i < manager.times.size(); i++) {
            String time = manager.times.get(i);
            String date = manager.dates.get(i);
            if (time == null || !currentTime.equals(time) || !currentDate.equals(date)) {
                continue;
            }

            String music = manager.musics.get(i);
            if (music == null || "false".equalsIgnoreCase(music)) {
                showSilentReminder(i);
                manager.stopRemind(i);
                saveCurrentState();
                continue;
            }

            // Only one audible reminder can be played at once.
            if (activeReminderIndex != -1) {
                if (activeReminderIndex != i) {
                    Log.w(TAG, "Another audible reminder is active; waiting on index " + i);
                }
                continue;
            }

            startReminder(i);
            break;
        }

        if (!hasActiveReminders() && activeReminderIndex == -1) {
            saveCurrentState();
            stopSelf();
        }
    }

    private void showSilentReminder(int index) {
        if (!isValidIndex(index)) {
            return;
        }

        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ALARM)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Напоминание")
                .setContentText(manager.reminds.get(index))
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .build();

        notificationManager.notify(notificationIdFor(index), notification);
    }

    private void startReminder(int index) {
        if (!isValidIndex(index)) {
            return;
        }

        activeReminderIndex = index;
        activeNotificationId = notificationIdFor(index);
        notificationManager.notify(activeNotificationId, buildAlarmNotification(index));

        String musicValue = manager.musics.get(index);
        if (musicValue == null) {
            Log.e(TAG, "Missing music data for reminder " + index);
            return;
        }

        String[] values = musicValue.split("<", 2);
        String musicUri = values.length > 0 ? values[0].trim() : "";
        if (musicUri.isEmpty() || "false".equalsIgnoreCase(musicUri)) {
            Log.e(TAG, "Missing music URI for reminder " + index);
            return;
        }

        releaseMediaPlayer();
        MediaPlayer player = new MediaPlayer();
        mediaPlayer = player;

        player.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build());
        player.setLooping(true);
        player.setOnPreparedListener(mp -> {
            if (!destroyed && mediaPlayer == mp && activeReminderIndex == index) {
                try {
                    mp.start();
                } catch (IllegalStateException e) {
                    Log.e(TAG, "Could not start reminder music", e);
                }
            }
        });
        player.setOnErrorListener((mp, what, extra) -> {
            Log.e(TAG, "MediaPlayer error: " + what + ", extra=" + extra);
            if (mediaPlayer == mp) {
                releaseMediaPlayer();
            }
            return true;
        });

        try {
            player.setDataSource(this, Uri.parse(musicUri));
            player.prepareAsync();
        } catch (IOException | IllegalArgumentException | IllegalStateException e) {
            Log.e(TAG, "Could not prepare reminder music: " + musicUri, e);
            releaseMediaPlayer();
        }
    }

    private Notification buildAlarmNotification(int index) {
        Intent stopIntent = new Intent(this, TimerService.class);
        stopIntent.setAction(ACTION_STOP_MUSIC);
        stopIntent.putExtra("reminderIndex", index);
        PendingIntent stopPendingIntent = PendingIntent.getService(
                this, 1000 + index, stopIntent, pendingIntentFlags());

        Intent snoozeIntent = new Intent(this, TimerService.class);
        snoozeIntent.setAction(ACTION_SNOOZE_MUSIC);
        snoozeIntent.putExtra("reminderIndex", index);
        PendingIntent snoozePendingIntent = PendingIntent.getService(
                this, 2000 + index, snoozeIntent, pendingIntentFlags());

        Intent tapIntent = new Intent(this, MainActivity.class);
        tapIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(
                this, 3000 + index, tapIntent, pendingIntentFlags());

        Intent fullScreenIntent = new Intent(this, remindActivity.class);
        fullScreenIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        fullScreenIntent.putExtra("remind", manager.reminds.get(index));
        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(
                this, 4000 + index, fullScreenIntent, pendingIntentFlags());

        return new NotificationCompat.Builder(this, CHANNEL_ALARM)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Напоминание")
                .setContentText(manager.reminds.get(index))
                .setContentIntent(contentIntent)
                .addAction(android.R.drawable.ic_media_pause, "Выключить", stopPendingIntent)
                .addAction(android.R.drawable.ic_media_previous, "Отложить", snoozePendingIntent)
                .setOngoing(true)
                .setAutoCancel(false)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .build();
    }

    private int notificationIdFor(int index) {
        return REMINDER_NOTIFICATION_BASE_ID + index;
    }

    private void handleStopMusic(Intent intent) {
        int index = intent.getIntExtra("reminderIndex", activeReminderIndex);
        if (!isValidIndex(index)) {
            Log.w(TAG, "Ignoring stop: invalid reminder index " + index);
            return;
        }

        // The manager changes the same arrays that RemindsFragment / MyAdapter use.
        manager.stopRemind(index);
        stopCurrentReminder(index);
        saveCurrentState();

        if (!hasActiveReminders() && activeReminderIndex == -1) {
            stopSelf();
        }
    }

    private void handleSnoozeMusic(Intent intent) {
        int index = intent.getIntExtra("reminderIndex", activeReminderIndex);
        if (!isValidIndex(index)) {
            Log.w(TAG, "Ignoring snooze: invalid reminder index " + index);
            return;
        }

        try {
            LocalTime time = LocalTime.parse(
                    manager.times.get(index), DateTimeFormatter.ofPattern("HH:mm"));
            manager.times.set(index, time.plusMinutes(snoozeTime)
                    .format(DateTimeFormatter.ofPattern("HH:mm")));
        } catch (DateTimeParseException | NullPointerException e) {
            Log.e(TAG, "Cannot snooze reminder with invalid time: " + manager.times.get(index), e);
            return;
        }

        stopCurrentReminder(index);
        saveCurrentState();
        // Do not restart MainActivity. The manager already contains the new time.
    }

    private void stopCurrentReminder(int index) {
        if (index >= 0) {
            notificationManager.cancel(notificationIdFor(index));
        }

        // Ignore a stale action if it belongs to a different reminder.
        if (activeReminderIndex == index || index < 0) {
            releaseMediaPlayer();
            activeReminderIndex = -1;
            activeNotificationId = -1;
        }
    }

    private void releaseMediaPlayer() {
        if (mediaPlayer != null) {
            MediaPlayer oldPlayer = mediaPlayer;
            mediaPlayer = null;
            try {
                oldPlayer.setOnPreparedListener(null);
                oldPlayer.setOnErrorListener(null);
                oldPlayer.release();
            } catch (IllegalStateException e) {
                Log.w(TAG, "MediaPlayer was already in an invalid state", e);
            }
        }
    }

    private void clearAllReminders() {
        if (listsAreValid()) {
            for (int i = 0; i < manager.times.size(); i++) {
                manager.times.set(i, "0");
                manager.musics.set(i, "false");
                notificationManager.cancel(notificationIdFor(i));
            }
        }

        releaseMediaPlayer();
        if (activeNotificationId != -1) {
            notificationManager.cancel(activeNotificationId);
        }
        activeReminderIndex = -1;
        activeNotificationId = -1;
        saveCurrentState();
    }

    private boolean isValidIndex(int index) {
        return listsAreValid() && index >= 0 && index < manager.reminds.size();
    }

    private boolean hasActiveReminders() {
        if (manager == null || manager.times == null) {
            return false;
        }

        for (String time : manager.times) {
            if (time != null && !"0".equals(time)) {
                return true;
            }
        }
        return false;
    }

    private void saveCurrentState() {
        if (manager != null) {
            manager.saveReminds(this);
        }
        saveServiceFlag(hasActiveReminders());
    }

    private void saveServiceFlag(boolean active) {
        getSharedPreferences("SaveService", MODE_PRIVATE)
                .edit()
                .putBoolean("ServiceFlag", active)
                .apply();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        handler.removeCallbacks(reminderChecker);
        releaseMediaPlayer();
        if (activeNotificationId != -1 && notificationManager != null) {
            notificationManager.cancel(activeNotificationId);
        }
        activeReminderIndex = -1;
        activeNotificationId = -1;
        saveServiceFlag(hasActiveReminders());
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}