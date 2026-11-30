package com.example.project;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class AudioTrackFragment extends Fragment {
    private static final int WAV_HEADER = 44;   // WAV 파일 앞의 44바이트 헤더는 건너뛰고 PCM 데이터만 재생
    private volatile AudioTrack audioTrack = null;
    private int type = 1;     // 1: res/raw, 2: assets
    private int sample = 2;   // 1: 24000, 2: 32000, 3: 44100

    // 소리 데이터를 쓰는 동안 UI가 멈추지 않게 별도 스레드에서 실행
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final AtomicBoolean busy = new AtomicBoolean(false);
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_audiotrack, container, false);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Button button = view.findViewById(R.id.button);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Context context = requireContext().getApplicationContext();
                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        playSound(context, type);
                    }
                });
            }
        });
        addMenu();
    }

    private void addMenu() {
        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
                inflater.inflate(R.menu.menu1, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {

                int id = item.getItemId();
                if (id ==  R.id.item1)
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
                createTrack();   // 기존에는 onStart()를 직접 불렀음
                return true;
            }
        }, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }

    // 기존 onStart()의 AudioTrack 생성 + getBuilder()를 합침
    private void createTrack() {
        releaseTrack();   // 기존에는 이전 AudioTrack을 해제하지 않고 새로 만들었음
        int samplingRate;
        if (sample == 1)
            samplingRate = 24000;
        else if (sample == 2)
            samplingRate = 32000;
        else
            samplingRate = 44100;

        int bufSize = AudioTrack.getMinBufferSize(samplingRate,
                AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build();
        AudioFormat format = new AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(samplingRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            audioTrack = new AudioTrack.Builder()
                    .setAudioAttributes(attributes)
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(bufSize)
                    .build();
        }
    }

    private void releaseTrack() {
        AudioTrack track = audioTrack;
        audioTrack = null;
        if (track != null) {
            try {
                track.pause();
                track.flush();   // 남은 소리를 바로 비움
            } catch (IllegalStateException ignored) {
            }
            track.release();
        }
    }

    // 백그라운드 스레드에서 실행됨
    private void playSound(Context context, int type) {
        if (busy.compareAndSet(false, true)) {
            try {
                byte[] wavData = readWav(context, type);
                AudioTrack track = audioTrack;
                int length = wavData.length - WAV_HEADER;
                if (track != null && length > 0) {
                    track.play();
                    track.write(wavData, WAV_HEADER, length);
                    track.stop();
                }
            } catch (IOException | IllegalStateException e) {
                showToast(context, e.getMessage());
            } finally {
                busy.set(false);
            }
        }
    }

    // 기존에는 available()로 크기를 정해 한 번만 읽었음 → 끝까지 반복해서 읽는다
    private byte[] readWav(Context context, int type) throws IOException {
        try (InputStream in = (type == 1)
                ? context.getResources().openRawResource(R.raw.how_are_you)
                : context.getAssets().open("two.wav");
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
            return out.toByteArray();
        }
    }

    private void showToast(Context context, String message) {
        handler.post(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 이 페이지가 보일 때만 AudioTrack을 들고 있는다
    @Override
    public void onResume() {
        super.onResume();
        createTrack();
    }

    @Override
    public void onPause() {
        super.onPause();
        releaseTrack();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
