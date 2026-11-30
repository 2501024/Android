package com.example.project;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;

public class SoundPoolActivity extends AppCompatActivity implements View.OnClickListener {
    private static final int MAX_STREAMS = 5;
    private static final int STREAM = AudioManager.STREAM_MUSIC;
    private boolean loaded;
    private SoundPool pool;
    private int[] soundID = new int[4];
    private Button button1, button2, button3, button4;
 //   private float volume;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sound);
        setTitle("SoundPool");

        AudioManager manager = (AudioManager) getSystemService(AUDIO_SERVICE);
        float currentVolume = (float) manager.getStreamVolume(STREAM);
        float maxVolume = (float) manager.getStreamMaxVolume(STREAM);
        float volume = currentVolume / maxVolume;
        setVolumeControlStream(STREAM);

        button1 = findViewById(R.id.button1);
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loaded)
                    pool.play(soundID[0], volume, volume, 1, 0, 1f);
            }
        });

        button2 = findViewById(R.id.button2);
        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loaded)
                    pool.play(soundID[1], volume, volume, 1, 0, 1f);
            }
        });

        button3 = findViewById(R.id.button3);
        button4 = findViewById(R.id.button4);
        button3.setOnClickListener(this);
        button4.setOnClickListener(this);

        ToggleButton button = findViewById(R.id.toggle);
        button.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    AudioAttributes.Builder build = new AudioAttributes.Builder();
                    build.setUsage(AudioAttributes.USAGE_GAME);
                    build.setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION);
                    AudioAttributes attributes = build.build();

                    SoundPool.Builder builder = new SoundPool.Builder();
                    builder.setAudioAttributes(attributes);
                    builder.setMaxStreams(MAX_STREAMS);

                    pool = builder.build();
                    pool.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
                        @Override
                        public void onLoadComplete(SoundPool soundPool, int sampleId, int status) {
                            loaded = true;
                        }
                    });
                    try{
                        soundID[0] = pool.load(getBaseContext(), R.raw.destroy, 1);
                        soundID[1] = pool.load(getAssets().openFd("gun.wav"), 1);
                        soundID[2] = pool.load(SoundPoolActivity.this, R.raw.one, 1);
                        soundID[3] = pool.load(getAssets().openFd("two.wav"), 1);
                    } catch (Exception e) {
                        Toast.makeText(getBaseContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                    setButton(true);
                } else {
                    pool.release();
                    loaded = false;
                    setButton(false);
                }
            }
        });
    }

    private void setButton(boolean b) {
        button1.setEnabled(b);
        button2.setEnabled(b);
        button3.setEnabled(b);
        button4.setEnabled(b);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.button3) {
            pool.play(soundID[2], 1, 1, 0, 0, 1);
            rotateButton(button3, 1000);
        } else if (id == R.id.button4) {
                pool.play(soundID[3], 1, 1, 0, 0, 1);
                rotateButton(button4, 2000);
        }
    }

    private void rotateButton(Button button, int duration) {
        RotateAnimation rotation = new RotateAnimation(0, 360,
                (float) (button.getWidth() / 2), (float) (button.getHeight() / 2));
        rotation.setDuration(duration);
        button.startAnimation(rotation);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (pool != null) {
            pool.release();
            pool = null;
        }
    }


}
