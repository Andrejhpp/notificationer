package com.example.myapplication;

import static android.content.Context.MODE_PRIVATE;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;

public class ListsFragment extends Fragment implements SwipeCallBack {
    ImageView but_plus;
    RecyclerView recyclerView;
    ListsAdapter adapter;

    ArrayList<String> headLines;
    ArrayList<ArrayList<String>> lists;

    ActivityResultLauncher<Intent> launcher;

    GestureDetector gestureDetector;

    @Override
    public void onSwipeRight() {
        ((MainActivity) requireActivity()).switchFragment(new RemindsFragment(), R.id.nav_reminds);
    }
    @Override
    public void onSwipeLeft() {
        ((MainActivity) requireContext()).switchFragment(new TextsFragment(), R.id.nav_texts);
    }
    @Override
    public void onSwipeUp() {
        Log.d("L", "Up");
    }
    @Override
    public void onSwipeDown() {
        Log.d("L", "Down");
    }

    public void saveLists (ArrayList<String> headLines_, ArrayList<ArrayList<String>> lists_) {
        SharedPreferences preferencesH, preferencesL;
        preferencesH = requireActivity().getSharedPreferences("SaveHeadList", MODE_PRIVATE);
        preferencesL = requireActivity().getSharedPreferences("SaveList", MODE_PRIVATE);

        JSONArray jsonArrayH = new JSONArray();
        for (String str : headLines_) {
            jsonArrayH.put(str);
        }
        preferencesH.edit().putString("head", jsonArrayH.toString()).apply();

        JSONArray jsonArrayL = new JSONArray();
        for (ArrayList<String> arrayList : lists_) {
            JSONArray inner = new JSONArray();
            for (String str : arrayList) {
                inner.put(str);
            }

            jsonArrayL.put(inner);
        }
        preferencesL.edit().putString("list", jsonArrayL.toString()).apply();
    }

    public void loadLists () {
        SharedPreferences preferencesH, preferencesL;
        preferencesH = requireActivity().getSharedPreferences("SaveHeadList", MODE_PRIVATE);
        preferencesL = requireActivity().getSharedPreferences("SaveList", MODE_PRIVATE);

        String jsonH = preferencesH.getString("head", "[]");
        String jsonL = preferencesL.getString("list", "[]");

        try {
            JSONArray jsonArrayH = new JSONArray(jsonH);
            JSONArray jsonArrayL = new JSONArray(jsonL);
            if (jsonArrayL.length() != jsonArrayH.length()) {
                Log.d("R", "ERROR_FILE_LOAD");
                return;
            }

            for (int i = 0; i < jsonArrayH.length(); i++) {
                headLines.add(jsonArrayH.getString(i));
                ArrayList<String> inner = new ArrayList<>();
                JSONArray jsonArrayInner = jsonArrayL.getJSONArray(i);
                for (int j = 0; j < jsonArrayInner.length(); j++) {
                    inner.add(jsonArrayInner.getString(j));
                }
                lists.add(inner);
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    public void startResActivity(String headLine, ArrayList<String> list, int pos) {
        if (getActivity() != null && launcher != null) {
            Intent intent = new Intent(getActivity(), PlusListActivity.class);
            intent.putExtra("headLine", headLine);
            intent.putExtra("list", list);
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
                        adapter.texts.set(pos, data.getStringArrayListExtra("list"));
                        adapter.setHeadLines(adapter.headLines, adapter.texts);
                    }
                    else {
                        adapter.addHeadLines(data.getStringExtra("headLine"), data.getStringArrayListExtra("list"));
                    }
                }
            }
        });
    }

    @Override
    public View onCreateView (LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.texts_fragment_layout, container, false);

        TextView textView = view.findViewById(R.id.textView2);
        textView.setText("Списки");

        but_plus = view.findViewById(R.id.but_plusFragment);

        headLines = new ArrayList<>();
        lists = new ArrayList<>();

        loadLists();

        recyclerView = view.findViewById(R.id.recycler);
        adapter = new ListsAdapter();
        adapter.setHeadLines(headLines, lists);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        but_plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startResActivity("", new ArrayList<String>(), -1);
            }
        });

        adapter.setOnItemClickListener(new ListsAdapter.OnItemClickListener() {
            @Override
            public void onRemindClick(String remind, ArrayList<String> texts, int pos) {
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
    public void onStop () {
        super.onStop();

        saveLists(adapter.headLines, adapter.texts);
    }

    @Override
    public void onPause () {
        super.onPause();

        saveLists(adapter.headLines, adapter.texts);
    }
}












