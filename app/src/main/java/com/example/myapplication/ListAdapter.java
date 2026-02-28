package com.example.myapplication;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ListAdapter extends RecyclerView.Adapter<ListAdapter.MyHolder> {

    public ArrayList<String> headLines = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onDeleteClick(int pos);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setHeadLines(ArrayList<String> headLines1) {
        this.headLines = headLines1;
        notifyDataSetChanged();
    }

    public void addHeadLines(String headLines1) {
        this.headLines.add(0, headLines1);
        notifyItemInserted(0);
    }

    public void removeHeadLines(int pos) {
        this.headLines.remove(pos);
        notifyItemRemoved(pos);
        notifyItemRangeChanged(0, headLines.size());
    }

    @NonNull
    @Override
    public ListAdapter.MyHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.my_item_list, parent, false);
        return new MyHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyHolder holder, int position) {
        holder.bind(headLines.get(position));
    }

    @Override
    public int getItemCount() {
        return headLines.size();
    }

    class MyHolder extends RecyclerView.ViewHolder {
        EditText text;
        ImageView btn_delete;

        MyHolder(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(R.id.my_text);
            btn_delete = itemView.findViewById(R.id.btn_delete);

            btn_delete.setOnClickListener(view -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    if (getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onDeleteClick(getAdapterPosition());
                    }
                }
            });
        }

        public void bind(String value) {
            // убираем старый TextWatcher, чтобы не было дубликатов
            if (text.getTag() instanceof TextWatcher) {
                text.removeTextChangedListener((TextWatcher) text.getTag());
            }

            text.setText(value);

            TextWatcher watcher = new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    int pos = getBindingAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        headLines.set(pos, s.toString());
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            };

            text.addTextChangedListener(watcher);
            text.setTag(watcher);
        }
    }
}