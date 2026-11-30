package com.example.project;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {
    String url = "http://192.168.219.104:8080/Multimedia/davichi.mp3";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button button1 = findViewById(R.id.button1);
        button1.setOnClickListener(this);
        Button button2 = findViewById(R.id.button2);
        button2.setOnClickListener(this);
        Button button3 = findViewById(R.id.button3);
        button3.setOnClickListener(this);
        Button button4 = findViewById(R.id.button4);
        button4.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        Intent intent = null;
        int id = v.getId();
        if (id == R.id.button1)
            intent = new Intent(this, SoundPoolActivity.class);
        else if (id == R.id.button2)
            intent = new Intent(this, MediaPlayerActivity.class);
        else if (id == R.id.button3) {
            Uri uri = Uri.parse(url);
            intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "audio/mp3");
        } else if (id == R.id.button4)
            intent = new Intent(this, AudioTrackActivity.class);

        if (intent != null)

            startActivity(intent);
    }
}
