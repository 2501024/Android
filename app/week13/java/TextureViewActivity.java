package com.example.project;

import static android.Manifest.permission.READ_EXTERNAL_STORAGE;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.graphics.SurfaceTexture;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.IOException;

public class TextureViewActivity extends AppCompatActivity implements MediaController.MediaPlayerControl, MediaPlayer.OnPreparedListener, TextureView.SurfaceTextureListener {
    String path = "http://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4";
    private TextureView textureView;
    private MediaPlayer player = null;
    private MediaController controller;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Surface surface;
    private int type = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_videoplayer1);
        setTitle("VideoPlayer");

        if (!CheckPermissions()) {
            RequestPermissions();
        }

        textureView = findViewById(R.id.textureView); // TextureView ID
        textureView.setSurfaceTextureListener(this);
        textureView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (controller != null) {
                    controller.show();
                }
                return true;
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if (grantResults.length > 0) {
                boolean permissionToRecord = grantResults[0] == PackageManager.PERMISSION_GRANTED;
                if (permissionToRecord) {
                    Toast.makeText(this, "Permission Granted", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Permission Denied", Toast.LENGTH_LONG).show();
                }
            }
        }
    }

    public boolean CheckPermissions() {
        int result = ContextCompat.checkSelfPermission(this, READ_EXTERNAL_STORAGE);
        return result == PackageManager.PERMISSION_GRANTED;
    }

    private void RequestPermissions() {
        ActivityCompat.requestPermissions(this, new String[]{READ_EXTERNAL_STORAGE}, 1);
    }

    @Override
    public void onPrepared(MediaPlayer mp) {
        controller.setAnchorView(findViewById(R.id.control));
        controller.setMediaPlayer(this);
        LinearLayout viewGroup = (LinearLayout) controller.getChildAt(0);
        viewGroup.setBackgroundColor(getResources().getColor(R.color.teal_700));
        mp.start();
        mp.pause();
        handler.post(() -> controller.show(0));
        Toast.makeText(this, "동영상이 준비되었습니다", Toast.LENGTH_LONG).show();
    }

    @Override
    public void start() {
        player.start();
    }

    @Override
    public void pause() {
        player.pause();
    }

    @Override
    public int getDuration() {
        return player.getDuration();
    }

    @Override
    public int getCurrentPosition() {
        return player.getCurrentPosition();
    }

    @Override
    public void seekTo(int pos) {
        player.seekTo(pos);
    }

    @Override
    public boolean isPlaying() {
        return player.isPlaying();
    }

    @Override
    public int getBufferPercentage() {
        return 0;
    }

    @Override
    public boolean canPause() {
        return true;
    }

    @Override
    public boolean canSeekBackward() {
        return true;
    }

    @Override
    public boolean canSeekForward() {
        return true;
    }

    @Override
    public int getAudioSessionId() {
        return player.getAudioSessionId();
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
        else if (id == R.id.item4)
                type = 4;

        item.setChecked(true);
        onCheck();
        return true;
    }

    protected void onCheck() {
        boolean flag = true;
        if (player != null && player.isPlaying()) {
            Toast.makeText(this, "동영상 재생중 입니다", Toast.LENGTH_SHORT).show();
        } else {
            if (player != null) {
                player.release();
            }
            player = new MediaPlayer();

             if (type == 1) {
                Uri uri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.trailer);
                try {
                    player.setDataSource(this, uri);
                } catch (IOException e) {
                    flag = false;
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            } else if (type == 2) {
                try {
                    AssetFileDescriptor descriptor = getAssets().openFd("video1.mp4");
                    player.setDataSource(descriptor.getFileDescriptor(), descriptor.getStartOffset(), descriptor.getLength());
                } catch (IOException e) {
                    flag = false;
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            } else if (type == 3){
                try {
                    player.setDataSource("/sdcard/Movies/BigBuckBunny.mp4");
                } catch (IOException e) {
                    flag = false;
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            } else {
                   try {
                    player.setDataSource(path);
                } catch (IOException e) {
                    flag = false;
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
            if (flag) {
                if (surface != null) {
                    player.setSurface(surface);
                }
                player.setAudioStreamType(AudioManager.STREAM_MUSIC);
                try {
                    player.prepare();
                } catch (IOException e) {
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
                }

                controller = new MediaController(this);
                player.setOnPreparedListener(this);
                player.setOnCompletionListener(mediaPlayer -> {
                    Toast.makeText(this, "재생이 완료되었음", Toast.LENGTH_SHORT).show();
                    mediaPlayer.seekTo(0);
                });
            } else {
                Toast.makeText(this, "준비되지 않았어요", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture surfaceTexture, int width, int height) {
        surface = new Surface(surfaceTexture);
        onCheck();
    }

    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
        // Do nothing
    }

    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture surfaceTexture) {
        if (player != null) {
            player.release();
            player = null;
        }
        return true;
    }

    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture surface) {
        // Do nothing
    }
}
