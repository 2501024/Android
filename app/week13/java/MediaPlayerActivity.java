package com.example.project;

import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Environment;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.IOException;
import java.util.Locale;

public class MediaPlayerActivity extends AppCompatActivity {
    private String site = "http://192.168.219.104:8080/Multimedia/davichi.mp3";
    private final String[] name = {"코난", "Lemontree", "풍문으로 들었소", "헤어졌다 만났다"};
    private Button button;
    private SeekBar seekBar;
    private MediaPlayer player;
    private TextView start, position, end, title;
    private int duration;
    private int type = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mediaplayer);

        checkPermissions();
        start = findViewById(R.id.start);
        position = findViewById(R.id.duration);
        end = findViewById(R.id.end);
        title = findViewById(R.id.title);

        button = findViewById(R.id.button);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (player.isPlaying()) {
                    player.stop();
                    try {
                        player.prepare();
                        player.seekTo(0);
                        seekBar.setProgress(0);
                        button.setText(R.string.start);
                    } catch (IllegalStateException | IOException e) {
                        Toast.makeText(getBaseContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    player.start();
                    button.setText(R.string.stop);
                    AudioThread thread = new AudioThread(getBaseContext(), player, seekBar, position, duration);
                    thread.start();
                }
            }
        });

        seekBar = findViewById(R.id.seekBar);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress,
                                          boolean fromUser) {
                if (fromUser) {
                    player.seekTo(progress);
                    position.setText(convert(progress));
                }
            }
        });

        player = new MediaPlayer();
        player = MediaPlayer.create(this, R.raw.konan);
        player.setAudioStreamType(AudioManager.STREAM_MUSIC);
        player.setLooping(false);

        player.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mediaPlayer) {
                position.setText(convert(mediaPlayer.getCurrentPosition() / 1000));
            }
        });

        player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mediaPlayer) {
                mediaPlayer.seekTo(0);
                seekBar.setProgress(0);
                button.setText(R.string.start);
            }
        });
        display(type);
    }

    private void display(int type) {
        duration = player.getDuration();
        seekBar.setMax(duration);
        start.setText("00:00");
        end.setText(convert(duration));
        title.setText(name[type - 1]);
    }

    private void checkType() {
        boolean flag = true;
        if (player.isPlaying()) {
            player.stop();
            button.setText(R.string.start);
        }
        if (type == 1) {
            player = MediaPlayer.create(this, R.raw.konan);
        } else if (type == 2) {
            try {
                AssetFileDescriptor descriptor = getAssets().openFd("lemontree.mp3");
                player = new MediaPlayer();
                player.setDataSource(descriptor.getFileDescriptor(),
                        descriptor.getStartOffset(), descriptor.getLength());
                descriptor.close();
                player.prepare();
            } catch (IOException e) {
                flag = false;
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else if (type == 3) {
            String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/Music/";
            player = new MediaPlayer();
            try {
                player.setDataSource(path + "풍문으로 들었소.mp3");
                player.prepare();
            } catch (IOException e) {
                flag = false;
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            try {
                player = new MediaPlayer();
                player.setAudioStreamType(AudioManager.STREAM_MUSIC);
                player.setDataSource(site);
                player.prepare();
            } catch (IOException e) {
                flag = false;
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
        if (flag)
            display(type);
    }

    protected static String convert(int second) {
        second /= 1000;
        int minute = second / 60;
        second %= 60;
        return String.format(Locale.KOREA, "%02d:%02d", minute, second);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.item1)
                type = 1;
        else if (id == R.id.item2)
                type = 2;
        else if (id == R.id.item3)
                type = 3;
        else if(id == R.id.item4)
                type = 4;

        item.setChecked(true);
        checkType();
        return true;
    }

    private void checkPermissions() {
        int permission = ContextCompat.checkSelfPermission(this,
                android.Manifest.permission.READ_EXTERNAL_STORAGE);
        if (permission == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "권한 있음", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "권한 없음", Toast.LENGTH_LONG).show();
            if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                    android.Manifest.permission.READ_EXTERNAL_STORAGE)) {
                Toast.makeText(this, "권한 설명 필요함", Toast.LENGTH_LONG).show();
            } else {
                String[] permissions = {android.Manifest.permission.READ_EXTERNAL_STORAGE};
                ActivityCompat.requestPermissions(this, permissions, 1);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            for (int i = 0; i < permissions.length; i++) {
                if (grantResults[i] == PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, permissions[i] + " 권한이 승인됨.",
                            Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(this, permissions[i] +
                            "권한이 승인 되지 않음", Toast.LENGTH_LONG).show();
                }
            }
        }
    }
}
