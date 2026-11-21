package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;

public class remindsManager {
    private static remindsManager instance;

    public ArrayList<String> reminds;
    public ArrayList<String> times;
    public ArrayList<String> musics;
    public ArrayList<String> dates;

    private remindsManager(Context context) {
        reminds = new ArrayList<>();
        times = new ArrayList<>();
        musics = new ArrayList<>();
        dates = new ArrayList<>();

        loadSavedReminds(context);
    }

    public static synchronized remindsManager getInstance(Context context) {
        if (instance == null) {
            instance = new remindsManager(context);
        }

        return instance;
    }

    public ArrayList<String> getReminds() { return reminds; }
    public ArrayList<String> getTimes() { return times; }
    public ArrayList<String> getMusics() { return musics; }
    public ArrayList<String> getDates() { return dates; }

    public interface AppListener {
        void stopRemind(int index);
    }
    private AppListener appListener;
    public void setAppListener(AppListener appListener) {
        this.appListener = appListener;
    }

    public void addRemind(String remind, String time, String music, String date) {
        reminds.add(remind);
        times.add(time);
        musics.add(music);
        dates.add(date);
    }
    public void setRemind(int index, String newRemind, String newTime, String newMusic, String newDate) {
        reminds.set(index, newRemind);
        times.set(index, newTime);
        musics.set(index, newMusic);
        dates.set(index, newDate);
    }

    public void stopRemind(int index) {
        times.set(index, "0");
        musics.set(index, "false");

        if (appListener != null) {
            appListener.stopRemind(index);
        }
    }

    private boolean areListsValid(ArrayList<String> r, ArrayList<String> t, ArrayList<String> m, ArrayList<String> d) {
        return r != null && t != null && m != null && d != null
                && r.size() == t.size() && r.size() == m.size() && r.size() == d.size();
    }

    private ArrayList<String> fromJson(String json) {
        ArrayList<String> result = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                result.add(array.isNull(i) ? "" : array.getString(i));
            }
        } catch (JSONException | NullPointerException e) {
            Log.e("TAG", "Could not read saved reminder data", e);
        }
        return result;
    }

    private void loadSavedReminds(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("SaveReminds", context.MODE_PRIVATE);

        ArrayList<String> savedReminds = fromJson(preferences.getString("remind", "[]"));
        ArrayList<String> savedTimes = fromJson(preferences.getString("times", "[]"));
        ArrayList<String> savedMusics = fromJson(preferences.getString("musics", "[]"));
        ArrayList<String> savedDates = fromJson(preferences.getString("dates", "[]"));

        if (!areListsValid(savedReminds, savedTimes, savedMusics, savedDates)) {
            reminds.clear();
            times.clear();
            musics.clear();
            dates.clear();
            return;
        }

        reminds.clear();
        reminds.addAll(savedReminds);
        times.clear();
        times.addAll(savedTimes);
        musics.clear();
        musics.addAll(savedMusics);
        dates.clear();
        dates.addAll(savedDates);
    }

    private String toJson(ArrayList<String> values) {
        JSONArray array = new JSONArray();
        for (String value : values) {
            array.put(value);
        }
        return array.toString();
    }

    public void saveReminds(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("SaveReminds", context.MODE_PRIVATE);

        preferences.edit().putString("remind", toJson(reminds)).apply();
        preferences.edit().putString("times", toJson(times)).apply();
        preferences.edit().putString("musics", toJson(musics)).apply();
        preferences.edit().putString("dates", toJson(dates)).apply();
    }
}
