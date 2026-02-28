package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;

public class TextsAdapter extends RecyclerView.Adapter<TextsAdapter.MyHolder> {
    public ArrayList<String> headLines;
    public ArrayList<String> texts;

    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onRemindClick(String remind, String texts, int pos);
        void onDeleteClick(int pos);
    }

    public void setOnItemClickListener (OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setHeadLines (ArrayList<String> headLines1, ArrayList<String> texts)  {
        this.headLines = headLines1;
        this.texts = texts;
        notifyDataSetChanged();
    }

    public void addHeadLines (String headLines1, String text) {
        this.headLines.add(headLines1);
        this.texts.add(text);
        notifyItemInserted(headLines.size() - 1);
    }

    public void removeHeadLines (int pos) {
        this.headLines.remove(pos);
        this.texts.remove(pos);
        notifyItemRemoved(pos);
    }

    @NonNull
    @Override
    public TextsAdapter.MyHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.my_item, parent, false);
        return new TextsAdapter.MyHolder(view);
    }

    @Override
    public void onBindViewHolder(TextsAdapter.MyHolder holder, int position) {
        String remind_ = headLines.get(position);
        holder.text.setText(remind_);
    }

    @Override
    public int getItemCount(){
        return headLines.size();
    }

    class MyHolder extends RecyclerView.ViewHolder {
        TextView text;
        ImageView btn_delete;

        MyHolder(@NonNull View itemView){
            super(itemView);
            text = itemView.findViewById(R.id.my_text);
            btn_delete = itemView.findViewById(R.id.btn_delete);

            text.setOnClickListener(view -> {
                if (listener != null){
                    if (getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onRemindClick(headLines.get(getAdapterPosition()), texts.get(getAdapterPosition()), getAdapterPosition());
                    }
                }
            });

            btn_delete.setOnClickListener(view -> {
                if(listener != null){
                    if (getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onDeleteClick(getAdapterPosition());
                    }
                }
            });
        }
    }
}

















