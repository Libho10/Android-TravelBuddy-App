package com.example.tb_application;

import android.os.Bundle;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.annotation.Nullable;

public class CreateMemoryActivity extends AppCompatActivity
{
    private static final int PICK_MUSIC_REQUEST_CODE = 1001;

    public TextView musicTrackNameTextView;

   // public EditText memoryTextInput;

    private Uri musicUri;
    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_memory);

       EditText memoryTextInput = findViewById(R.id.memoryTextInput);
       Button pickMusicButton = findViewById(R.id.pickMusicButton);
      Button  playMusicButton = findViewById(R.id.playMusicButton);
      Button  pauseMusicButton = findViewById(R.id.pauseMusicButton);
       Button stopMusicButton = findViewById(R.id.stopMusicButton);
       TextView musicTrackNameTextView = findViewById(R.id.musicTrackNameTextView);

       String memoryText= memoryTextInput.getText().toString();
       Toast.makeText(this, "Memory Saved" + memoryText, Toast.LENGTH_SHORT).show();

        pickMusicButton.setOnClickListener(v -> openMusicPicker());
        playMusicButton.setOnClickListener(v -> {
            if (musicUri == null)
            {
                Toast.makeText(CreateMemoryActivity.this, "Pick a music track first", Toast.LENGTH_SHORT).show();
                return;
            }
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer.create(this, musicUri);
                mediaPlayer.setOnCompletionListener(mp -> {
                    mediaPlayer.release();
                    mediaPlayer = null;
                    musicTrackNameTextView.setText(getString(R.string.music_stopped));
                });

            }
            if (!mediaPlayer.isPlaying()) {
                mediaPlayer.start();
                musicTrackNameTextView.setText(getString(R.string.music_playing,getTrackName(musicUri)));
            }
        });

        pauseMusicButton.setOnClickListener(v -> {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                musicTrackNameTextView.setText(getString(R.string.music_paused));
            }
        });

        stopMusicButton.setOnClickListener(v -> {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                mediaPlayer.release();
                mediaPlayer = null;
                musicTrackNameTextView.setText(getString(R.string.music_stopped));
            }
        });

        pickMusicLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result ->

                {
                    if (result.getResultCode() == RESULT_OK && result.getData() !=null)
                    {
                        Uri musicUri = result.getData().getData();

                        if (musicUri != null)
                        {
                            musicTrackNameTextView.setText(getString(R.string.selected_music_track, getTrackName(musicUri)));
                            this.musicUri = musicUri;
                        }
                    }
                }
                );

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void openMusicPicker()
    {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("audio/*");
        pickMusicLauncher.launch(intent);
    }

    private ActivityResultLauncher<Intent> pickMusicLauncher;



    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_MUSIC_REQUEST_CODE && resultCode == RESULT_OK) {
            if (data != null) {
                musicUri = data.getData();
                musicTrackNameTextView.setText(getString(R.string.selected_music_track, getTrackName(musicUri)));
            }
        }
    }

    private String getTrackName(Uri uri) {
        if (uri == null) return "No track";
        String path = uri.getLastPathSegment();
        if (path == null) return "Unknown track";
        int index = path.lastIndexOf('/');
        return index != -1 ? path.substring(index + 1) : path;
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}