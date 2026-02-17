package com.example.myapplication;

import android.annotation.SuppressLint;
import android.media.MediaPlayer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.util.ArrayList;

public class MusicsListAdapter extends RecyclerView.Adapter<MusicsListAdapter.ViewHolder> {
    public ArrayList<String> items;
    public ArrayList<String> URIs;
    public int selectedPosition = -1;

    public MusicsListAdapter(ArrayList<String> items, ArrayList<String> URIs) {
        this.items = items;
        this.URIs = URIs;
    }

    public void addItem(String item, String uri) {
        this.items.add(item);
        this.URIs.add(uri);
        notifyItemInserted(items.size() - 1);
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int ViewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_musics, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.text.setText(items.get(position));
        holder.radio.setChecked(position == selectedPosition);

        holder.itemView.setOnClickListener(v -> {
            int old = selectedPosition;
            selectedPosition = position;

            notifyItemChanged(old);

            notifyItemChanged(selectedPosition);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView text;
        RadioButton radio;

        ViewHolder(View item) {
            super(item);
            text = item.findViewById(R.id.text);
            radio = item.findViewById(R.id.radio);
        }
    }
}
