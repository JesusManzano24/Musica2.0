package com.example.musica;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class SongAdapter extends RecyclerView.Adapter<SongAdapter.SongViewHolder> {

    private ArrayList<String> songPaths;
    private OnSongClickListener listener;

    // Constructor
    public SongAdapter(ArrayList<String> songPaths, OnSongClickListener listener) {
        this.songPaths = songPaths;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SongViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Usamos un layout simple de Android para mostrar texto
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_1, parent, false);
        return new SongViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SongViewHolder holder, int position) {
        String path = songPaths.get(position);
        String fileName = path.substring(path.lastIndexOf("/") + 1); // solo nombre del archivo
        holder.txtSongName.setText(fileName);

        // Evento de clic
        holder.itemView.setOnClickListener(v -> listener.onSongClick(path));
    }

    @Override
    public int getItemCount() {
        return songPaths.size();
    }

    // ViewHolder interno
    static class SongViewHolder extends RecyclerView.ViewHolder {
        TextView txtSongName;

        public SongViewHolder(@NonNull View itemView) {
            super(itemView);
            txtSongName = itemView.findViewById(android.R.id.text1);
        }
    }
}