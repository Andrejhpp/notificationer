package com.example.myapplication;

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
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import static android.content.Context.MODE_PRIVATE;

import org.json.JSONArray;
import org.json.JSONException;

public class TextsFragment extends Fragment implements SwipeCallBack {
    ImageView but_plus;
    RecyclerView recyclerView;
    TextsAdapter adapter;
    ArrayList<String> headLines;
    ArrayList<String> texts;

    GestureDetector gestureDetector;

    @Override
    public void onSwipeRight() {
        ((MainActivity) requireContext()).switchFragment(new ListsFragment(), R.id.nav_lists);
    }
    @Override
    public void onSwipeLeft() {
        ((MainActivity) requireActivity()).switchFragment(new RemindsFragment(), R.id.nav_reminds);
    }
    @Override
    public void onSwipeUp() {
        Log.d("L", "Up");
    }
    @Override
    public void onSwipeDown() {
        Log.d("L", "Down");
    }

    private void saveInFile(ArrayList<String> h, ArrayList<String> t) {
        SharedPreferences preferencesH, preferencesT;
        preferencesH = requireActivity().getSharedPreferences("SaveHead", MODE_PRIVATE);
        preferencesT = requireActivity().getSharedPreferences("SaveText", MODE_PRIVATE);

        JSONArray jsonArray = new JSONArray();
        for (String str : h) {
            jsonArray.put(str);
        }
        preferencesH.edit().putString("head", jsonArray.toString()).apply();

        JSONArray jsonArrayT = new JSONArray();
        for (String str : t) {
            jsonArrayT.put(str);
        }
        preferencesT.edit().putString("text", jsonArrayT.toString()).apply();
    }

    private void loadFromFile() {
        SharedPreferences preferencesH, preferencesT;
        preferencesH = requireActivity().getSharedPreferences("SaveHead", MODE_PRIVATE);
        preferencesT = requireActivity().getSharedPreferences("SaveText", MODE_PRIVATE);

        String jsonH = preferencesH.getString("head", "[]");
        String jsonT = preferencesT.getString("text", "[]");
        try {
            JSONArray jsonArrayH = new JSONArray(jsonH);
            JSONArray jsonArrayT = new JSONArray(jsonT);
            for (int i = 0; i < jsonArrayH.length(); i++) {
                headLines.add(jsonArrayH.getString(i));
                texts.add(jsonArrayT.getString(i));
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    ActivityResultLauncher<Intent> launcher;
    public void startResActivity(String headLine, String text, int pos) {
        if (getActivity() != null && launcher != null) {
            Intent intent = new Intent(getActivity(), PlusTextActivity.class);
            intent.putExtra("headLine", headLine);
            intent.putExtra("text", text);
            intent.putExtra("pos", pos);
            launcher.launch(intent);
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        launcher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == MainActivity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    int pos = data.getIntExtra("pos", -1);
                    if (pos != -1) {
                        adapter.headLines.set(pos, data.getStringExtra("headLine"));
                        adapter.texts.set(pos, data.getStringExtra("text"));
                        adapter.setHeadLines(adapter.headLines, adapter.texts);
                    }
                    else {
                        adapter.addHeadLines(data.getStringExtra("headLine"), data.getStringExtra("text"));
                    }
                }
            }
        });
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.texts_fragment_layout, container, false);

        TextView textView = view.findViewById(R.id.textView2);
        textView.setText("Тексты");

        headLines = new ArrayList<>();
        texts = new ArrayList<>();
        loadFromFile();

        adapter = new TextsAdapter();
        adapter.setHeadLines(headLines, texts);
        recyclerView = view.findViewById(R.id.recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        but_plus = view.findViewById(R.id.but_plusFragment);

        but_plus.setOnClickListener(v -> {
            startResActivity("", "", 0);
        });

        adapter.setOnItemClickListener(new TextsAdapter.OnItemClickListener() {
            @Override
            public void onRemindClick(String remind, String texts, int pos) {
                startResActivity(remind, texts, pos);
            }

            @Override
            public void onDeleteClick(int pos) {
                adapter.removeHeadLines(pos);
            }
        });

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

        return view;
    }

    @Override
    public void onPause() {
        super.onPause();
        saveInFile(adapter.headLines, adapter.texts);
    }

    @Override
    public void onStop() {
        super.onStop();
        saveInFile(adapter.headLines, adapter.texts);
    }
}













