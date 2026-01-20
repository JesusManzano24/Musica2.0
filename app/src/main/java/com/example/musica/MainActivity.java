package com.example.musica;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.util.ArrayList;

import android.widget.Toast;

import androidx.annotation.NonNull;
import android.os.Build;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerSongs;
    private TextView txtCurrentSong;
    private SeekBar seekBar;
    private ImageButton btnPlayPause, btnNext, btnPrev;

    private ArrayList<String> songPaths = new ArrayList<>();
    private MediaPlayer mediaPlayer;
    private int currentIndex = 0;

    private static final int REQUEST_PERMISSION = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerSongs = findViewById(R.id.recyclerSongs);
        txtCurrentSong = findViewById(R.id.txtCurrentSong);
        seekBar = findViewById(R.id.seekBar);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);

        // Pedir permisos según versión de Android
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ usa READ_MEDIA_AUDIO
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_AUDIO}, REQUEST_PERMISSION);
            } else {
                loadSongs();
            }
        } else {
            // Android 10 a 12 usa READ_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_PERMISSION);
            } else {
                loadSongs();
            }
        }

        btnPlayPause.setOnClickListener(v -> playPauseSong());
        btnNext.setOnClickListener(v -> playNextSong());
        btnPrev.setOnClickListener(v -> playPrevSong());
    }

    // Manejar respuesta del permiso
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadSongs();
            } else {
                Toast.makeText(this, "Permiso denegado. No se pueden cargar canciones.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void loadSongs() {
        Cursor cursor = getContentResolver().query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                null,
                MediaStore.Audio.Media.IS_MUSIC + "!=0",
                null,
                null
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String path = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA));
                songPaths.add(path);
            }
            cursor.close();
        }

        Toast.makeText(this, "Canciones encontradas: " + songPaths.size(), Toast.LENGTH_SHORT).show();

        recyclerSongs.setLayoutManager(new LinearLayoutManager(this));
        recyclerSongs.setAdapter(new SongAdapter(songPaths, path -> {
            currentIndex = songPaths.indexOf(path);
            playSong(path);
        }));
    }

    private void playSong(String path) {
        if (mediaPlayer != null) {
            mediaPlayer.release();
        }
        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(path);
            mediaPlayer.prepare();
            mediaPlayer.start();
            txtCurrentSong.setText("Reproduciendo: " + path.substring(path.lastIndexOf("/") + 1));
            btnPlayPause.setImageResource(android.R.drawable.ic_media_pause);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void playPauseSong() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                btnPlayPause.setImageResource(android.R.drawable.ic_media_play);
            } else {
                mediaPlayer.start();
                btnPlayPause.setImageResource(android.R.drawable.ic_media_pause);
            }
        }
    }

    private void playNextSong() {
        if (songPaths.size() > 0) {
            currentIndex = (currentIndex + 1) % songPaths.size();
            playSong(songPaths.get(currentIndex));
        }
    }

    private void playPrevSong() {
        if (songPaths.size() > 0) {
            currentIndex = (currentIndex - 1 + songPaths.size()) % songPaths.size();
            playSong(songPaths.get(currentIndex));
        }
    }
}