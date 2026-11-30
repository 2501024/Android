package com.example.project;

import android.content.Context;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class AudioThread extends Thread {
    private Context context;
    private MediaPlayer player;
    private SeekBar seekBar;
    private TextView textView;
    private int duration;
    private Handler handler;

    public AudioThread(Context context, MediaPlayer player, SeekBar seekBar, TextView textView, int duration) {
        this.context = context;
        this.player = player;
        this.seekBar = seekBar;
        this.textView = textView;
        this.duration = duration;
        handler = new Handler(Looper.getMainLooper());
    }

    @Override
    public void run() {
        while (player.isPlaying()) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                handler.post(new  Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
            seekBar.setProgress(player.getCurrentPosition());
            handler.post(new Runnable() {
                @Override
                public void run() {
                    textView.setText(MediaPlayerActivity.convert(duration - (duration - player.getCurrentPosition())));
                }
            });
        }
    }
}
