package com.example.mediaplayer;

import android.content.ContentUris;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Switch;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;

public class MainActivity extends AppCompatActivity implements MediaPlayer.OnPreparedListener,
        MediaPlayer.OnCompletionListener {
    private final String LOG_TAG = "myLogs";
    private final String DATA_HTTP = "https://my.mail.ru//music/songs/все-хиты-вау-ва-5ff0111669cd0d4fe0c571f5128600bf";
    private final String DATA_STREAM = "https://my.mail.ru//music/songs/все-хиты-вау-ва-5ff0111669cd0d4fe0c571f5128600bf";
    private final String DATA_SD = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
            + "music.mp3";
    private final Uri DATA_URI = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, 13359);

    private MediaPlayer mediaPlayer;
    private AudioManager am;
    private Switch loopSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        am = (AudioManager)getSystemService(AUDIO_SERVICE);
        loopSwitch = (Switch) findViewById(R.id.loopSwitch);
        loopSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (mediaPlayer != null)
                    mediaPlayer.setLooping(b);
            }
        });
    }

    public void OnClickStart(View v)
    {
        releaseMp();

        try{
            int id = v.getId();
            if (id == R.id.httpButton) {
                Log.d(LOG_TAG, "start HTTP");
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(DATA_HTTP);
                mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                Log.d(LOG_TAG, "prepary async");
                mediaPlayer.setOnPreparedListener(this);
                mediaPlayer.prepareAsync();
            }
            else if (id == R.id.streamButton)
            {
                Log.d(LOG_TAG, "start stream");
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(DATA_STREAM);
                mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                Log.d(LOG_TAG, "prepary async");
                mediaPlayer.setOnPreparedListener(this);
                mediaPlayer.prepareAsync();
            }
            else if (id == R.id.sdButton)
            {
                Log.d(LOG_TAG, "start sd");
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(DATA_SD);
                mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                mediaPlayer.prepare();
            }
            else if (id == R.id.uriButton)
            {
                Log.d(LOG_TAG, "start uri");
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setDataSource(this, DATA_URI);
                mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                mediaPlayer.prepare();
            }
            else if (id == R.id.rawButton)
            {
                mediaPlayer = MediaPlayer.create(this, R.raw.clock);
                mediaPlayer.start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        if (mediaPlayer == null)
            return;
        mediaPlayer.setLooping(loopSwitch.isChecked());
        mediaPlayer.setOnCompletionListener(this);
    }

    private void releaseMp()
    {
        if (mediaPlayer != null)
        {
            try {
                mediaPlayer.release();
                mediaPlayer = null;
            } catch (Exception e)
            {
                e.printStackTrace();
            }
        }
    }

    public void onClick(View view)
    {
        if (mediaPlayer == null)
            return;
        int id = view.getId();
        if (id == R.id.pauseButton)
        {
            Button pauseButton =  (Button)findViewById(R.id.pauseButton);
            if (mediaPlayer.isPlaying())
            {
                mediaPlayer.pause();
                pauseButton.setText(R.string.pause);
            }
            else
            {
                mediaPlayer.start();
                pauseButton.setText(R.string.resume);
            }
        }
        else if (id == R.id.stopButton)
        {
            mediaPlayer.stop();
        }
        else if (id == R.id.backButton)
        {
            mediaPlayer.seekTo(mediaPlayer.getCurrentPosition() - 3000);
        }
        else if (id == R.id.forwButton)
        {
            mediaPlayer.seekTo(mediaPlayer.getCurrentPosition() + 3000);
        }
        else if (id == R.id.infoButton)
        {
            Log.d(LOG_TAG, "Playing " + mediaPlayer.isPlaying());
            Log.d(LOG_TAG, "Time " + mediaPlayer.getCurrentPosition() + " / " + mediaPlayer.getDuration());
            Log.d(LOG_TAG, "Looping " + mediaPlayer.isLooping());
            Log.d(LOG_TAG, "Volume " + am.getStreamVolume(AudioManager.STREAM_MUSIC));
        }
    }

    @Override
    public void onPrepared(MediaPlayer mediaPlayer) {
        Log.d(LOG_TAG, "onPreparad");
        mediaPlayer.start();
    }

    @Override
    public void onCompletion(MediaPlayer mediaPlayer) {
        Log.d(LOG_TAG, "onCompletion");
    }

    @Override
    protected void onDestroy()
    {
        super.onDestroy();
        releaseMp();
    }
}