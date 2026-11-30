package com.example.project;

import static android.content.Context.AUDIO_SERVICE;

import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.RotateAnimation;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.IOException;

public class SoundPoolFragment extends Fragment implements View.OnClickListener {
    private boolean loaded = false;
    private SoundPool pool;
    private int[] soundID = new int[4];
    private Button button3, button4;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sound, container, false);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        AudioManager manager = (AudioManager) requireContext().getSystemService(AUDIO_SERVICE);
        double currentVol = manager.getStreamVolume(AudioManager.STREAM_MUSIC);
        double maxVol = manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        float volume = (float) (currentVol / maxVol);

        AudioAttributes.Builder build = new AudioAttributes.Builder();
        build.setUsage(AudioAttributes.USAGE_GAME);
        build.setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION);
        AudioAttributes attributes = build.build();

        SoundPool.Builder builder = new SoundPool.Builder();
        builder.setAudioAttributes(attributes);
        builder.setMaxStreams(5);
        pool = builder.build();
        pool.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
            @Override
            public void onLoadComplete(SoundPool soundPool, int sampleId, int status) {
                loaded = true;
            }
        });
        soundID[0] = pool.load(getContext(), R.raw.destroy, 1);
        soundID[1] = loadAsset("gun.wav");
        soundID[2] = pool.load(getActivity(), R.raw.one, 1);
        soundID[3] = loadAsset("two.wav");

        Button button1 = view.findViewById(R.id.button1);
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loaded)
                    pool.play(soundID[0], volume, volume, 1, 0, 1f);
            }
        });

        Button button2 = view.findViewById(R.id.button2);
        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loaded)
                    pool.play(soundID[1], volume, volume, 1, 0, 1f);
            }
        });
        button3 = view.findViewById(R.id.button3);
        button3.setOnClickListener(this);
        button4 = view.findViewById(R.id.button4);
        button4.setOnClickListener(this);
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
        RotateAnimation animation = new RotateAnimation(0, 360,
                button.getWidth() / 2.0f, button.getHeight() / 2.0f);
        animation.setDuration(duration);
        button.startAnimation(animation);
    }

    private int loadAsset(String name) {
        AssetFileDescriptor descriptor = null;
        try {
            descriptor = requireContext().getAssets().openFd(name);
        } catch (IOException e) {
            Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        return pool.load(descriptor, 1);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (pool != null) {
            pool.release();
            pool = null;
        }
    }
}
