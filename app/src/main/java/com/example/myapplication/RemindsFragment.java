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

public class RemindsFragment extends Fragment implements SwipeCallBack {

    private static final int MODE_CREATE_REMIND = 0;
    private static final int MODE_RECHANGE_REMIND = 1;
    private static final String ACTION_SET_LIST = "SET_LIST";

    private RecyclerView recyclerView;
    private ImageView but_plus;
    private MyAdapter adapter;
    private remindsManager manager;

    private SharedPreferences prefsS;
    private boolean flag = false;
    private ActivityResultLauncher<Intent> launcherRemind;
    private GestureDetector gestureDetector;

    public RemindsFragment() {
        // Empty public constructor required by Fragment.
    }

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
        Log.d("RemindsFragment", "Up");
    }

    @Override
    public void onSwipeDown() {
        Log.d("RemindsFragment", "Down");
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
                    if (data == null || adapter == null || manager == null) {
                        return;
                    }

                    int mode = data.getIntExtra("mode", MODE_CREATE_REMIND);
                    if (mode == MODE_CREATE_REMIND) {
                        createRemind(data);
                    } else if (mode == MODE_RECHANGE_REMIND) {
                        editRemind(data);
                    }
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

        manager = remindsManager.getInstance(requireContext().getApplicationContext());
        recyclerView = view.findViewById(R.id.recycler);
        but_plus = view.findViewById(R.id.but_plus);

        prefsS = requireContext().getSharedPreferences("SaveService", Context.MODE_PRIVATE);
        flag = prefsS.getBoolean("ServiceFlag", false);

        // Adapter receives the Singleton's actual lists; no duplicate arrays are created.
        adapter = new MyAdapter();
        adapter.setReminds(manager.getReminds(), manager.getTimes(), manager.getMusics(), manager.getDates());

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
        syncServiceState();

        return view;
    }

    private void setupPlusButton() {
        but_plus.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), NewRemindActivity.class);
            intent.putExtra("mode", MODE_CREATE_REMIND);
            launcherRemind.launch(intent);
        });
    }

    private void setupItemClickListener() {
        adapter.setOnItemClickListener(new MyAdapter.OnItemClickListener() {
            @Override
            public void onRemindClick(String remind, String time, String music, String date, int pos) {
                Intent intent = new Intent(requireContext(), NewRemindActivity.class);
                intent.putExtra("mode", MODE_RECHANGE_REMIND);
                intent.putExtra("pos", pos);
                intent.putExtra("remind", remind);
                intent.putExtra("time", time);
                intent.putExtra("music", music);
                intent.putExtra("date", date);
                launcherRemind.launch(intent);
            }

            @Override
            public void onDeleteClick(int pos) {
                if (manager == null || pos < 0 || pos >= manager.reminds.size()) {
                    return;
                }

                manager.reminds.remove(pos);
                manager.times.remove(pos);
                manager.musics.remove(pos);
                manager.dates.remove(pos);
                adapter.notifyItemRemoved(pos);
                manager.saveReminds(requireContext());
                syncServiceState();
            }
        });
    }

    private void createRemind(Intent data) {
        String name = data.getStringExtra("name");
        if (name == null) {
            name = "";
        }

        boolean withNotify = data.getBooleanExtra("withNotify", false);
        int newPosition = manager.reminds.size();

        if (!withNotify) {
            manager.addRemind(name, "0", "false", "0");
            Toast.makeText(requireContext(), "Без уведомления", Toast.LENGTH_SHORT).show();
        } else {
            String time = data.getStringExtra("time");
            String music = data.getStringExtra("music");
            String date = data.getStringExtra("date");
            manager.addRemind(name, time == null ? "0" : time,
                    music == null ? "false" : music, date);

            Toast.makeText(requireContext(), "Напоминание на " + time, Toast.LENGTH_SHORT).show();
        }

        adapter.notifyItemInserted(newPosition);
        manager.saveReminds(requireContext());
        syncServiceState();
    }

    private void editRemind(Intent data) {
        int pos = data.getIntExtra("pos", -1);
        if (pos < 0 || pos >= manager.reminds.size()) {
            return;
        }

        String name = data.getStringExtra("name");
        if (name == null) {
            name = "";
        }

        boolean withNotify = data.getBooleanExtra("withNotify", false);
        if (!withNotify) {
            manager.setRemind(pos, name, "0", "false", "0");

            Toast.makeText(requireContext(), "Без уведомления", Toast.LENGTH_SHORT).show();
        } else {
            String time = data.getStringExtra("time");
            String music = data.getStringExtra("music");
            String date = data.getStringExtra("date");

            manager.setRemind(pos, name, time == null ? "0" : time,
                    music == null ? "false" : music, date);

            Toast.makeText(requireContext(), "Напоминание на " + time, Toast.LENGTH_SHORT).show();
        }

        adapter.notifyItemChanged(pos);
        manager.saveReminds(requireContext());
        syncServiceState();
    }

    private boolean hasActiveReminders() {
        if (manager == null) {
            return false;
        }
        for (String time : manager.times) {
            if (time != null && !"0".equals(time)) {
                return true;
            }
        }
        return false;
    }

    /** Starts the service when at least one reminder is scheduled, otherwise stops it. */
    private void syncServiceState() {
        if (!isAdded() || manager == null) {
            return;
        }

        manager.saveReminds(requireContext());
        Intent serviceIntent = new Intent(requireContext(), TimerService.class);

        if (hasActiveReminders()) {
            serviceIntent.setAction(ACTION_SET_LIST);
            ContextCompat.startForegroundService(requireContext(), serviceIntent);
            flag = true;
        } else {
            requireContext().stopService(serviceIntent);
            flag = false;
        }

        saveServiceFlag();
    }

    private void saveServiceFlag() {
        if (prefsS != null) {
            prefsS.edit().putBoolean("ServiceFlag", flag).apply();
        }
    }

    private void saveRemind() {
        if (manager != null && isAdded()) {
            manager.saveReminds(requireContext());
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        saveRemind();

        // The service may have stopped a reminder while the Activity was open.
        // Recalculate this instead of saving a possibly stale flag.
        flag = hasActiveReminders();
        saveServiceFlag();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        // Recover the service if scheduled reminders remain, but it was not running.
        if (manager != null && hasActiveReminders() && !flag) {
            syncServiceState();
        } else {
            flag = hasActiveReminders();
            saveServiceFlag();
        }
    }

    @Override
    public void onDestroyView() {
        saveRemind();

        if (recyclerView != null) {
            recyclerView.setAdapter(null);
        }

        recyclerView = null;
        but_plus = null;
        adapter = null;
        gestureDetector = null;
        super.onDestroyView();
    }
}