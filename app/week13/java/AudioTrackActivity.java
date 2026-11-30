package com.example.project;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

public class AudioTrackActivity extends AppCompatActivity {
    private AudioTrack audioTrack = null;
    private int type = 1;
    private int sample = 2;

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audiotrack);

        Button button = findViewById(R.id.button);
        button.setOnClickListener(v -> {
            byte[] wavData = null;
            InputStream inputStream;
            try {
                if (type == 1)
                    inputStream = getResources().openRawResource(R.raw.how_are_you);
                else
                    inputStream = getAssets().open("two.wav");
                wavData = new byte[inputStream.available()];
                String message = String.format(Locale.KOREA, "read bytes = %d",
                        inputStream.read(wavData));
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                inputStream.close();
            } catch (IOException e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }

            audioTrack.play();
            audioTrack.write(wavData, 44, wavData.length - 44);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        int samplingRate;
        if (sample == 1)
            samplingRate = 24000;
        else if (sample == 2)
            samplingRate = 32000;
        else
            samplingRate = 44000;

        int bufSize = AudioTrack.getMinBufferSize(samplingRate,
                AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            AudioAttributes.Builder build = new AudioAttributes.Builder();
            build.setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION);
            build.setContentType(AudioAttributes.CONTENT_TYPE_SPEECH);
            AudioAttributes attributes = build.build();
            AudioTrack.Builder builder = getBuilder(samplingRate, attributes, bufSize);
            audioTrack = builder.build();
        }
    }

    private AudioTrack.Builder getBuilder(int samplingRate, AudioAttributes attributes, int bufSize) {
        AudioFormat.Builder formatter = new AudioFormat.Builder();
        formatter.setEncoding(AudioFormat.ENCODING_PCM_16BIT);
        formatter.setSampleRate(samplingRate);
        formatter.setChannelMask(AudioFormat.CHANNEL_OUT_MONO);
        AudioFormat format = formatter.build();
        AudioTrack.Builder builder = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            builder = new AudioTrack.Builder();
            builder.setAudioAttributes(attributes);
            builder.setAudioFormat(format);
            builder.setBufferSizeInBytes(bufSize);
        }
        return builder;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu1, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id =item.getItemId();
        if (id == R.id.item1)
                type = 1;
        else if (id == R.id.item2)
                type = 2;
        else if (id == R.id.item3)
                sample = 1;
        else if (id == R.id.item4)
                sample = 2;
        else if (id == R.id.item5)
                sample = 3;

        item.setChecked(true);
        onStart();
        return true;
    }
}
