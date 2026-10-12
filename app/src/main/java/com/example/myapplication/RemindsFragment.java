package com.example.myapplication;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;

public class RemindsFragment extends Fragment implements SwipeCallBack{

    private static final int MODE_CREATE_REMIND = 0;
    private static final int MODE_RECHANGE_REMIND = 1;

    private RecyclerView recyclerView;
    private ImageView but_plus;

    private MyAdapter adapter;

    private final ArrayList<String> remindList = new ArrayList<>();
    private final ArrayList<String> timesList = new ArrayList<>();
    private final ArrayList<String> musicsList = new ArrayList<>();

    private SharedPreferences prefsS;
    private boolean flag = false;

    private ActivityResultLauncher<Intent> launcherRemind;

    public RemindsFragment() {
        // Пустой конструктор фрагмента.
    }

    GestureDetector gestureDetector;

    @Override
    public void onSwipeRight() {
        ((MainActivity) requireActivity()).switchFragment(new TextsFragment(), R.id.nav_texts);
    }
    @Override
    public void onSwipeLeft() {
        ((MainActivity) requireActivity()).switchFragment(new ListsFragment(), R.id.nav_lists);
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
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        launcherRemind = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() != Activity.RESULT_OK) {
                        return;
                    }

                    Intent data = result.getData();

                    if (data == null || adapter == null) {
                        return;
                    }

                    int mode = data.getIntExtra("mode", MODE_CREATE_REMIND);

                    if (mode == MODE_CREATE_REMIND) {
                        createRemind(data);
                    } else if (mode == MODE_RECHANGE_REMIND) {
                        editRemind(data);
                    }

                    saveRemind();
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.reminds_fragment, container, false);

        recyclerView = view.findViewById(R.id.recycler);
        but_plus = view.findViewById(R.id.but_plus);

        prefsS = requireContext().getSharedPreferences(
                "SaveService",
                Context.MODE_PRIVATE
        );

        flag = prefsS.getBoolean("ServiceFlag", false);

        loadReminds();

        adapter = new MyAdapter();
        adapter.setReminds(remindList, timesList, musicsList);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        gestureDetector = new GestureDetector(requireContext(), new MyGestureListener(this));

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

        setupItemClickListener();
        setupPlusButton();

        if (!checkStopServiceForResult()) {
            getArrayStringInService();
            getFlagInService(true);
            flag = true;
        }

        return view;
    }

    private void setupPlusButton() {
        but_plus.setOnClickListener(v -> {
            Intent intent = new Intent(
                    requireContext(),
                    NewRemindActivity.class
            );

            intent.putExtra("mode", MODE_CREATE_REMIND);

            launcherRemind.launch(intent);
        });
    }

    private void setupItemClickListener() {
        adapter.setOnItemClickListener(
                new MyAdapter.OnItemClickListener() {

                    @Override
                    public void onRemindClick(
                            String remind,
                            String time,
                            String music,
                            int pos
                    ) {
                        Intent intent = new Intent(
                                requireContext(),
                                NewRemindActivity.class
                        );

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

                        saveRemind();

                        for (String time : adapter.times) {
                            if (!time.equals("0")) {
                                getArrayStringInService();
                                flag = true;

                                saveServiceFlag();
                                return;
                            }
                        }

                        if (flag) {
                            Intent serviceIntent = new Intent(
                                    requireContext(),
                                    TimerService.class
                            );

                            requireContext().stopService(serviceIntent);
                            flag = false;
                        }

                        saveServiceFlag();
                    }
                }
        );
    }

    private void createRemind(Intent data) {
        String name = data.getStringExtra("name");

        boolean withNotify = data.getBooleanExtra(
                "withNotify",
                false
        );

        if (!withNotify) {
            adapter.addRemind(name, "0", "false");

            if (flag) {
                getArrayStringInService();
            }

            Toast.makeText(
                    requireContext(),
                    "Без уведомления",
                    Toast.LENGTH_SHORT
            ).show();

        } else {
            String time = data.getStringExtra("time");
            String music = data.getStringExtra("music");

            adapter.addRemind(name, time, music);

            getArrayStringInService();
            getFlagInService(true);

            flag = true;

            Toast.makeText(
                    requireContext(),
                    "Напоминание на " + time,
                    Toast.LENGTH_SHORT
            ).show();
        }

        saveServiceFlag();
    }

    private void editRemind(Intent data) {
        int pos = data.getIntExtra("pos", -1);

        if (pos < 0 || pos >= adapter.remind.size()) {
            return;
        }

        String name = data.getStringExtra("name");
        adapter.remind.set(pos, name);

        boolean withNotify = data.getBooleanExtra(
                "withNotify",
                false
        );

        if (!withNotify) {
            adapter.times.set(pos, "0");

            if (flag) {
                getArrayStringInService();
            }

            Toast.makeText(
                    requireContext(),
                    "Без уведомления",
                    Toast.LENGTH_SHORT
            ).show();

        } else {
            String time = data.getStringExtra("time");
            String music = data.getStringExtra("music");

            adapter.times.set(pos, time);
            adapter.musics.set(pos, music);

            getArrayStringInService();
            getFlagInService(true);

            flag = true;

            Toast.makeText(
                    requireContext(),
                    "Напоминание на " + time,
                    Toast.LENGTH_SHORT
            ).show();
        }

        adapter.notifyDataSetChanged();
        saveServiceFlag();
    }

    private void loadReminds() {
        remindList.clear();
        timesList.clear();
        musicsList.clear();

        SharedPreferences prefsR = requireContext()
                .getSharedPreferences("SaveRemind", Context.MODE_PRIVATE);

        SharedPreferences prefsT = requireContext()
                .getSharedPreferences("SaveTimes", Context.MODE_PRIVATE);

        SharedPreferences prefsM = requireContext()
                .getSharedPreferences("SaveMusics", Context.MODE_PRIVATE);

        String json = prefsR.getString("remind", "[]");
        String jsonT = prefsT.getString("times", "[]");
        String jsonM = prefsM.getString("musics", "[]");

        try {
            JSONArray names = new JSONArray(json);
            JSONArray times = new JSONArray(jsonT);
            JSONArray musics = new JSONArray(jsonM);

            int count = Math.min(
                    names.length(),
                    Math.min(times.length(), musics.length())
            );

            for (int i = 0; i < count; i++) {
                remindList.add(names.getString(i));
                timesList.add(times.getString(i));
                musicsList.add(musics.getString(i));
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void saveRemind() {
        if (adapter == null || !isAdded()) {
            return;
        }

        saveArray("SaveRemind", "remind", adapter.remind);
        saveArray("SaveTimes", "times", adapter.times);
        saveArray("SaveMusics", "musics", adapter.musics);
    }

    private void saveArray(
            String preferencesName,
            String key,
            ArrayList<String> values
    ) {
        JSONArray array = new JSONArray();

        for (String value : values) {
            array.put(value);
        }

        requireContext()
                .getSharedPreferences(
                        preferencesName,
                        Context.MODE_PRIVATE
                )
                .edit()
                .putString(key, array.toString())
                .apply();
    }

    private void getArrayStringInService() {
        Intent intent = new Intent(
                requireContext(),
                TimerService.class
        );

        intent.setAction("SET_LIST");

        intent.putStringArrayListExtra(
                "ARRAY_LIST_REMIND",
                adapter.remind
        );

        intent.putStringArrayListExtra(
                "ARRAY_LIST_TIMES",
                adapter.times
        );

        intent.putStringArrayListExtra(
                "ARRAY_LIST_MUSICS",
                adapter.musics
        );

        ContextCompat.startForegroundService(
                requireContext(),
                intent
        );
    }

    private void getFlagInService(boolean value) {
        Intent intent = new Intent(
                requireContext(),
                TimerService.class
        );

        intent.setAction("SET_FLAG");
        intent.putExtra("flag", value);

        ContextCompat.startForegroundService(
                requireContext(),
                intent
        );
    }

    private boolean checkStopServiceForResult() {
        for (String time : adapter.times) {
            if (!time.equals("0")) {
                return false;
            }
        }

        return true;
    }

    private void saveServiceFlag() {
        if (prefsS != null) {
            prefsS.edit()
                    .putBoolean("ServiceFlag", flag)
                    .apply();
        }
    }

    @Override
    public void onPause() {
        super.onPause();

        saveRemind();
        saveServiceFlag();

        if (flag && adapter != null
                && !checkStopServiceForResult()) {
            getFlagInService(false);
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        if (adapter != null
                && flag
                && !checkStopServiceForResult()) {
            getFlagInService(true);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        saveRemind();

        if (recyclerView != null) {
            recyclerView.setAdapter(null);
        }

        recyclerView = null;
        but_plus = null;
        adapter = null;
    }
}