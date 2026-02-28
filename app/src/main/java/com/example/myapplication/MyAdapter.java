package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

public class MyAdapter extends RecyclerView.Adapter<MyAdapter.MyHolder> {
    public ArrayList<String> remind = new ArrayList<>();
    public ArrayList<String> times = new ArrayList<>();
    public ArrayList<String> musics = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener{
        void onRemindClick(String remind, String time, String music, int pos);
        void onDeleteClick(int pos);
    }

    public void setOnItemClickListener(OnItemClickListener listener){
        this.listener = listener;
    }

    public void setReminds(ArrayList<String> reminds, ArrayList<String> times_, ArrayList<String> musics){
        this.remind = reminds;
        this.times = times_;
        this.musics = musics;
        notifyDataSetChanged();
    }

    public void addRemind(String remind_, String time, String music){
        remind.add(remind_);
        notifyItemInserted(remind.size() - 1);
        times.add(time);
        musics.add(music);
    }

    public void RemoveRemind(int pos){
        remind.remove(pos);
        times.remove(pos);
        musics.remove(pos);
        notifyItemRemoved(pos);
    }

    @NonNull
    @Override
    public MyHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.my_item, parent, false);
        return new MyHolder(view);
    }

    @Override
    public void onBindViewHolder(MyHolder holder, int position) {
        String remind_ = remind.get(position);
        holder.text.setText(remind_);
    }

    @Override
    public int getItemCount(){
        return remind.size();
    }

    class MyHolder extends RecyclerView.ViewHolder {
        TextView text;
        ImageView btn_delete;

        MyHolder(@NonNull View itemView){
            super(itemView);
            text = itemView.findViewById(R.id.my_text);
            btn_delete = itemView.findViewById(R.id.btn_delete);

            text.setOnClickListener(view -> {
                if (listener != null) {
                    if (getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onRemindClick(remind.get(getAdapterPosition()), times.get(getAdapterPosition()), musics.get(getAdapterPosition()), getAdapterPosition());
                    }
                }
            });

            btn_delete.setOnClickListener(view -> {
                if(listener != null) {
                    if (getAdapterPosition() != RecyclerView.NO_POSITION) {
                        listener.onDeleteClick(getAdapterPosition());
                    }
                }
            });
        }
    }
}
